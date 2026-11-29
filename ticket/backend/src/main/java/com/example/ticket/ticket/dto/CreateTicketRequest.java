package com.example.ticket.ticket.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** E2 提交工单的输入：标题与问题描述，均做了长度与非空校验。 */
public record CreateTicketRequest(
        @NotBlank(message = "工单标题不能为空")
        @Size(max = 100, message = "工单标题不能超过 100 个字符")
        String title,

        @NotBlank(message = "问题描述不能为空")
        @Size(min = 1, max = 2000, message = "问题描述为 1～2000 个字符")
        String description) {
}
