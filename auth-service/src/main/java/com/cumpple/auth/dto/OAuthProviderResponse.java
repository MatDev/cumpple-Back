package com.cumpple.auth.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OAuthProviderResponse {
    private Long id;
    private String providerName;
    private String redirectUri;
    private String scopes;
    private String authUrl;
    private boolean enabled;
    // clientId y clientSecret NO se exponen en la respuesta por seguridad
}
