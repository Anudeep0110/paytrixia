package com.paytrixia.backend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.paytrixia.backend.api.ApiResponse;
import com.paytrixia.backend.api.ApiResponseFactory;
import com.paytrixia.backend.service.ComparisonService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/comparisons")
public class ComparisonController {
    private final ComparisonService comparisonService;

    public ComparisonController(ComparisonService comparisonService) {
        this.comparisonService = comparisonService;
    }

    @PostMapping
    public ApiResponse<ObjectNode> createComparison(@RequestBody Map<String, Object> payload) {
        return ApiResponse.ok(comparisonService.createComparison(payload), "Comparison created");
    }

    @GetMapping
    public ApiResponse<JsonNode> listComparisons(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit
    ) {
        return ApiResponseFactory.paged(comparisonService.listComparisons(search, page, limit));
    }

    @GetMapping("/{comparisonId}")
    public ApiResponse<ObjectNode> getComparison(@PathVariable String comparisonId) {
        return ApiResponse.ok(comparisonService.getComparison(comparisonId));
    }

    @GetMapping("/{comparisonId}/table")
    public ApiResponse<ObjectNode> getComparisonTable(@PathVariable String comparisonId) {
        return ApiResponse.ok(comparisonService.comparisonTable(comparisonId));
    }
}
