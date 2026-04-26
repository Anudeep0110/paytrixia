package com.paytrixia.backend.exception;

import com.paytrixia.backend.api.ApiError;
import com.paytrixia.backend.api.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiResponse<Void>> handleApiException(ApiException ex) {
        ApiError error = new ApiError(ex.getCode(), ex.getDetails(), referenceId());
        return ResponseEntity.status(ex.getStatus()).body(ApiResponse.fail(ex.getMessage(), error));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException ex) {
        List<Map<String, String>> details = ex.getBindingResult().getAllErrors().stream()
                .map(error -> {
                    String field = error instanceof FieldError f ? f.getField() : error.getObjectName();
                    return Map.of("field", field, "reason", error.getDefaultMessage() == null ? "invalid" : error.getDefaultMessage());
                })
                .toList();
        ApiError apiError = new ApiError("VALIDATION_ERROR", details, referenceId());
        return ResponseEntity.badRequest().body(ApiResponse.fail("Validation failed", apiError));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnhandled(Exception ex) {
        ApiError error = new ApiError("INTERNAL_SERVER_ERROR", List.of(), referenceId());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.fail(ex.getMessage(), error));
    }

    private String referenceId() {
        return "ERR-" + LocalDate.now() + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
