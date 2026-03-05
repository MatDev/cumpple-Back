package com.cumpple.user.dto;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class CoupleResponse {
    private UUID id;
    private UUID memberOneId;
    private UUID memberTwoId;
    private String status;
}
