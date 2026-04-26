package com.paytrixia.backend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.paytrixia.backend.api.ApiResponse;
import com.paytrixia.backend.api.ApiResponseFactory;
import com.paytrixia.backend.service.EmployeeService;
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
@RequestMapping("/api/v1/employees")
public class EmployeeController {
    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public ApiResponse<JsonNode> listEmployees(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit
    ) {
        return ApiResponseFactory.paged(employeeService.listEmployees(search, page, limit));
    }

    @PostMapping
    public ApiResponse<ObjectNode> createEmployee(@RequestBody Map<String, Object> payload) {
        return ApiResponse.ok(employeeService.createEmployee(payload), "Employee created");
    }

    @GetMapping("/{employeeId}")
    public ApiResponse<ObjectNode> getEmployee(@PathVariable String employeeId) {
        return ApiResponse.ok(employeeService.getEmployee(employeeId));
    }

    @PatchMapping("/{employeeId}")
    public ApiResponse<ObjectNode> updateEmployee(@PathVariable String employeeId, @RequestBody Map<String, Object> payload) {
        return ApiResponse.ok(employeeService.updateEmployee(employeeId, payload), "Employee updated");
    }

    @GetMapping("/{employeeId}/salary-structures")
    public ApiResponse<ArrayNode> listSalaryStructures(@PathVariable String employeeId) {
        return ApiResponse.ok(employeeService.getSalaryStructures(employeeId));
    }

    @PostMapping("/{employeeId}/salary-structures")
    public ApiResponse<ObjectNode> createSalaryStructure(@PathVariable String employeeId, @RequestBody Map<String, Object> payload) {
        return ApiResponse.ok(employeeService.createSalaryStructure(employeeId, payload), "Salary structure created");
    }
}
