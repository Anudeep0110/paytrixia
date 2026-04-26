package com.paytrixia.backend.api;

public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        PaginationMeta meta,
        ApiError error
) {
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, null, data, null, null);
    }

    public static <T> ApiResponse<T> ok(T data, String message) {
        return new ApiResponse<>(true, message, data, null, null);
    }

    public static <T> ApiResponse<T> ok(T data, PaginationMeta meta) {
        return new ApiResponse<>(true, null, data, meta, null);
    }

    public static <T> ApiResponse<T> fail(String message, ApiError error) {
        return new ApiResponse<>(false, message, null, null, error);
    }
}
