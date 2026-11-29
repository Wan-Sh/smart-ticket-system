package com.example.ticket.stat.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.ticket.common.exception.ApiException;
import com.example.ticket.security.AuthenticatedUser;
import com.example.ticket.security.CurrentUser;
import com.example.ticket.security.UserRole;
import com.example.ticket.ticket.TicketStatus;
import com.example.ticket.ticket.entity.Ticket;
import com.example.ticket.ticket.mapper.CategoryDictMapper;
import com.example.ticket.ticket.mapper.TicketMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** E10 查看工单统计：按状态、按分类统计工单数量。 */
@Service
public class StatService {

    private final TicketMapper ticketMapper;
    private final CategoryDictMapper categoryDictMapper;
    private final CurrentUser currentUser;

    public StatService(TicketMapper ticketMapper, CategoryDictMapper categoryDictMapper,
            CurrentUser currentUser) {
        this.ticketMapper = ticketMapper;
        this.categoryDictMapper = categoryDictMapper;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> overview() {
        AuthenticatedUser user = currentUser.require();
        if (!user.hasRole(UserRole.ADMIN)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "只有管理员可以查看统计");
        }
        long total = ticketMapper.selectCount(null);
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (String status : List.of(TicketStatus.NEW, TicketStatus.PROCESSING, TicketStatus.CLOSED)) {
            byStatus.put(status, ticketMapper.selectCount(Wrappers.<Ticket>lambdaQuery()
                    .eq(Ticket::getStatus, status)));
        }
        Map<String, Long> byCategory = new LinkedHashMap<>();
        for (var dict : categoryDictMapper.selectEnabled()) {
            byCategory.put(dict.getCategoryName(), ticketMapper.selectCount(Wrappers.<Ticket>lambdaQuery()
                    .eq(Ticket::getCategoryId, dict.getCategoryId())));
        }
        byCategory.put("未分类", ticketMapper.selectCount(Wrappers.<Ticket>lambdaQuery()
                .isNull(Ticket::getCategoryId)));
        // 高频问题：按工单标题聚合，给出出现次数最多的 5 条，供管理员沉淀为知识库条目
        List<Map<String, Object>> hotTitles = ticketMapper.selectMaps(Wrappers.<Ticket>query()
                .select("title", "count(*) AS cnt")
                .groupBy("title")
                .orderByDesc("cnt")
                .last("limit 5"));
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", total);
        result.put("byStatus", byStatus);
        result.put("byCategory", byCategory);
        result.put("hotTitles", hotTitles);
        return result;
    }
}
