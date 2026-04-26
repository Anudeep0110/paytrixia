package com.paytrixia.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.paytrixia.backend.exception.ApiException;
import com.paytrixia.backend.store.InMemoryStore;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
public class RuleService {
    private final InMemoryStore store;
    private final ObjectMapper mapper;

    public RuleService(InMemoryStore store, ObjectMapper mapper) {
        this.store = store;
        this.mapper = mapper;
    }

    public ArrayNode listRules(String ruleType, String status) {
        ArrayNode result = mapper.createArrayNode();
        store.rules().values().stream()
                .filter(rule -> ruleType == null || ruleType.isBlank() || ruleType.equalsIgnoreCase(rule.path("ruleType").asText()))
                .filter(rule -> status == null || status.isBlank() || status.equalsIgnoreCase(rule.path("status").asText()))
                .sorted(Comparator.comparing((ObjectNode r) -> r.path("updatedAt").asText()).reversed())
                .forEach(rule -> result.add(rule.deepCopy()));
        return result;
    }

    public ObjectNode createRule(Map<String, Object> payload) {
        require(payload, "ruleType");
        require(payload, "name");
        ObjectNode node = mapper.convertValue(payload, ObjectNode.class);
        String id = store.nextId();
        int nextVersion = store.rules().values().stream()
                .filter(r -> node.path("ruleType").asText().equalsIgnoreCase(r.path("ruleType").asText()))
                .mapToInt(r -> r.path("version").asInt())
                .max()
                .orElse(0) + 1;
        node.put("_id", id);
        node.put("companyId", store.defaultCompanyId());
        node.put("version", nextVersion);
        if (!node.hasNonNull("status")) {
            node.put("status", "draft");
        }
        node.put("createdBy", store.defaultUserId());
        stampCreate(node);
        store.rules().put(id, node);
        return node.deepCopy();
    }

    public ObjectNode getRule(String ruleId) {
        return findRule(ruleId).deepCopy();
    }

    public ObjectNode updateRule(String ruleId, Map<String, Object> payload) {
        ObjectNode node = findRule(ruleId);
        payload.forEach((k, v) -> node.set(k, mapper.valueToTree(v)));
        stampUpdate(node);
        return node.deepCopy();
    }

    public ObjectNode activateRule(String ruleId) {
        ObjectNode node = findRule(ruleId);
        String ruleType = node.path("ruleType").asText();
        store.rules().values().stream()
                .filter(r -> ruleType.equalsIgnoreCase(r.path("ruleType").asText()))
                .forEach(r -> {
                    r.put("status", "inactive");
                    stampUpdate(r);
                });
        node.put("status", "active");
        stampUpdate(node);
        return node.deepCopy();
    }

    public ObjectNode activeSnapshot() {
        ObjectNode snapshot = mapper.createObjectNode();
        store.rules().values().stream()
                .filter(r -> "active".equalsIgnoreCase(r.path("status").asText()))
                .forEach(r -> snapshot.put(r.path("ruleType").asText(), r.path("version").asInt()));
        snapshot.put("generatedAt", Instant.now().toString());
        return snapshot;
    }

    private ObjectNode findRule(String ruleId) {
        ObjectNode node = store.rules().get(ruleId);
        if (node == null) {
            throw new ApiException("Rule not found", "NOT_FOUND", HttpStatus.NOT_FOUND.value());
        }
        return node;
    }

    private void require(Map<String, Object> payload, String field) {
        Object value = payload.get(field);
        if (value == null || value.toString().isBlank()) {
            throw new ApiException(
                    "Validation failed",
                    "VALIDATION_ERROR",
                    HttpStatus.BAD_REQUEST.value(),
                    List.of(Map.of("field", field, "reason", "required"))
            );
        }
    }

    private void stampCreate(ObjectNode node) {
        String now = Instant.now().toString();
        node.put("createdAt", now);
        node.put("updatedAt", now);
    }

    private void stampUpdate(ObjectNode node) {
        node.put("updatedAt", Instant.now().toString());
    }
}
