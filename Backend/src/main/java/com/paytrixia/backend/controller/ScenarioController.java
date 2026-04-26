package com.paytrixia.backend.controller;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.paytrixia.backend.api.ApiResponse;
import com.paytrixia.backend.service.ScenarioService;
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
@RequestMapping("/api/v1/scenarios")
public class ScenarioController {
    private final ScenarioService scenarioService;

    public ScenarioController(ScenarioService scenarioService) {
        this.scenarioService = scenarioService;
    }

    @PostMapping
    public ApiResponse<ObjectNode> createScenario(@RequestBody Map<String, Object> payload) {
        return ApiResponse.ok(scenarioService.createScenario(payload), "Scenario created");
    }

    @GetMapping
    public ApiResponse<ObjectNode> listScenarios(
            @RequestParam(required = false) String employeeId,
            @RequestParam(required = false) String status
    ) {
        return ApiResponse.ok(scenarioService.listScenarios(employeeId, status));
    }

    @GetMapping("/{scenarioId}")
    public ApiResponse<ObjectNode> getScenario(@PathVariable String scenarioId) {
        return ApiResponse.ok(scenarioService.getScenario(scenarioId));
    }

    @PatchMapping("/{scenarioId}")
    public ApiResponse<ObjectNode> patchScenario(@PathVariable String scenarioId, @RequestBody Map<String, Object> payload) {
        return ApiResponse.ok(scenarioService.updateScenario(scenarioId, payload), "Scenario updated");
    }

    @PostMapping("/{scenarioId}/run")
    public ApiResponse<ObjectNode> runScenario(@PathVariable String scenarioId) {
        return ApiResponse.ok(scenarioService.runScenario(scenarioId), "Scenario run completed");
    }

    @GetMapping("/{scenarioId}/results")
    public ApiResponse<ObjectNode> getScenarioResults(
            @PathVariable String scenarioId,
            @RequestParam(defaultValue = "true") boolean latest
    ) {
        return ApiResponse.ok(scenarioService.getResults(scenarioId, latest));
    }

    @PostMapping("/{scenarioId}/clone")
    public ApiResponse<ObjectNode> cloneScenario(@PathVariable String scenarioId) {
        return ApiResponse.ok(scenarioService.cloneScenario(scenarioId), "Scenario cloned");
    }
}
