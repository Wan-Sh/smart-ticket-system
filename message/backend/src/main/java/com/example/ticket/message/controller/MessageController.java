package com.example.ticket.message.controller;

import com.example.ticket.common.response.ApiResponse;
import com.example.ticket.message.service.MessageService;
import com.example.ticket.ticket.entity.Message;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 消息控制器：会话回放与发送。 */
@RestController
@RequestMapping("/api/tickets/{ticketId}/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    /** E8 加载该工单全部会话记录（按时间升序）。 */
    @GetMapping
    public ApiResponse<List<Message>> list(@PathVariable long ticketId) {
        return ApiResponse.success(messageService.list(ticketId));
    }

    /** E8 发送消息：内容非空、工单处理中才允许写入。 */
    @PostMapping
    public ApiResponse<Message> send(@PathVariable long ticketId,
            @Valid @RequestBody SendMessageRequest request) {
        return ApiResponse.success(messageService.send(ticketId, request.content()));
    }

    public record SendMessageRequest(
            @NotBlank(message = "回复内容不能为空")
            @Size(max = 1000, message = "回复内容不能超过 1000 个字符")
            String content) {
    }
}
