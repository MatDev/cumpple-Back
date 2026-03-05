package com.cumpple.user.dto;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class UserProfileResponse {
    private UUID id;
    private String displayName;
    private String avatarUrl;
    private UUID coupleId;
}
