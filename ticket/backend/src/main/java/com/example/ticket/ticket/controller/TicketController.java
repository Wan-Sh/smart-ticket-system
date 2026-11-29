package com.example.ticket.ticket.controller;

import com.example.ticket.common.response.ApiResponse;
import com.example.ticket.ticket.dto.CreateTicketRequest;
import com.example.ticket.ticket.service.TicketService;
import com.example.ticket.ticket.vo.TicketView;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 工单写入控制器：提交、接单、关闭（读操作见 TicketQueryController）。 */
@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    /** E2 提交工单（含 E3 自动分类）。 */
    @PostMapping
    public ApiResponse<TicketView> submit(@Valid @RequestBody CreateTicketRequest request) {
        return ApiResponse.success(ticketService.create(request));
    }

    /** E6 接单：条件更新成功才返回，并附带 E7 前 3 条推荐方案。 */
    @PostMapping("/{ticketId}/accept")
    public ApiResponse<TicketService.AcceptResult> accept(@PathVariable long ticketId) {
        return ApiResponse.success(ticketService.accept(ticketId));
    }

    /** E9 关闭工单：只允许处理人关闭自己的处理中工单。 */
    @PostMapping("/{ticketId}/close")
    public ApiResponse<TicketView> close(@PathVariable long ticketId) {
        return ApiResponse.success(ticketService.close(ticketId));
    }
}
