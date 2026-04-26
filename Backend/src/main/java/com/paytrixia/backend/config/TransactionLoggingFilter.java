package com.paytrixia.backend.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.UUID;

@Component
public class TransactionLoggingFilter extends OncePerRequestFilter {
    private static final Logger transactionLogger = LoggerFactory.getLogger("TRANSACTION_LOGGER");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        long start = System.currentTimeMillis();
        String transactionId = UUID.randomUUID().toString();
        String path = request.getRequestURI();
        String query = request.getQueryString();
        String fullPath = query == null || query.isBlank() ? path : path + "?" + query;

        MDC.put("transactionId", transactionId);
        response.setHeader("X-Transaction-Id", transactionId);
        try {
            filterChain.doFilter(request, response);
        } finally {
            long durationMs = System.currentTimeMillis() - start;
            transactionLogger.info(
                    "transactionId={} timestamp={} method={} path=\"{}\" status={} durationMs={} clientIp={} userAgent=\"{}\"",
                    transactionId,
                    Instant.now(),
                    request.getMethod(),
                    fullPath,
                    response.getStatus(),
                    durationMs,
                    extractClientIp(request),
                    request.getHeader("User-Agent")
            );
            MDC.remove("transactionId");
        }
    }

    private String extractClientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
