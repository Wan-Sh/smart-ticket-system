package com.example.ticket.ticket.controller;

import com.example.ticket.analysis.AnalysisHit;
import com.example.ticket.analysis.IAnalysisService;
import com.example.ticket.analysis.RecommendHit;
import com.example.ticket.common.response.ApiResponse;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 智能分析控制器：E3 分类预览与 E7 方案推荐，打分逻辑统一在 analysis 包内。 */
@RestController
@RequestMapping("/api/analysis")
@Validated
public class SmartAnalyzeController {

    private final IAnalysisService analysisService;

    public SmartAnalyzeController(IAnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    /** E3 分类预览：低于阈值返回未分类。 */
    @PostMapping("/classify")
    public ApiResponse<AnalysisHit> classify(@RequestBody AnalyzeRequest request) {
        AnalysisHit hit = analysisService.classify(request.title(), request.description());
        return ApiResponse.success(hit == null ? AnalysisHit.none() : hit);
    }

    /** E7 方案推荐：前 3 条且得分不低于 20 的启用知识条目，带答案正文；仅供客服角色调用。 */
    @PreAuthorize("hasRole('CS')")
    @PostMapping("/recommend")
    public ApiResponse<List<RecommendHit>> recommend(@RequestBody AnalyzeRequest request) {
        return ApiResponse.success(analysisService.recommend(request.title(), request.description()));
    }

    /** 分析请求体：标题与正文。 */
    public record AnalyzeRequest(
            @NotBlank @Size(max = 100) String title,
            @NotBlank @Size(max = 2000) String description) {
    }
}
