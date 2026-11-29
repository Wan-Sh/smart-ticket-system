package com.example.ticket.analysis;

import java.util.List;

/**
 * 一次打分的结果：targetId 为分类 ID 或知识条目 ID／工单 ID，label 为展示名称，
 * score 为 0～100 的得分，hits 为命中的关键词（未分类时为空）。
 */
public record AnalysisHit(long targetId, String label, double score, List<String> hits) {

    public AnalysisHit {
        hits = hits == null ? List.of() : List.copyOf(hits);
    }

    public static AnalysisHit none() {
        return new AnalysisHit(0L, "未分类", 0, List.of());
    }
}
