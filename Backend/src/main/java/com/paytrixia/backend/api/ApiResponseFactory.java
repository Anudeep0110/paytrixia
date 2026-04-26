package com.paytrixia.backend.api;

import com.fasterxml.jackson.databind.JsonNode;

public final class ApiResponseFactory {
    private ApiResponseFactory() {
    }

    public static ApiResponse<JsonNode> paged(JsonNode pageResult) {
        PaginationMeta meta = new PaginationMeta(
                pageResult.path("page").asInt(1),
                pageResult.path("limit").asInt(20),
                pageResult.path("total").asLong(0)
        );
        return ApiResponse.ok(pageResult.path("items"), meta);
    }
}
