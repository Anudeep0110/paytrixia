package com.paytrixia.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.paytrixia.backend.store.InMemoryStore;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;

@Service
public class DashboardService {
    private final InMemoryStore store;
    private final ObjectMapper mapper;

    public DashboardService(InMemoryStore store, ObjectMapper mapper) {
        this.store = store;
        this.mapper = mapper;
    }

    public ObjectNode summary() {
        double totalPayroll = store.scenarioResults().values().stream()
                .mapToDouble(r -> r.path("result").path("netMonthly").asDouble())
                .sum();
        double grossCost = store.scenarioResults().values().stream()
                .mapToDouble(r -> r.path("result").path("grossMonthly").asDouble())
                .sum();
        double totalDeductions = store.scenarioResults().values().stream()
                .mapToDouble(r -> {
                    JsonNode deductions = r.path("result").path("deductions");
                    return deductions.path("pfEmployee").asDouble() + deductions.path("pt").asDouble() + deductions.path("tds").asDouble();
                })
                .sum();

        ObjectNode summary = mapper.createObjectNode();
        summary.put("totalPayroll", totalPayroll);
        summary.put("grossCost", grossCost);
        summary.put("deductions", totalDeductions);
        summary.put("activeEmployees", store.employees().size());
        return summary;
    }

    public ArrayNode trend(String from, String to) {
        YearMonth fromMonth = from == null || from.isBlank() ? YearMonth.now().minusMonths(5) : YearMonth.parse(from);
        YearMonth toMonth = to == null || to.isBlank() ? YearMonth.now() : YearMonth.parse(to);
        Map<YearMonth, Double> trendMap = new TreeMap<>();
        YearMonth cursor = fromMonth;
        while (!cursor.isAfter(toMonth)) {
            trendMap.put(cursor, 0d);
            cursor = cursor.plusMonths(1);
        }
        store.scenarioResults().values().stream()
                .sorted(Comparator.comparing((ObjectNode r) -> r.path("createdAt").asText()))
                .forEach(result -> {
                    YearMonth ym = YearMonth.parse(result.path("createdAt").asText().substring(0, 7));
                    if (trendMap.containsKey(ym)) {
                        trendMap.put(ym, trendMap.get(ym) + result.path("result").path("netMonthly").asDouble());
                    }
                });
        ArrayNode points = mapper.createArrayNode();
        trendMap.forEach((month, value) -> {
            ObjectNode p = mapper.createObjectNode();
            p.put("month", month.toString());
            p.put("payroll", value);
            points.add(p);
        });
        return points;
    }

    public ArrayNode alerts() {
        ArrayNode alerts = mapper.createArrayNode();
        if (store.rules().values().stream().noneMatch(r -> "active".equalsIgnoreCase(r.path("status").asText()))) {
            alerts.add(alert("warning", "No active payroll rules configured"));
        }
        if (store.employees().isEmpty()) {
            alerts.add(alert("info", "No employees found. Add employees to start simulations"));
        }
        if (alerts.isEmpty()) {
            alerts.add(alert("success", "All checks passed"));
        }
        return alerts;
    }

    public ArrayNode recentActivities() {
        ArrayNode rows = mapper.createArrayNode();
        store.auditLogs().values().stream()
                .sorted(Comparator.comparing((ObjectNode a) -> a.path("createdAt").asText()).reversed())
                .limit(10)
                .forEach(a -> rows.add(a.deepCopy()));
        return rows;
    }

    private ObjectNode alert(String type, String message) {
        ObjectNode node = mapper.createObjectNode();
        node.put("type", type);
        node.put("message", message);
        return node;
    }
}
