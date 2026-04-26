package com.paytrixia.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.paytrixia.backend.exception.ApiException;
import com.paytrixia.backend.model.AdminCredential;
import com.paytrixia.backend.repository.AdminCredentialRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Service
public class AuthService {
    private final ObjectMapper mapper;
    private final AdminCredentialRepository adminCredentialRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    public AuthService(
            ObjectMapper mapper,
            AdminCredentialRepository adminCredentialRepository,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder
    ) {
        this.mapper = mapper;
        this.adminCredentialRepository = adminCredentialRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
    }

    public ObjectNode login(Map<String, Object> payload) {
        String email = stringValue(payload, "email");
        String password = stringValue(payload, "password");
        if (email == null || email.isBlank()) {
            throw validation("email", "required");
        }
        if (password == null || password.isBlank()) {
            throw validation("password", "required");
        }

        AdminCredential admin = adminCredentialRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> unauthorized());
        if (!"active".equalsIgnoreCase(admin.getStatus())) {
            throw unauthorized();
        }
        if (!passwordEncoder.matches(password, admin.getPasswordHash())) {
            throw unauthorized();
        }

        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(3600);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("paytrixia-backend")
                .issuedAt(now)
                .expiresAt(expiresAt)
                .subject(admin.getEmail())
                .claim("scope", "ADMIN")
                .claim("role", admin.getRole())
                .claim("name", admin.getName())
                .claim("adminId", admin.getId())
                .build();

        String accessToken = jwtEncoder.encode(
                JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)
        ).getTokenValue();
        admin.setLastLoginAt(now);
        admin.setUpdatedAt(now);
        adminCredentialRepository.save(admin);

        ObjectNode response = mapper.createObjectNode();
        response.put("accessToken", accessToken);
        response.put("tokenType", "Bearer");
        response.put("expiresIn", 3600);
        ObjectNode user = mapper.createObjectNode();
        user.put("adminId", admin.getId());
        user.put("email", admin.getEmail());
        user.put("name", admin.getName());
        user.put("role", admin.getRole());
        response.set("user", user);
        return response;
    }

    public ObjectNode signup(Map<String, Object> payload) {
        String email = stringValue(payload, "email");
        String password = stringValue(payload, "password");
        String name = stringValue(payload, "name");
        if (email == null || email.isBlank()) {
            throw validation("email", "required");
        }
        if (password == null || password.isBlank()) {
            throw validation("password", "required");
        }
        if (name == null || name.isBlank()) {
            throw validation("name", "required");
        }

        String normalizedEmail = email.toLowerCase();
        if (adminCredentialRepository.findByEmailIgnoreCase(normalizedEmail).isPresent()) {
            throw new ApiException(
                    "Validation failed",
                    "VALIDATION_ERROR",
                    HttpStatus.BAD_REQUEST.value(),
                    java.util.List.of(Map.of("field", "email", "reason", "duplicate"))
            );
        }

        Instant now = Instant.now();
        AdminCredential admin = new AdminCredential();
        admin.setEmail(normalizedEmail);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setName(name);
        admin.setRole("admin");
        admin.setStatus("active");
        admin.setCreatedAt(now);
        admin.setUpdatedAt(now);
        adminCredentialRepository.save(admin);

        ObjectNode response = mapper.createObjectNode();
        response.put("adminId", admin.getId());
        response.put("email", admin.getEmail());
        response.put("name", admin.getName());
        response.put("role", admin.getRole());
        response.put("status", admin.getStatus());
        return response;
    }

    public ObjectNode bootstrapAdmin(Map<String, Object> payload) {
        if (adminCredentialRepository.count() > 0) {
            throw new ApiException("Admin credentials already initialized", "CONFLICT", HttpStatus.CONFLICT.value());
        }
        String email = stringValue(payload, "email");
        String password = stringValue(payload, "password");
        String name = stringValue(payload, "name");
        if (email == null || email.isBlank()) {
            throw validation("email", "required");
        }
        if (password == null || password.isBlank()) {
            throw validation("password", "required");
        }
        if (name == null || name.isBlank()) {
            throw validation("name", "required");
        }

        AdminCredential admin = new AdminCredential();
        Instant now = Instant.now();
        admin.setEmail(email.toLowerCase());
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setName(name);
        admin.setRole("admin");
        admin.setStatus("active");
        admin.setCreatedAt(now);
        admin.setUpdatedAt(now);
        adminCredentialRepository.save(admin);

        ObjectNode result = mapper.createObjectNode();
        result.put("adminId", admin.getId());
        result.put("email", admin.getEmail());
        result.put("name", admin.getName());
        result.put("role", admin.getRole());
        result.put("status", admin.getStatus());
        return result;
    }

    public ObjectNode logout() {
        ObjectNode result = mapper.createObjectNode();
        result.put("loggedOut", true);
        return result;
    }

    public ObjectNode me(Jwt jwt) {
        ObjectNode node = mapper.createObjectNode();
        node.put("adminId", claimAsString(jwt, "adminId"));
        node.put("email", jwt.getSubject());
        node.put("name", claimAsString(jwt, "name"));
        node.put("role", claimAsString(jwt, "role"));
        node.put("scope", claimAsString(jwt, "scope"));
        return node;
    }

    private String stringValue(Map<String, Object> payload, String key) {
        Object value = payload.get(key);
        return value == null ? null : value.toString();
    }

    private ApiException validation(String field, String reason) {
        return new ApiException(
                "Validation failed",
                "VALIDATION_ERROR",
                HttpStatus.BAD_REQUEST.value(),
                java.util.List.of(Map.of("field", field, "reason", reason))
        );
    }

    private ApiException unauthorized() {
        return new ApiException("Unauthorized", "UNAUTHORIZED", HttpStatus.UNAUTHORIZED.value());
    }

    private String claimAsString(Jwt jwt, String claim) {
        Object value = jwt.getClaims().get(claim);
        return value == null ? null : value.toString();
    }
}
