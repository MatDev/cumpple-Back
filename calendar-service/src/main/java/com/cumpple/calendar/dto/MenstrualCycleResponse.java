package com.cumpple.calendar.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class MenstrualCycleResponse {
    private UUID id;
    private UUID coupleId;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer approximateDurationDays;
    private String notes;
    private UUID createdBy;
    private UUID updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
