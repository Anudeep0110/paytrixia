package com.paytrixia.backend.controller;

import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.paytrixia.backend.api.ApiResponse;
import com.paytrixia.backend.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {
    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public ApiResponse<ObjectNode> summary() {
        return ApiResponse.ok(dashboardService.summary());
    }

    @GetMapping("/trend")
    public ApiResponse<ArrayNode> trend(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to
    ) {
        return ApiResponse.ok(dashboardService.trend(from, to));
    }

    @GetMapping("/alerts")
    public ApiResponse<ArrayNode> alerts() {
        return ApiResponse.ok(dashboardService.alerts());
    }

    @GetMapping("/recent-activities")
    public ApiResponse<ArrayNode> recentActivities() {
        return ApiResponse.ok(dashboardService.recentActivities());
    }
}
