package com.example.ticket.ticket.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.ticket.knowledge.entity.KnowledgeItem;
import java.util.List;
import org.apache.ibatis.annotations.Select;

public interface KnowledgeMapper extends BaseMapper<KnowledgeItem> {

    /** 推荐与检索只使用启用中的知识库条目。 */
    @Select("""
            SELECT kb_id, question, answer, keywords, category_id, creator_id, update_time, use_count, status
            FROM t_knowledge
            WHERE status = 1
            ORDER BY kb_id
            """)
    List<KnowledgeItem> selectEnabled();
}
