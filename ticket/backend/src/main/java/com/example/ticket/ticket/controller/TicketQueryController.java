package com.example.ticket.ticket.controller;

import com.example.ticket.analysis.RecommendHit;
import com.example.ticket.analysis.SearchHit;
import com.example.ticket.common.response.ApiResponse;
import com.example.ticket.ticket.service.TicketService;
import com.example.ticket.ticket.vo.TicketView;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 工单查询控制器：列表、详情、历史检索（E4、E5）。 */
@RestController
@RequestMapping("/api/tickets")
public class TicketQueryController {

    private final TicketService ticketService;

    public TicketQueryController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    /** E4 查询工单列表：scope=todo 待办、mine 我处理的，缺省按角色返回。 */
    @GetMapping
    public ApiResponse<List<TicketView>> list(@RequestParam(required = false) String scope) {
        return ApiResponse.success(ticketService.list(scope));
    }

    /** E5 历史工单检索：返回前 5 条且得分不低于 10 的工单。 */
    @GetMapping("/search")
    public ApiResponse<List<SearchHit>> search(@RequestParam String keyword) {
        return ApiResponse.success(ticketService.search(keyword));
    }

    /** E4 工单详情（含分类名、处理人名）。 */
    @GetMapping("/{ticketId}")
    public ApiResponse<TicketView> detail(@PathVariable long ticketId) {
        return ApiResponse.success(ticketService.get(ticketId));
    }

    /** E7 方案推荐：按工单取，返回带答案的知识条目，进入工单即可查看。 */
    @GetMapping("/{ticketId}/recommends")
    public ApiResponse<List<RecommendHit>> recommends(@PathVariable long ticketId) {
        return ApiResponse.success(ticketService.recommendsOf(ticketId));
    }
}
