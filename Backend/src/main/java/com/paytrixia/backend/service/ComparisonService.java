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
public class ComparisonService {
    private final InMemoryStore store;
    private final ObjectMapper mapper;

    public ComparisonService(InMemoryStore store, ObjectMapper mapper) {
        this.store = store;
        this.mapper = mapper;
    }

    public ObjectNode createComparison(Map<String, Object> payload) {
        Object scenarioResultIds = payload.get("scenarioResultIds");
        if (!(scenarioResultIds instanceof List<?> list) || list.size() < 2) {
            throw new ApiException(
                    "Validation failed",
                    "VALIDATION_ERROR",
                    HttpStatus.BAD_REQUEST.value(),
                    List.of(Map.of("field", "scenarioResultIds", "reason", "minimum_two_required"))
            );
        }
        ObjectNode node = mapper.convertValue(payload, ObjectNode.class);
        String id = store.nextId();
        node.put("_id", id);
        node.put("companyId", store.defaultCompanyId());
        node.put("createdBy", store.defaultUserId());
        node.put("createdAt", Instant.now().toString());
        node.set("summaryDelta", computeDelta(node.withArray("scenarioResultIds")));
        store.comparisons().put(id, node);
        return node.deepCopy();
    }

    public ObjectNode listComparisons(String search, int page, int limit) {
        List<ObjectNode> filtered = store.comparisons().values().stream()
                .filter(c -> search == null || search.isBlank() || c.path("name").asText("").toLowerCase().contains(search.toLowerCase()))
                .sorted(Comparator.comparing((ObjectNode c) -> c.path("createdAt").asText()).reversed())
                .toList();
        return page(filtered, page, limit);
    }

    public ObjectNode getComparison(String comparisonId) {
        return findComparison(comparisonId).deepCopy();
    }

    public ObjectNode comparisonTable(String comparisonId) {
        ObjectNode comparison = findComparison(comparisonId);
        ArrayNode ids = comparison.withArray("scenarioResultIds");
        if (ids.size() < 2) {
            throw new ApiException("Comparison requires at least two result ids", "INVALID_STATE", HttpStatus.BAD_REQUEST.value());
        }
        ObjectNode first = findScenarioResult(ids.get(0).asText());
        ObjectNode second = findScenarioResult(ids.get(1).asText());
        double firstNet = first.path("result").path("netMonthly").asDouble();
        double secondNet = second.path("result").path("netMonthly").asDouble();
        double firstAnnual = first.path("result").path("annualCostToCompany").asDouble();
        double secondAnnual = second.path("result").path("annualCostToCompany").asDouble();

        ArrayNode rows = mapper.createArrayNode();
        rows.add(row("netMonthly", firstNet, secondNet));
        rows.add(row("annualCostToCompany", firstAnnual, secondAnnual));
        ObjectNode table = mapper.createObjectNode();
        table.put("comparisonId", comparisonId);
        table.set("rows", rows);
        return table;
    }

    private ObjectNode computeDelta(ArrayNode ids) {
        ObjectNode summary = mapper.createObjectNode();
        if (ids.size() < 2) {
            summary.put("monthlyDelta", 0);
            summary.put("annualDelta", 0);
            return summary;
        }
        ObjectNode base = findScenarioResult(ids.get(0).asText());
        ObjectNode target = findScenarioResult(ids.get(1).asText());
        summary.put("monthlyDelta", target.path("result").path("netMonthly").asDouble() - base.path("result").path("netMonthly").asDouble());
        summary.put("annualDelta", target.path("result").path("annualCostToCompany").asDouble() - base.path("result").path("annualCostToCompany").asDouble());
        return summary;
    }

    private ObjectNode row(String item, double first, double second) {
        ObjectNode row = mapper.createObjectNode();
        row.put("item", item);
        ArrayNode values = mapper.createArrayNode();
        values.add(first);
        values.add(second);
        row.set("scenarioValues", values);
        row.put("delta", second - first);
        return row;
    }

    private ObjectNode findComparison(String comparisonId) {
        ObjectNode node = store.comparisons().get(comparisonId);
        if (node == null) {
            throw new ApiException("Comparison not found", "NOT_FOUND", HttpStatus.NOT_FOUND.value());
        }
        return node;
    }

    private ObjectNode findScenarioResult(String resultId) {
        ObjectNode node = store.scenarioResults().get(resultId);
        if (node == null) {
            throw new ApiException("Scenario result not found: " + resultId, "NOT_FOUND", HttpStatus.NOT_FOUND.value());
        }
        return node;
    }

    private ObjectNode page(List<ObjectNode> list, int page, int limit) {
        int safePage = Math.max(page, 1);
        int safeLimit = Math.max(limit, 1);
        int from = Math.min((safePage - 1) * safeLimit, list.size());
        int to = Math.min(from + safeLimit, list.size());
        ArrayNode rows = mapper.createArrayNode();
        list.subList(from, to).forEach(r -> rows.add(r.deepCopy()));
        ObjectNode result = mapper.createObjectNode();
        result.set("items", rows);
        result.put("page", safePage);
        result.put("limit", safeLimit);
        result.put("total", list.size());
        return result;
    }
}
