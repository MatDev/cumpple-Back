package com.cumpple.user.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class InviteLinkResponse {
    private String inviteUrl;
    private String token;
    private LocalDateTime expiresAt;
}
