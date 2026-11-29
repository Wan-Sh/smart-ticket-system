package com.example.ticket.ticket.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.ticket.ticket.entity.Message;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface MessageMapper extends BaseMapper<Message> {

    /** 按发送时间升序取回整段会话，用于回放与溯源；联表带出发送人账号名供前端展示。 */
    @Select("""
            SELECT m.msg_id, m.ticket_id, m.sender_id, m.content, m.send_time,
                   u.username AS sender_name
            FROM t_message m
            LEFT JOIN t_user u ON u.user_id = m.sender_id
            WHERE m.ticket_id = #{ticketId}
            ORDER BY m.send_time ASC, m.msg_id ASC
            """)
    List<Message> findByTicket(@Param("ticketId") long ticketId);
}
