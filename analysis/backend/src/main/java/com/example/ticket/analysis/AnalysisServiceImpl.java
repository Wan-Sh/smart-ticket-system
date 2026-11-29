package com.example.ticket.analysis;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.ticket.knowledge.entity.KnowledgeItem;
import com.example.ticket.ticket.entity.CategoryDict;
import com.example.ticket.ticket.entity.Ticket;
import com.example.ticket.ticket.mapper.CategoryDictMapper;
import com.example.ticket.ticket.mapper.KnowledgeMapper;
import com.example.ticket.ticket.mapper.TicketMapper;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 关键词命中率打分：score = 100 × (标题命中数 × titleWeight + 描述命中数) / 关键词总数，
 * 标题命中权重默认 1.5，无关词只计入分母，得分封顶 100。
 * 单次打分的时间复杂度为 O(n·m)，n 为文本长度，m 为关键词总数。
 */
@Service
public class AnalysisServiceImpl implements IAnalysisService {

    private static final int MAX_KEYWORDS = 20;

    private final CategoryDictMapper categoryDictMapper;
    private final KnowledgeMapper knowledgeMapper;
    private final TicketMapper ticketMapper;
    private final double titleWeight;
    private final double categoryMinScore;
    private final double recommendMinScore;
    private final double searchMinScore;
    private final int recommendTop;
    private final int searchTop;

    public AnalysisServiceImpl(CategoryDictMapper categoryDictMapper, KnowledgeMapper knowledgeMapper,
            TicketMapper ticketMapper,
            @Value("${app.analysis.title-weight:1.5}") double titleWeight,
            @Value("${app.analysis.category-min-score:20}") double categoryMinScore,
            @Value("${app.analysis.recommend-min-score:20}") double recommendMinScore,
            @Value("${app.analysis.search-min-score:10}") double searchMinScore,
            @Value("${app.analysis.recommend-top:3}") int recommendTop,
            @Value("${app.analysis.search-top:5}") int searchTop) {
        this.categoryDictMapper = categoryDictMapper;
        this.knowledgeMapper = knowledgeMapper;
        this.ticketMapper = ticketMapper;
        this.titleWeight = titleWeight <= 0 ? 1.5 : titleWeight;
        this.categoryMinScore = categoryMinScore <= 0 ? 20 : categoryMinScore;
        this.recommendMinScore = recommendMinScore <= 0 ? 20 : recommendMinScore;
        this.searchMinScore = searchMinScore <= 0 ? 10 : searchMinScore;
        this.recommendTop = recommendTop <= 0 ? 3 : recommendTop;
        this.searchTop = searchTop <= 0 ? 5 : searchTop;
    }

    @Override
    @Transactional(readOnly = true)
    public AnalysisHit classify(String title, String description) {
        AnalysisHit best = AnalysisHit.none();
        for (CategoryDict dict : categoryDictMapper.selectEnabled()) {
            AnalysisHit hit = score(title, description, dict.getCategoryId(), dict.getCategoryName(),
                    splitKeywords(dict.getKeywords(), 30));
            if (hit.score() > best.score()) {
                best = hit;
            }
        }
        // 全不命中或低于阈值：记为“未分类”
        return best.score() >= categoryMinScore ? best : AnalysisHit.none();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RecommendHit> recommend(String title, String description) {
        List<RecommendHit> result = new ArrayList<>();
        for (KnowledgeItem item : knowledgeMapper.selectEnabled()) {
            AnalysisHit hit = score(title, description, item.getKbId(), item.getQuestion(),
                    splitKeywords(item.getKeywords(), MAX_KEYWORDS));
            if (hit.score() >= recommendMinScore && !hit.hits().isEmpty()) {
                result.add(new RecommendHit(item.getKbId(), item.getQuestion(), item.getAnswer(),
                        hit.score(), hit.hits()));
            }
        }
        return result.stream()
                .sorted(Comparator.comparingDouble(RecommendHit::score).reversed()
                        .thenComparing(RecommendHit::kbId))
                .limit(recommendTop)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SearchHit> search(long userId, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }
        List<String> tokens = splitKeywords(keyword, MAX_KEYWORDS);
        if (tokens.isEmpty()) {
            return List.of();
        }
        List<Ticket> tickets = ticketMapper.selectList(Wrappers.<Ticket>lambdaQuery()
                .eq(Ticket::getUserId, userId));
        List<SearchHit> result = new ArrayList<>();
        for (Ticket ticket : tickets) {
            // 工单编号也计入描述文本，便于用编号片段检索
            AnalysisHit hit = score(ticket.getTitle(),
                    ticket.getDescription() + " " + ticket.getTicketNo(),
                    ticket.getTicketId(), ticket.getTicketNo(), tokens);
            if (hit.score() >= searchMinScore && !hit.hits().isEmpty()) {
                result.add(new SearchHit(hit.targetId(), ticket.getTicketNo(), ticket.getTitle(),
                        hit.score(), hit.hits()));
            }
        }
        return result.stream()
                .sorted(Comparator.comparingDouble(SearchHit::score).reversed()
                        .thenComparing(SearchHit::ticketId))
                .limit(searchTop)
                .toList();
    }

    /** 核心打分方法：三个业务接口共用，返回候选标识、得分与命中关键词。 */
    private AnalysisHit score(String title, String body, long targetId, String label,
            List<String> keywords) {
        String safeTitle = title == null ? "" : title;
        String safeBody = body == null ? "" : body;
        double numerator = 0;
        List<String> hits = new ArrayList<>();
        for (String keyword : keywords) {
            if (safeTitle.contains(keyword)) {
                numerator += titleWeight;   // 标题命中：权重放大
                hits.add(keyword);
            } else if (safeBody.contains(keyword)) {
                numerator += 1;             // 描述命中：按 1 计分
                hits.add(keyword);
            }
        }
        double raw = keywords.isEmpty() ? 0 : 100 * numerator / keywords.size();
        double score = Math.min(100, Math.round(raw * 10) / 10.0);
        return new AnalysisHit(targetId, label, score, hits);
    }

    private List<String> splitKeywords(String keywords, int max) {
        if (keywords == null || keywords.isBlank()) {
            return List.of();
        }
        List<String> result = new ArrayList<>();
        for (String keyword : keywords.split("[,，\\s、]+")) {
            String trimmed = keyword.strip();
            if (!trimmed.isEmpty() && result.size() < max) {
                result.add(trimmed);
            }
        }
        return result;
    }
}
