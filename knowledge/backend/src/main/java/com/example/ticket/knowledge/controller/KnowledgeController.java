package com.example.ticket.knowledge.controller;

import com.example.ticket.common.response.ApiResponse;
import com.example.ticket.knowledge.dto.KnowledgeRequest;
import com.example.ticket.knowledge.entity.KnowledgeItem;
import com.example.ticket.knowledge.service.KnowledgeService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 知识库控制器：E11 维护条目，E7 采纳推荐方案。 */
@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {

    private final KnowledgeService knowledgeService;

    public KnowledgeController(KnowledgeService knowledgeService) {
        this.knowledgeService = knowledgeService;
    }

    @GetMapping
    public ApiResponse<List<KnowledgeItem>> list() {
        return ApiResponse.success(knowledgeService.list());
    }

    @PostMapping
    public ApiResponse<KnowledgeItem> create(@Valid @RequestBody KnowledgeRequest request) {
        return ApiResponse.success(knowledgeService.create(request));
    }

    @PutMapping("/{kbId}")
    public ApiResponse<KnowledgeItem> update(@PathVariable long kbId,
            @Valid @RequestBody KnowledgeRequest request) {
        return ApiResponse.success(knowledgeService.update(kbId, request));
    }

    @DeleteMapping("/{kbId}")
    public ApiResponse<Void> delete(@PathVariable long kbId) {
        knowledgeService.delete(kbId);
        return ApiResponse.success(null);
    }

    /** E7 采纳方案：累加被采纳次数。 */
    @PostMapping("/{kbId}/adopt")
    public ApiResponse<KnowledgeItem> adopt(@PathVariable long kbId) {
        return ApiResponse.success(knowledgeService.adopt(kbId));
    }
}
