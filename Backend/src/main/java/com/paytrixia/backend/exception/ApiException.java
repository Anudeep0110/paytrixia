package com.paytrixia.backend.exception;

import java.util.List;
import java.util.Map;

public class ApiException extends RuntimeException {
    private final String code;
    private final int status;
    private final List<Map<String, String>> details;

    public ApiException(String message, String code, int status) {
        this(message, code, status, List.of());
    }

    public ApiException(String message, String code, int status, List<Map<String, String>> details) {
        super(message);
        this.code = code;
        this.status = status;
        this.details = details;
    }

    public String getCode() {
        return code;
    }

    public int getStatus() {
        return status;
    }

    public List<Map<String, String>> getDetails() {
        return details;
    }
}
