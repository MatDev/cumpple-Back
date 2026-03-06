package com.cumpple.calendar.controller;

import com.cumpple.calendar.dto.MenstrualCyclePredictionResponse;
import com.cumpple.calendar.dto.MenstrualCycleRequest;
import com.cumpple.calendar.dto.MenstrualCycleResponse;
import com.cumpple.calendar.service.MenstrualCycleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/calendar/cycles")
@RequiredArgsConstructor
@Tag(name = "Ciclos Menstruales", description = "Registro y predicción de ciclos menstruales")
public class MenstrualCycleController {

    private final MenstrualCycleService menstrualCycleService;

    @Operation(summary = "Registrar un nuevo ciclo menstrual")
    @PostMapping
    public ResponseEntity<MenstrualCycleResponse> create(
            @RequestHeader("X-Couple-Id") String coupleId,
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody MenstrualCycleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(menstrualCycleService.create(
                        UUID.fromString(coupleId), UUID.fromString(userId), request));
    }

    @Operation(summary = "Listar todos los ciclos de la pareja")
    @GetMapping
    public ResponseEntity<List<MenstrualCycleResponse>> findAll(
            @RequestHeader("X-Couple-Id") String coupleId) {
        return ResponseEntity.ok(menstrualCycleService.findAll(UUID.fromString(coupleId)));
    }

    @Operation(summary = "Obtener el ciclo activo actual")
    @GetMapping("/current")
    public ResponseEntity<MenstrualCycleResponse> findCurrent(
            @RequestHeader("X-Couple-Id") String coupleId) {
        return ResponseEntity.ok(menstrualCycleService.findCurrent(UUID.fromString(coupleId)));
    }

    @Operation(
        summary = "Predecir la próxima regla",
        description = "Calcula la fecha estimada del próximo ciclo basándose en el promedio de ciclos anteriores. " +
                      "El resultado incluye la fecha predicha (para marcar en el calendario), " +
                      "la duración promedio del ciclo y el número de ciclos analizados."
    )
    @GetMapping("/prediction")
    public ResponseEntity<MenstrualCyclePredictionResponse> getPrediction(
            @RequestHeader("X-Couple-Id") String coupleId) {
        return ResponseEntity.ok(menstrualCycleService.getPrediction(UUID.fromString(coupleId)));
    }

    @Operation(summary = "Obtener un ciclo por ID")
    @GetMapping("/{id}")
    public ResponseEntity<MenstrualCycleResponse> findById(
            @RequestHeader("X-Couple-Id") String coupleId,
            @PathVariable UUID id) {
        return ResponseEntity.ok(menstrualCycleService.findById(UUID.fromString(coupleId), id));
    }

    @Operation(summary = "Actualizar un ciclo menstrual")
    @PutMapping("/{id}")
    public ResponseEntity<MenstrualCycleResponse> update(
            @RequestHeader("X-Couple-Id") String coupleId,
            @RequestHeader("X-User-Id") String userId,
            @PathVariable UUID id,
            @Valid @RequestBody MenstrualCycleRequest request) {
        return ResponseEntity.ok(menstrualCycleService.update(
                UUID.fromString(coupleId), id, UUID.fromString(userId), request));
    }

    @Operation(summary = "Eliminar un ciclo menstrual")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @RequestHeader("X-Couple-Id") String coupleId,
            @PathVariable UUID id) {
        menstrualCycleService.delete(UUID.fromString(coupleId), id);
        return ResponseEntity.noContent().build();
    }
}
