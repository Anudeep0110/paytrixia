package com.paytrixia.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.paytrixia.backend.store.InMemoryStore;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

@Service
public class SettingsService {
    private final InMemoryStore store;
    private final ObjectMapper mapper;

    public SettingsService(InMemoryStore store, ObjectMapper mapper) {
        this.store = store;
        this.mapper = mapper;
    }

    public ObjectNode getCompany() {
        return store.companySettings().deepCopy();
    }

    public ObjectNode patchCompany(ObjectNode payload) {
        payload.fields().forEachRemaining(e -> store.companySettings().set(e.getKey(), e.getValue()));
        store.companySettings().put("updatedAt", Instant.now().toString());
        return store.companySettings().deepCopy();
    }

    public ObjectNode getPayrollDefaults() {
        return store.payrollDefaults().deepCopy();
    }

    public ObjectNode patchPayrollDefaults(ObjectNode payload) {
        payload.fields().forEachRemaining(e -> store.payrollDefaults().set(e.getKey(), e.getValue()));
        store.payrollDefaults().put("updatedAt", Instant.now().toString());
        return store.payrollDefaults().deepCopy();
    }

    public ObjectNode auditLogs(int page, int limit, String entityType) {
        List<ObjectNode> filtered = store.auditLogs().values().stream()
                .filter(a -> entityType == null || entityType.isBlank() || entityType.equalsIgnoreCase(a.path("entityType").asText()))
                .sorted(Comparator.comparing((ObjectNode a) -> a.path("createdAt").asText()).reversed())
                .toList();
        int safePage = Math.max(page, 1);
        int safeLimit = Math.max(limit, 1);
        int from = Math.min((safePage - 1) * safeLimit, filtered.size());
        int to = Math.min(from + safeLimit, filtered.size());
        ArrayNode rows = mapper.createArrayNode();
        filtered.subList(from, to).forEach(a -> rows.add(a.deepCopy()));
        ObjectNode result = mapper.createObjectNode();
        result.set("items", rows);
        result.put("page", safePage);
        result.put("limit", safeLimit);
        result.put("total", filtered.size());
        return result;
    }
}
