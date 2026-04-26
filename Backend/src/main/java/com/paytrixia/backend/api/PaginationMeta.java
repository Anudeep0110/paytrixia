package com.paytrixia.backend.api;

public record PaginationMeta(
        int page,
        int limit,
        long total
) {
}
