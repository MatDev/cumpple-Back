package com.cumpple.auth.controller;

import com.cumpple.auth.dto.OAuthProviderRequest;
import com.cumpple.auth.dto.OAuthProviderResponse;
import com.cumpple.auth.service.OAuthProviderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Permite configurar los proveedores OAuth vía API.
 * En producción proteger estos endpoints con un rol ADMIN.
 */
@RestController
@RequestMapping("/api/auth/oauth/providers")
@RequiredArgsConstructor
public class OAuthProviderController {

    private final OAuthProviderService oAuthProviderService;

    @GetMapping
    public ResponseEntity<List<OAuthProviderResponse>> listAll() {
        return ResponseEntity.ok(oAuthProviderService.listAllProviders());
    }

    @GetMapping("/enabled")
    public ResponseEntity<List<OAuthProviderResponse>> listEnabled() {
        return ResponseEntity.ok(oAuthProviderService.listEnabledProviders());
    }

    @PutMapping("/{providerName}")
    public ResponseEntity<OAuthProviderResponse> upsert(
            @PathVariable String providerName,
            @RequestBody OAuthProviderRequest request) {
        return ResponseEntity.ok(oAuthProviderService.upsertProvider(providerName, request));
    }
}
