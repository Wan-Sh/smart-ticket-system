package com.example.ticket.analysis;

import java.util.List;

/**
 * 智能分析服务：关键词命中率打分在 AnalysisServiceImpl 的 score 方法中实现，
 * 自动分类（E3）、方案推荐（E7）、历史检索（E5）三个接口共用同一套打分规则。
 */
public interface IAnalysisService {

    /** E3 自动分类：取最高分分类，低于阈值返回 null（记为“未分类”）。 */
    AnalysisHit classify(String title, String description);

    /** E7 方案推荐：按得分降序取前 3 条且得分不低于阈值，只取启用的知识条目，结果带答案正文。 */
    List<RecommendHit> recommend(String title, String description);

    /** E5 历史检索：对本人历史工单打分，按得分降序取前 5 条且得分不低于阈值，结果带工单编号。 */
    List<SearchHit> search(long userId, String keyword);
}
