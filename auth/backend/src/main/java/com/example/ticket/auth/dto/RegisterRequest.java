package com.example.ticket.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** E1 注册输入：账号 4～32 位字母数字（区分大小写），密码 8～32 位可见 ASCII 且须含字母和数字。 */
public record RegisterRequest(
        @NotBlank(message = "账号不能为空")
        @Pattern(regexp = "^[A-Za-z0-9]{4,32}$", message = "账号需为 4～32 位字母或数字")
        String username,

        @NotBlank(message = "密码不能为空")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)[\\x21-\\x7E]{8,32}$",
                 message = "密码需为 8～32 位，须含字母和数字，可使用特殊符号，不能含空格或中文")
        String password) {
}
