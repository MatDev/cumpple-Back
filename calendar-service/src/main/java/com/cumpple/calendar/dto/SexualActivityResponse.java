package com.cumpple.calendar.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class SexualActivityResponse {
    private UUID id;
    private UUID coupleId;
    private LocalDate activityDate;
    private boolean usedCondom;
    private boolean tookPill;
    private String notes;
    private UUID createdBy;
    private UUID updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
