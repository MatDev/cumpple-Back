package com.cumpple.auth.dto;

import lombok.Data;

@Data
public class OAuthProviderRequest {
    private String clientId;
    private String clientSecret;
    private String redirectUri;
    private String scopes;
    private String authUrl;
    private String tokenUrl;
    private String userInfoUrl;
    private boolean enabled;
}
