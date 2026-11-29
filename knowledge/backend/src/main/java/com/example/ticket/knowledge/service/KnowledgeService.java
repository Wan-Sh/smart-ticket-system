package com.example.ticket.knowledge.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.ticket.common.exception.ApiException;
import com.example.ticket.knowledge.dto.KnowledgeRequest;
import com.example.ticket.knowledge.entity.KnowledgeItem;
import com.example.ticket.log.service.OperationLogService;
import com.example.ticket.security.AuthenticatedUser;
import com.example.ticket.security.CurrentUser;
import com.example.ticket.security.UserRole;
import com.example.ticket.ticket.mapper.KnowledgeMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** E11 维护知识库：管理员新增、修改、删除条目，每次变更写 KB_EDIT 日志。 */
@Service
public class KnowledgeService {

    private final KnowledgeMapper knowledgeMapper;
    private final OperationLogService logService;
    private final CurrentUser currentUser;

    public KnowledgeService(KnowledgeMapper knowledgeMapper, OperationLogService logService,
            CurrentUser currentUser) {
        this.knowledgeMapper = knowledgeMapper;
        this.logService = logService;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public List<KnowledgeItem> list() {
        AuthenticatedUser user = currentUser.require();
        if (user.hasRole(UserRole.ADMIN)) {
            return knowledgeMapper.selectList(Wrappers.<KnowledgeItem>lambdaQuery()
                    .orderByDesc(KnowledgeItem::getUpdateTime));
        }
        return knowledgeMapper.selectEnabled();
    }

    @Transactional
    public KnowledgeItem create(KnowledgeRequest request) {
        AuthenticatedUser user = requireAdmin();
        KnowledgeItem item = new KnowledgeItem();
        apply(item, request);
        item.setCreatorId(user.id());
        item.setUseCount(0);
        item.setStatus(request.status() == null ? 1 : request.status());
        item.setUpdateTime(LocalDateTime.now());
        knowledgeMapper.insert(item);
        logService.write(user.id(), "KB_EDIT", item.getKbId());
        return item;
    }

    @Transactional
    public KnowledgeItem update(long kbId, KnowledgeRequest request) {
        AuthenticatedUser user = requireAdmin();
        KnowledgeItem item = knowledgeMapper.selectById(kbId);
        if (item == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "KNOWLEDGE_NOT_FOUND", "知识库条目不存在");
        }
        apply(item, request);
        if (request.status() != null) {
            item.setStatus(request.status());
        }
        item.setUpdateTime(LocalDateTime.now());
        knowledgeMapper.updateById(item);
        logService.write(user.id(), "KB_EDIT", kbId);
        return item;
    }

    @Transactional
    public void delete(long kbId) {
        AuthenticatedUser user = requireAdmin();
        if (knowledgeMapper.deleteById(kbId) != 1) {
            throw new ApiException(HttpStatus.NOT_FOUND, "KNOWLEDGE_NOT_FOUND", "知识库条目不存在");
        }
        logService.write(user.id(), "KB_EDIT", kbId);
    }

    /** E7 第 7 步：客服采纳推荐方案，累加被采纳次数，并写 KB_EDIT 日志。 */
    @Transactional
    public KnowledgeItem adopt(long kbId) {
        AuthenticatedUser user = currentUser.require();
        if (!user.hasRole(UserRole.CS)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "只有客服可以采纳方案");
        }
        KnowledgeItem item = knowledgeMapper.selectById(kbId);
        if (item == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "KNOWLEDGE_NOT_FOUND", "知识库条目不存在");
        }
        item.setUseCount(item.getUseCount() == null ? 1 : item.getUseCount() + 1);
        item.setUpdateTime(LocalDateTime.now());
        knowledgeMapper.updateById(item);
        logService.write(user.id(), "KB_EDIT", kbId);
        return item;
    }

    private void apply(KnowledgeItem item, KnowledgeRequest request) {
        item.setQuestion(request.question().strip());
        item.setAnswer(request.answer().strip());
        item.setKeywords(request.keywords().strip());
        item.setCategoryId(request.categoryId());
    }

    private AuthenticatedUser requireAdmin() {
        AuthenticatedUser user = currentUser.require();
        if (!user.hasRole(UserRole.ADMIN)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "只有管理员可以维护知识库");
        }
        return user;
    }
}
