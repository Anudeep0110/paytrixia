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
public class ExportService {
    private final InMemoryStore store;
    private final ObjectMapper mapper;

    public ExportService(InMemoryStore store, ObjectMapper mapper) {
        this.store = store;
        this.mapper = mapper;
    }

    public ObjectNode createExport(Map<String, Object> payload) {
        require(payload, "type");
        require(payload, "format");
        String id = store.nextId();
        ObjectNode export = mapper.convertValue(payload, ObjectNode.class);
        export.put("_id", id);
        export.put("companyId", store.defaultCompanyId());
        export.put("createdBy", store.defaultUserId());
        if (!export.hasNonNull("status")) {
            export.put("status", "completed");
        }
        export.put("fileUrl", "https://storage.example.com/exports/" + id + "." + export.path("format").asText("pdf"));
        export.put("createdAt", Instant.now().toString());
        export.put("expiresAt", Instant.now().plusSeconds(86400).toString());
        store.exports().put(id, export);
        return export.deepCopy();
    }

    public ObjectNode listExports(String status, int page, int limit) {
        List<ObjectNode> filtered = store.exports().values().stream()
                .filter(e -> status == null || status.isBlank() || status.equalsIgnoreCase(e.path("status").asText()))
                .sorted(Comparator.comparing((ObjectNode e) -> e.path("createdAt").asText()).reversed())
                .toList();
        return page(filtered, page, limit);
    }

    public ObjectNode getExport(String exportId) {
        ObjectNode export = store.exports().get(exportId);
        if (export == null) {
            throw new ApiException("Export not found", "NOT_FOUND", HttpStatus.NOT_FOUND.value());
        }
        return export.deepCopy();
    }

    public ObjectNode downloadExport(String exportId) {
        ObjectNode export = getExport(exportId);
        ObjectNode result = mapper.createObjectNode();
        result.put("downloadUrl", export.path("fileUrl").asText());
        result.put("expiresAt", export.path("expiresAt").asText());
        return result;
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
}
