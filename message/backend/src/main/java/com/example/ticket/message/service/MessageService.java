package com.example.ticket.message.service;

import com.example.ticket.common.exception.ApiException;
import com.example.ticket.log.service.OperationLogService;
import com.example.ticket.security.AuthenticatedUser;
import com.example.ticket.security.CurrentUser;
import com.example.ticket.security.UserRole;
import com.example.ticket.ticket.TicketStatus;
import com.example.ticket.ticket.entity.Ticket;
import com.example.ticket.ticket.entity.Message;
import com.example.ticket.ticket.mapper.MessageMapper;
import com.example.ticket.ticket.mapper.TicketMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** E8 回复工单：消息与最后回复时间同事务写入，关闭后会话只读。 */
@Service
public class MessageService {

    private final MessageMapper messageMapper;
    private final TicketMapper ticketMapper;
    private final OperationLogService logService;
    private final CurrentUser currentUser;

    public MessageService(MessageMapper messageMapper, TicketMapper ticketMapper,
            OperationLogService logService, CurrentUser currentUser) {
        this.messageMapper = messageMapper;
        this.ticketMapper = ticketMapper;
        this.logService = logService;
        this.currentUser = currentUser;
    }

    /** 按发送时间升序取回整段会话，用户端 0.5s 轮询调用。 */
    @Transactional(readOnly = true)
    public List<Message> list(long ticketId) {
        requireVisible(ticketId, currentUser.require());
        return messageMapper.findByTicket(ticketId);
    }

    @Transactional
    public Message send(long ticketId, String content) {
        AuthenticatedUser user = currentUser.require();
        Ticket ticket = requireVisible(ticketId, user);
        String text = content == null ? "" : content.strip();
        if (text.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "MESSAGE_EMPTY", "回复内容不能为空");
        }
        if (text.length() > 1000) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "MESSAGE_TOO_LONG", "回复内容不能超过 1000 个字符");
        }
        if (!TicketStatus.PROCESSING.equals(ticket.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT, "TICKET_CLOSED", "工单已关闭，会话只读");
        }
        boolean participant = (user.hasRole(UserRole.USER) && ticket.getUserId() == user.id())
                || (user.hasRole(UserRole.CS) && ticket.getHandlerId() != null && ticket.getHandlerId() == user.id());
        if (!participant) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "只有工单提交人和当前处理人可以回复");
        }

        Message message = new Message();
        message.setTicketId(ticketId);
        message.setSenderId(user.id());
        message.setContent(text);
        message.setSendTime(LocalDateTime.now());
        messageMapper.insert(message);
        // 同一事务内刷新最后回复时间：工单已被并发关闭时影响行数为 0，整体回滚
        if (ticketMapper.touchLastReply(ticketId, message.getSendTime()) != 1) {
            throw new ApiException(HttpStatus.CONFLICT, "TICKET_CLOSED", "工单已关闭，会话只读");
        }
        logService.write(user.id(), "REPLY", ticketId);
        return message;
    }

    private Ticket requireVisible(long ticketId, AuthenticatedUser user) {
        Ticket ticket = ticketMapper.selectById(ticketId);
        if (ticket == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "TICKET_NOT_FOUND", "工单不存在");
        }
        if (user.hasRole(UserRole.ADMIN) || user.hasRole(UserRole.CS)) {
            return ticket;
        }
        if (user.hasRole(UserRole.USER) && ticket.getUserId() == user.id()) {
            return ticket;
        }
        throw new ApiException(HttpStatus.NOT_FOUND, "TICKET_NOT_FOUND", "工单不存在");
    }
}
