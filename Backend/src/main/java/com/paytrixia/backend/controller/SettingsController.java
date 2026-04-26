package com.paytrixia.backend.controller;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.paytrixia.backend.api.ApiResponse;
import com.paytrixia.backend.api.ApiResponseFactory;
import com.paytrixia.backend.service.SettingsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/settings")
public class SettingsController {
    private final SettingsService settingsService;

    public SettingsController(SettingsService settingsService) {
        this.settingsService = settingsService;
    }

    @GetMapping("/company")
    public ApiResponse<ObjectNode> company() {
        return ApiResponse.ok(settingsService.getCompany());
    }

    @PatchMapping("/company")
    public ApiResponse<ObjectNode> patchCompany(@RequestBody ObjectNode payload) {
        return ApiResponse.ok(settingsService.patchCompany(payload), "Company settings updated");
    }

    @GetMapping("/payroll-defaults")
    public ApiResponse<ObjectNode> payrollDefaults() {
        return ApiResponse.ok(settingsService.getPayrollDefaults());
    }

    @PatchMapping("/payroll-defaults")
    public ApiResponse<ObjectNode> patchPayrollDefaults(@RequestBody ObjectNode payload) {
        return ApiResponse.ok(settingsService.patchPayrollDefaults(payload), "Payroll defaults updated");
    }

    @GetMapping("/audit-logs")
    public ApiResponse<?> auditLogs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(required = false) String entityType
    ) {
        return ApiResponseFactory.paged(settingsService.auditLogs(page, limit, entityType));
    }
}
