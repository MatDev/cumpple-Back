package com.cumpple.calendar.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class SexualActivityRequest {

    @NotNull(message = "La fecha de la actividad es requerida")
    private LocalDate activityDate;

    private boolean usedCondom;

    private boolean tookPill;

    private String notes;
}
