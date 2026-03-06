package com.cumpple.calendar.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Respuesta de un ciclo menstrual registrado")
public class MenstrualCycleResponse {
    @Schema(description = "ID único del ciclo")
    private UUID id;
    private UUID coupleId;
    @Schema(description = "Fecha de inicio del ciclo")
    private LocalDate startDate;
    @Schema(description = "Fecha de fin del ciclo (null si aún activo)")
    private LocalDate endDate;
    @Schema(description = "Duración aproximada del sangrado en días")
    private Integer approximateDurationDays;
    private String notes;
    private UUID createdBy;
    private UUID updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
