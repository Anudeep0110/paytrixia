package com.paytrixia.backend.store;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryStore {
    private static final String DEFAULT_COMPANY_ID = "company-1";
    private static final String DEFAULT_USER_ID = "user-1";

    private final Map<String, ObjectNode> sessions = new ConcurrentHashMap<>();
    private final Map<String, ObjectNode> employees = new ConcurrentHashMap<>();
    private final Map<String, ObjectNode> salaryStructures = new ConcurrentHashMap<>();
    private final Map<String, ObjectNode> rules = new ConcurrentHashMap<>();
    private final Map<String, ObjectNode> scenarios = new ConcurrentHashMap<>();
    private final Map<String, ObjectNode> scenarioResults = new ConcurrentHashMap<>();
    private final Map<String, ObjectNode> comparisons = new ConcurrentHashMap<>();
    private final Map<String, ObjectNode> exports = new ConcurrentHashMap<>();
    private final Map<String, ObjectNode> auditLogs = new ConcurrentHashMap<>();

    private final ObjectNode companySettings;
    private final ObjectNode payrollDefaults;

    public InMemoryStore(ObjectMapper mapper) {
        this.companySettings = mapper.createObjectNode();
        companySettings.put("_id", DEFAULT_COMPANY_ID);
        companySettings.put("name", "Paytrixia Technologies Private Limited");
        companySettings.put("code", "paytrixia-india");
        companySettings.put("headquarterState", "Karnataka");
        companySettings.put("defaultTaxRegime", "new");
        companySettings.put("approvalWorkflowEnabled", true);
        companySettings.put("currency", "INR");
        companySettings.put("timezone", "Asia/Kolkata");
        companySettings.put("createdAt", Instant.now().toString());
        companySettings.put("updatedAt", Instant.now().toString());

        this.payrollDefaults = mapper.createObjectNode();
        payrollDefaults.put("defaultTaxRegime", "new");
        payrollDefaults.put("defaultPtState", "Karnataka");
        payrollDefaults.put("defaultMetroCity", true);
        payrollDefaults.put("updatedAt", Instant.now().toString());
    }

    public String nextId() {
        return UUID.randomUUID().toString();
    }

    public String defaultCompanyId() {
        return DEFAULT_COMPANY_ID;
    }

    public String defaultUserId() {
        return DEFAULT_USER_ID;
    }

    public Map<String, ObjectNode> sessions() {
        return sessions;
    }

    public Map<String, ObjectNode> employees() {
        return employees;
    }

    public Map<String, ObjectNode> salaryStructures() {
        return salaryStructures;
    }

    public Map<String, ObjectNode> rules() {
        return rules;
    }

    public Map<String, ObjectNode> scenarios() {
        return scenarios;
    }

    public Map<String, ObjectNode> scenarioResults() {
        return scenarioResults;
    }

    public Map<String, ObjectNode> comparisons() {
        return comparisons;
    }

    public Map<String, ObjectNode> exports() {
        return exports;
    }

    public Map<String, ObjectNode> auditLogs() {
        return auditLogs;
    }

    public ObjectNode companySettings() {
        return companySettings;
    }

    public ObjectNode payrollDefaults() {
        return payrollDefaults;
    }
}
