package com.cumpple.auth.service;

import com.cumpple.auth.dto.OAuthProviderRequest;
import com.cumpple.auth.dto.OAuthProviderResponse;
import com.cumpple.auth.entity.OAuthProvider;
import com.cumpple.auth.exception.AuthException;
import com.cumpple.auth.repository.OAuthProviderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Gestiona la configuración de proveedores OAuth almacenada en BD.
 * Permite a los administradores habilitar/deshabilitar y configurar providers vía API.
 */
@Service
@RequiredArgsConstructor
public class OAuthProviderService {

    private final OAuthProviderRepository oAuthProviderRepository;

    public List<OAuthProviderResponse> listEnabledProviders() {
        return oAuthProviderRepository.findByEnabledTrue().stream()
                .map(this::toResponse)
                .toList();
    }

    public List<OAuthProviderResponse> listAllProviders() {
        return oAuthProviderRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public OAuthProviderResponse upsertProvider(String providerName, OAuthProviderRequest request) {
        OAuthProvider provider = oAuthProviderRepository.findByProviderName(providerName)
                .orElse(OAuthProvider.builder().providerName(providerName).build());

        provider.setClientId(request.getClientId());
        provider.setClientSecret(request.getClientSecret());
        provider.setRedirectUri(request.getRedirectUri());
        provider.setScopes(request.getScopes());
        provider.setAuthUrl(request.getAuthUrl());
        provider.setTokenUrl(request.getTokenUrl());
        provider.setUserInfoUrl(request.getUserInfoUrl());
        provider.setEnabled(request.isEnabled());

        return toResponse(oAuthProviderRepository.save(provider));
    }

    public OAuthProvider getEnabledProvider(String providerName) {
        return oAuthProviderRepository.findByProviderName(providerName)
                .filter(OAuthProvider::isEnabled)
                .orElseThrow(() -> new AuthException("Proveedor OAuth no disponible: " + providerName));
    }

    private OAuthProviderResponse toResponse(OAuthProvider p) {
        return OAuthProviderResponse.builder()
                .id(p.getId())
                .providerName(p.getProviderName())
                .redirectUri(p.getRedirectUri())
                .scopes(p.getScopes())
                .authUrl(p.getAuthUrl())
                .enabled(p.isEnabled())
                .build();
    }
}
