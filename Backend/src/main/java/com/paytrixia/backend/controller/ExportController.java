package com.paytrixia.backend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.paytrixia.backend.api.ApiResponse;
import com.paytrixia.backend.api.ApiResponseFactory;
import com.paytrixia.backend.service.ExportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/exports")
public class ExportController {
    private final ExportService exportService;

    public ExportController(ExportService exportService) {
        this.exportService = exportService;
    }

    @PostMapping
    public ApiResponse<ObjectNode> createExport(@RequestBody Map<String, Object> payload) {
        return ApiResponse.ok(exportService.createExport(payload), "Export generated");
    }

    @GetMapping
    public ApiResponse<JsonNode> listExports(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit
    ) {
        return ApiResponseFactory.paged(exportService.listExports(status, page, limit));
    }

    @GetMapping("/{exportId}")
    public ApiResponse<ObjectNode> getExport(@PathVariable String exportId) {
        return ApiResponse.ok(exportService.getExport(exportId));
    }

    @GetMapping("/{exportId}/download")
    public ApiResponse<ObjectNode> downloadExport(@PathVariable String exportId) {
        return ApiResponse.ok(exportService.downloadExport(exportId));
    }
}
