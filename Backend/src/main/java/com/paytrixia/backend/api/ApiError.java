package com.paytrixia.backend.api;

import java.util.List;
import java.util.Map;

public record ApiError(
        String code,
        List<Map<String, String>> details,
        String referenceId
) {
}
