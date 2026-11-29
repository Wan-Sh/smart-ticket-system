package com.example.ticket.analysis;

import java.util.List;

/**
 * 一条推荐方案：知识条目编号、问题、解决方案文本、0～100 的得分与命中的关键词。
 * 与 AnalysisHit 的区别是带上答案正文，供客服直接查看解决办法。
 */
public record RecommendHit(long kbId, String question, String answer, double score, List<String> hits) {

    public RecommendHit {
        hits = hits == null ? List.of() : List.copyOf(hits);
    }
}
