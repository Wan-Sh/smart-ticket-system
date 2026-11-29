package com.example.ticket.ticket.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.ticket.ticket.entity.CategoryDict;
import java.util.List;
import org.apache.ibatis.annotations.Select;

public interface CategoryDictMapper extends BaseMapper<CategoryDict> {

    /** 只取启用的词典条目，禁用分类不参与打分。 */
    @Select("""
            SELECT category_id, category_name, keywords, status
            FROM t_category_dict
            WHERE status = 1
            ORDER BY category_id
            """)
    List<CategoryDict> selectEnabled();
}
