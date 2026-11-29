package com.example.ticket.ticket.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.ticket.ticket.entity.Ticket;
import java.time.LocalDateTime;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface TicketMapper extends BaseMapper<Ticket> {

    /**
     * 接单：只有“状态仍为新建且无处理人”时才更新成功，受影响行数为 1 表示抢到，
     * 为 0 表示已被他人领取或已关闭。WHERE 条件的原子性保证并发接单只有一人成功。
     */
    @Update("""
            UPDATE t_ticket
               SET status = '处理中', handler_id = #{handlerId}, accept_time = CURRENT_TIMESTAMP
             WHERE ticket_id = #{ticketId} AND status = '新建' AND handler_id IS NULL
            """)
    int accept(@Param("ticketId") long ticketId, @Param("handlerId") long handlerId);

    /** 关闭：只有“处理中”的工单可以关闭，写入关闭时间。 */
    @Update("""
            UPDATE t_ticket
               SET status = '已关闭', close_time = CURRENT_TIMESTAMP
             WHERE ticket_id = #{ticketId} AND status = '处理中'
            """)
    int close(@Param("ticketId") long ticketId);

    /** 回复消息的同一事务内刷新最后回复时间。 */
    @Update("""
            UPDATE t_ticket
               SET last_reply_time = #{replyTime}
             WHERE ticket_id = #{ticketId} AND status = '处理中'
            """)
    int touchLastReply(@Param("ticketId") long ticketId, @Param("replyTime") LocalDateTime replyTime);
}
