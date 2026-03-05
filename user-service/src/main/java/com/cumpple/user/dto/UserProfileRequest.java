package com.cumpple.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserProfileRequest {

    @NotBlank(message = "El nombre es requerido")
    @Size(max = 100)
    private String displayName;

    @Size(max = 500)
    private String avatarUrl;
}
