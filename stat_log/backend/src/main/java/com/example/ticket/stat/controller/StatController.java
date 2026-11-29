package com.example.ticket.stat.controller;

import com.example.ticket.common.response.ApiResponse;
import com.example.ticket.stat.service.StatService;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** E10 统计控制器：管理员查看工单量与状态、分类分布。 */
@RestController
@RequestMapping("/api/stat")
public class StatController {

    private final StatService statService;

    public StatController(StatService statService) {
        this.statService = statService;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> overview() {
        return ApiResponse.success(statService.overview());
    }
}
