package com.example.ticket.auth.mapper;

import com.example.ticket.auth.model.UserAccount;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** 认证用查询：直接读 t_user（角色为单列 role，不再需要角色关联表）。 */
@Mapper
public interface UserAccountMapper {

    @Select("SELECT user_id AS id, username, password AS passwordHash, role, status FROM t_user WHERE username = #{username}")
    UserAccount findByUsername(@Param("username") String username);

    @Select("SELECT user_id AS id, username, password AS passwordHash, role, status FROM t_user WHERE user_id = #{id}")
    UserAccount findById(@Param("id") long id);
}
