package com.cumpple.calendar.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
@Schema(description = "Predicción del próximo ciclo menstrual basada en el historial")
public class MenstrualCyclePredictionResponse {

    @Schema(description = "Fecha estimada de inicio del próximo ciclo")
    private LocalDate predictedNextStartDate;

    @Schema(description = "Duración promedio del ciclo en días (entre inicios consecutivos)")
    private Integer averageCycleLengthDays;

    @Schema(description = "Duración promedio del sangrado en días")
    private Integer averagePeriodDurationDays;

    @Schema(description = "Número de ciclos usados para calcular el promedio")
    private Integer cyclesAnalyzed;

    @Schema(description = "Indica si hay suficientes datos para una predicción confiable (mínimo 2 ciclos)")
    private Boolean sufficientData;

    @Schema(description = "Fecha de inicio del último ciclo registrado")
    private LocalDate lastCycleStartDate;
}
