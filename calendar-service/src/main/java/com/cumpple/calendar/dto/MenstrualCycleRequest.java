package com.cumpple.calendar.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class MenstrualCycleRequest {

    @NotNull(message = "La fecha de inicio es requerida")
    private LocalDate startDate;

    private LocalDate endDate;

    private Integer approximateDurationDays;

    private String notes;
}
