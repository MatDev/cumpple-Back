package com.cumpple.auth.service;

import com.cumpple.auth.dto.LoginRequest;
import com.cumpple.auth.dto.RegisterRequest;
import com.cumpple.auth.dto.TokenResponse;
import com.cumpple.auth.entity.RefreshToken;
import com.cumpple.auth.entity.UserCredential;
import com.cumpple.auth.exception.AuthException;
import com.cumpple.auth.repository.RefreshTokenRepository;
import com.cumpple.auth.repository.UserCredentialRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserCredentialRepository userCredentialRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Value("${jwt.refresh-expiration-ms}")
    private long refreshExpirationMs;

    @Transactional
    public TokenResponse register(RegisterRequest request) {
        if (userCredentialRepository.existsByEmail(request.getEmail())) {
            throw new AuthException("El email ya está registrado");
        }

        UserCredential credential = UserCredential.builder()
                .id(UUID.randomUUID())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .displayName(request.getDisplayName())
                .enabled(true)
                .build();

        userCredentialRepository.save(credential);
        log.info("Usuario registrado: {}", credential.getEmail());

        return buildTokenResponse(credential, null);
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {
        UserCredential credential = userCredentialRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AuthException("Credenciales inválidas"));

        if (!credential.isEnabled()) {
            throw new AuthException("Cuenta deshabilitada");
        }

        if (!passwordEncoder.matches(request.getPassword(), credential.getPasswordHash())) {
            throw new AuthException("Credenciales inválidas");
        }

        return buildTokenResponse(credential, null);
    }

    @Transactional
    public TokenResponse refreshToken(String refreshTokenValue) {
        RefreshToken refreshToken = refreshTokenRepository.findByTokenAndRevokedFalse(refreshTokenValue)
                .orElseThrow(() -> new AuthException("Refresh token inválido o expirado"));

        if (refreshToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            refreshToken.setRevoked(true);
            refreshTokenRepository.save(refreshToken);
            throw new AuthException("Refresh token expirado");
        }

        UserCredential credential = userCredentialRepository.findById(refreshToken.getUserId())
                .orElseThrow(() -> new AuthException("Usuario no encontrado"));

        // Revocar el token anterior y emitir uno nuevo
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);

        return buildTokenResponse(credential, null);
    }

    @Transactional
    public void logout(UUID userId) {
        refreshTokenRepository.revokeAllByUserId(userId);
        log.info("Logout: todos los refresh tokens revocados para usuario {}", userId);
    }

    /**
     * Actualiza el coupleId en el token cuando el usuario se une a una pareja.
     * El front debe re-autenticarse o llamar a este endpoint para obtener un nuevo token.
     */
    public String refreshTokenWithCouple(UUID userId, UUID coupleId) {
        UserCredential credential = userCredentialRepository.findById(userId)
                .orElseThrow(() -> new AuthException("Usuario no encontrado"));
        return jwtService.generateAccessToken(userId, credential.getEmail(), credential.getDisplayName(), coupleId);
    }

    private TokenResponse buildTokenResponse(UserCredential credential, UUID coupleId) {
        String accessToken = jwtService.generateAccessToken(
                credential.getId(), credential.getEmail(), credential.getDisplayName(), coupleId
        );
        String refreshTokenValue = UUID.randomUUID().toString();

        RefreshToken refreshToken = RefreshToken.builder()
                .userId(credential.getId())
                .token(refreshTokenValue)
                .expiresAt(LocalDateTime.now().plusSeconds(refreshExpirationMs / 1000))
                .revoked(false)
                .build();
        refreshTokenRepository.save(refreshToken);

        return TokenResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshTokenValue)
                .tokenType("Bearer")
                .expiresIn(refreshExpirationMs / 1000)
                .userId(credential.getId().toString())
                .email(credential.getEmail())
                .displayName(credential.getDisplayName())
                .build();
    }
}
