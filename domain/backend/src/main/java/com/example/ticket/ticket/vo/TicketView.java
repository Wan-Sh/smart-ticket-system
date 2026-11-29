package com.example.ticket.ticket.vo;

import com.example.ticket.ticket.entity.Ticket;
import java.time.LocalDateTime;

/** 工单视图：对外只暴露报告表2-5 已有字段，分类以分类名称展示。 */
public record TicketView(Long ticketId, String ticketNo, Long userId, String title, String description,
        Long categoryId, String categoryName, String status, Long handlerId, String handlerName,
        LocalDateTime createTime, LocalDateTime acceptTime, LocalDateTime closeTime,
        LocalDateTime lastReplyTime) {

    public static TicketView of(Ticket ticket, String categoryName, String handlerName) {
        return new TicketView(ticket.getTicketId(), ticket.getTicketNo(), ticket.getUserId(),
                ticket.getTitle(), ticket.getDescription(), ticket.getCategoryId(), categoryName,
                ticket.getStatus(), ticket.getHandlerId(), handlerName, ticket.getCreateTime(),
                ticket.getAcceptTime(), ticket.getCloseTime(), ticket.getLastReplyTime());
    }
}
