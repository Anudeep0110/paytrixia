package com.paytrixia.backend.controller;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.paytrixia.backend.api.ApiResponse;
import com.paytrixia.backend.service.AuthService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResponse<ObjectNode> login(@RequestBody Map<String, Object> payload) {
        return ApiResponse.ok(authService.login(payload), "Login successful");
    }

    @PostMapping("/signup")
    public ApiResponse<ObjectNode> signup(@RequestBody Map<String, Object> payload) {
        return ApiResponse.ok(authService.signup(payload), "Signup successful");
    }

    @PostMapping("/bootstrap-admin")
    public ApiResponse<ObjectNode> bootstrapAdmin(@RequestBody Map<String, Object> payload) {
        return ApiResponse.ok(authService.bootstrapAdmin(payload), "Admin credentials initialized");
    }

    @PostMapping("/logout")
    public ApiResponse<ObjectNode> logout() {
        return ApiResponse.ok(authService.logout(), "Logout successful");
    }

    @GetMapping("/me")
    public ApiResponse<ObjectNode> me(@AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.ok(authService.me(jwt));
    }
}
