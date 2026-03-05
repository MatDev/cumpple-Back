package com.cumpple.auth.controller;

import com.cumpple.auth.dto.LoginRequest;
import com.cumpple.auth.dto.RegisterRequest;
import com.cumpple.auth.dto.TokenResponse;
import com.cumpple.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<TokenResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@RequestBody Map<String, String> body) {
        String refreshToken = body.get("refreshToken");
        return ResponseEntity.ok(authService.refreshToken(refreshToken));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader("X-User-Id") String userId) {
        authService.logout(UUID.fromString(userId));
        return ResponseEntity.noContent().build();
    }

    /**
     * Endpoint interno: emite un nuevo access token con coupleId embebido.
     * Llamado por user-service tras vincular una pareja.
     */
    @PostMapping("/internal/token-with-couple")
    public ResponseEntity<Map<String, String>> tokenWithCouple(
            @RequestBody Map<String, String> body) {
        UUID userId = UUID.fromString(body.get("userId"));
        UUID coupleId = UUID.fromString(body.get("coupleId"));
        String token = authService.refreshTokenWithCouple(userId, coupleId);
        return ResponseEntity.ok(Map.of("accessToken", token));
    }
}
