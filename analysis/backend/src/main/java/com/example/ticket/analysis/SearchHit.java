package com.example.ticket.analysis;

import java.util.List;

/**
 * E5 历史检索的一条结果：工单编号与标题直接取工单表字段，
 * score 为 0～100 的命中率得分，hits 为命中的关键词。
 */
public record SearchHit(long ticketId, String ticketNo, String title, double score, List<String> hits) {

    public SearchHit {
        hits = hits == null ? List.of() : List.copyOf(hits);
    }
}
