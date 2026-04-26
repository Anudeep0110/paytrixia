package com.paytrixia.backend.controller;

import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.paytrixia.backend.api.ApiResponse;
import com.paytrixia.backend.service.RuleService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/rules")
public class RuleController {
    private final RuleService ruleService;

    public RuleController(RuleService ruleService) {
        this.ruleService = ruleService;
    }

    @GetMapping
    public ApiResponse<ArrayNode> listRules(
            @RequestParam(required = false) String ruleType,
            @RequestParam(required = false) String status
    ) {
        return ApiResponse.ok(ruleService.listRules(ruleType, status));
    }

    @PostMapping
    public ApiResponse<ObjectNode> createRule(@RequestBody Map<String, Object> payload) {
        return ApiResponse.ok(ruleService.createRule(payload), "Rule created");
    }

    @GetMapping("/{ruleId}")
    public ApiResponse<ObjectNode> getRule(@PathVariable String ruleId) {
        return ApiResponse.ok(ruleService.getRule(ruleId));
    }

    @PatchMapping("/{ruleId}")
    public ApiResponse<ObjectNode> patchRule(@PathVariable String ruleId, @RequestBody Map<String, Object> payload) {
        return ApiResponse.ok(ruleService.updateRule(ruleId, payload), "Rule updated");
    }

    @PostMapping("/{ruleId}/activate")
    public ApiResponse<ObjectNode> activateRule(@PathVariable String ruleId) {
        return ApiResponse.ok(ruleService.activateRule(ruleId), "Rule activated");
    }

    @GetMapping("/active-snapshot")
    public ApiResponse<ObjectNode> activeSnapshot() {
        return ApiResponse.ok(ruleService.activeSnapshot());
    }
}
