package com.example.ticket.ticket.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.ticket.analysis.AnalysisHit;
import com.example.ticket.analysis.RecommendHit;
import com.example.ticket.analysis.IAnalysisService;
import com.example.ticket.analysis.SearchHit;
import com.example.ticket.common.exception.ApiException;
import com.example.ticket.log.service.OperationLogService;
import com.example.ticket.security.AuthenticatedUser;
import com.example.ticket.security.CurrentUser;
import com.example.ticket.security.UserRole;
import com.example.ticket.ticket.TicketStatus;
import com.example.ticket.ticket.dto.CreateTicketRequest;
import com.example.ticket.ticket.entity.Ticket;
import com.example.ticket.ticket.entity.User;
import com.example.ticket.ticket.mapper.CategoryDictMapper;
import com.example.ticket.ticket.mapper.TicketMapper;
import com.example.ticket.ticket.mapper.UserMapper;
import com.example.ticket.ticket.vo.TicketView;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 工单主流程：提交（E2＋E3）、查询（E4）、检索（E5）、接单（E6＋E7）、关闭（E9）。 */
@Service
public class TicketService {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final TicketMapper ticketMapper;
    private final UserMapper userMapper;
    private final CategoryDictMapper categoryDictMapper;
    private final OperationLogService logService;
    private final IAnalysisService analysisService;
    private final CurrentUser currentUser;

    public TicketService(TicketMapper ticketMapper, UserMapper userMapper,
            CategoryDictMapper categoryDictMapper, OperationLogService logService,
            IAnalysisService analysisService, CurrentUser currentUser) {
        this.ticketMapper = ticketMapper;
        this.userMapper = userMapper;
        this.categoryDictMapper = categoryDictMapper;
        this.logService = logService;
        this.analysisService = analysisService;
        this.currentUser = currentUser;
    }

    /** E2 提交工单：落库的同时完成 E3 自动分类，分类结果与命中关键词一并返回。 */
    @Transactional
    public TicketView create(CreateTicketRequest request) {
        AuthenticatedUser user = currentUser.require();
        if (!user.hasRole(UserRole.USER)) {
            throw forbidden("只有普通用户可以提交工单");
        }
        Ticket ticket = new Ticket();
        ticket.setTicketNo(nextTicketNo());
        ticket.setUserId(user.id());
        ticket.setTitle(request.title().strip());
        ticket.setDescription(request.description().strip());
        ticket.setStatus(TicketStatus.NEW);
        AnalysisHit hit = analysisService.classify(ticket.getTitle(), ticket.getDescription());
        if (hit.targetId() > 0) {
            ticket.setCategoryId(hit.targetId());     // 未分类时保持 NULL
        }
        ticket.setCreateTime(LocalDateTime.now());
        ticketMapper.insert(ticket);
        logService.write(user.id(), "SUBMIT", ticket.getTicketId());
        return view(ticket);
    }

    /** E4 查询：普通用户看本人，客服看可领取与本人处理中的，管理员看全部。 */
    @Transactional(readOnly = true)
    public List<TicketView> list(String scope) {
        AuthenticatedUser user = currentUser.require();
        var query = Wrappers.<Ticket>lambdaQuery();
        if (user.hasRole(UserRole.ADMIN)) {
            // 管理员可见全部
        } else if (user.hasRole(UserRole.CS)) {
            if ("todo".equals(scope)) {
                query.eq(Ticket::getStatus, TicketStatus.NEW).isNull(Ticket::getHandlerId);
            } else if ("mine".equals(scope)) {
                query.eq(Ticket::getHandlerId, user.id());
            }
        } else {
            query.eq(Ticket::getUserId, user.id());
        }
        query.orderByDesc(Ticket::getCreateTime);
        return ticketMapper.selectList(query).stream().map(this::view).toList();
    }

    @Transactional(readOnly = true)
    public TicketView get(long ticketId) {
        return view(requireVisible(ticketId, currentUser.require()));
    }

    /** E6 接单：条件更新保证并发只有一人成功，成功后写 ACCEPT 日志并返回接单后的工单。 */
    @Transactional
    public AcceptResult accept(long ticketId) {
        AuthenticatedUser user = currentUser.require();
        if (!user.hasRole(UserRole.CS)) {
            throw forbidden("只有客服可以接单");
        }
        Ticket ticket = requireVisible(ticketId, user);
        if (!TicketStatus.NEW.equals(ticket.getStatus()) || ticket.getHandlerId() != null) {
            throw conflict("该工单已被领取或已关闭");
        }
        if (ticketMapper.accept(ticketId, user.id()) != 1) {
            throw conflict("该工单已被领取或已关闭");   // 并发中被他人抢先
        }
        logService.write(user.id(), "ACCEPT", ticketId);
        return new AcceptResult(view(ticketMapper.selectById(ticketId)));
    }

    /** E7 方案推荐：按工单取，进入工单即可查看，与接单动作无关，模型只读知识库条目。 */
    @Transactional(readOnly = true)
    public List<RecommendHit> recommendsOf(long ticketId) {
        AuthenticatedUser user = currentUser.require();
        if (!user.hasRole(UserRole.CS)) {
            throw forbidden("只有客服可以查看推荐方案");
        }
        Ticket ticket = requireVisible(ticketId, user);
        return analysisService.recommend(ticket.getTitle(), ticket.getDescription());
    }

    /** E9 关闭：只有处理中的工单可以关闭，写入 close_time，之后会话只读。 */
    @Transactional
    public TicketView close(long ticketId) {
        AuthenticatedUser user = currentUser.require();
        if (!user.hasRole(UserRole.CS)) {
            throw forbidden("只有客服可以关闭工单");
        }
        Ticket ticket = requireVisible(ticketId, user);
        if (ticket.getHandlerId() == null || ticket.getHandlerId() != user.id()) {
            throw conflict("只能关闭自己正在处理的工单");
        }
        if (ticketMapper.close(ticketId) != 1) {
            throw conflict("工单当前状态不允许关闭");
        }
        logService.write(user.id(), "CLOSE", ticketId);
        return view(ticketMapper.selectById(ticketId));
    }

    /** E5 历史检索：对本人历史工单打分，返回前 5 条且得分≥10。 */
    @Transactional(readOnly = true)
    public List<SearchHit> search(String keyword) {
        AuthenticatedUser user = currentUser.require();
        if (!user.hasRole(UserRole.USER)) {
            throw forbidden("只有普通用户可以检索历史工单");
        }
        return analysisService.search(user.id(), keyword);
    }

    private Ticket requireVisible(long ticketId, AuthenticatedUser user) {
        Ticket ticket = ticketMapper.selectById(ticketId);
        if (ticket == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "TICKET_NOT_FOUND", "工单不存在");
        }
        if (user.hasRole(UserRole.ADMIN) || user.hasRole(UserRole.CS)) {
            return ticket;
        }
        if (user.hasRole(UserRole.USER) && ticket.getUserId() == user.id()) {
            return ticket;
        }
        throw new ApiException(HttpStatus.NOT_FOUND, "TICKET_NOT_FOUND", "工单不存在");
    }

    private TicketView view(Ticket ticket) {
        String categoryName = ticket.getCategoryId() == null ? "未分类"
                : categoryDictMapper.selectById(ticket.getCategoryId()) == null ? "未分类"
                : categoryDictMapper.selectById(ticket.getCategoryId()).getCategoryName();
        String handlerName = null;
        if (ticket.getHandlerId() != null) {
            User handler = userMapper.selectById(ticket.getHandlerId());
            handlerName = handler == null ? null : handler.getUsername();
        }
        return TicketView.of(ticket, categoryName, handlerName);
    }

    /** 工单编号：TK＋日期＋4 位当日序号，冲突时重试。 */
    private String nextTicketNo() {
        String prefix = "TK" + LocalDate.now().format(DAY);
        long today = ticketMapper.selectCount(Wrappers.<Ticket>lambdaQuery()
                .likeRight(Ticket::getTicketNo, prefix));
        return prefix + String.format("%04d", today + 1);
    }

    private ApiException forbidden(String message) {
        return new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", message);
    }

    private ApiException conflict(String message) {
        return new ApiException(HttpStatus.CONFLICT, "TICKET_CONFLICT", message);
    }

    /** 接单结果：更新后的工单与推荐方案。 */
    public record AcceptResult(TicketView ticket) {
    }
}
