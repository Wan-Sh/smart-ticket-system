package com.example.ticket.knowledge.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** E11 知识库条目输入：问题、解决方案与关键词集合。 */
public record KnowledgeRequest(
        @NotBlank(message = "问题标题不能为空")
        @Size(max = 200, message = "问题标题不能超过 200 个字符")
        String question,

        @NotBlank(message = "解决方案不能为空")
        @Size(max = 2000, message = "解决方案不能超过 2000 个字符")
        String answer,

        @NotBlank(message = "关键词不能为空")
        @Size(max = 255, message = "关键词集合不能超过 255 个字符")
        String keywords,

        Long categoryId,
        Integer status) {
}
