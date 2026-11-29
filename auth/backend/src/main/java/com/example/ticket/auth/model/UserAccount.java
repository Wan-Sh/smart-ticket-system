package com.example.ticket.auth.model;

/** 数据库模型，绝不直接返回给接口：对应表2-4 t_user 的字段。 */
public record UserAccount(Long id, String username, String passwordHash,
                          String role, Integer status) {
}
