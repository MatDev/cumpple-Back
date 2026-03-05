package com.cumpple.calendar.controller;

import com.cumpple.calendar.dto.MenstrualCycleRequest;
import com.cumpple.calendar.dto.MenstrualCycleResponse;
import com.cumpple.calendar.service.MenstrualCycleService;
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
public class MenstrualCycleController {

    private final MenstrualCycleService menstrualCycleService;

    @PostMapping
    public ResponseEntity<MenstrualCycleResponse> create(
            @RequestHeader("X-Couple-Id") String coupleId,
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody MenstrualCycleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(menstrualCycleService.create(
                        UUID.fromString(coupleId), UUID.fromString(userId), request));
    }

    @GetMapping
    public ResponseEntity<List<MenstrualCycleResponse>> findAll(
            @RequestHeader("X-Couple-Id") String coupleId) {
        return ResponseEntity.ok(menstrualCycleService.findAll(UUID.fromString(coupleId)));
    }

    @GetMapping("/current")
    public ResponseEntity<MenstrualCycleResponse> findCurrent(
            @RequestHeader("X-Couple-Id") String coupleId) {
        return ResponseEntity.ok(menstrualCycleService.findCurrent(UUID.fromString(coupleId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MenstrualCycleResponse> findById(
            @RequestHeader("X-Couple-Id") String coupleId,
            @PathVariable UUID id) {
        return ResponseEntity.ok(menstrualCycleService.findById(UUID.fromString(coupleId), id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MenstrualCycleResponse> update(
            @RequestHeader("X-Couple-Id") String coupleId,
            @RequestHeader("X-User-Id") String userId,
            @PathVariable UUID id,
            @Valid @RequestBody MenstrualCycleRequest request) {
        return ResponseEntity.ok(menstrualCycleService.update(
                UUID.fromString(coupleId), id, UUID.fromString(userId), request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @RequestHeader("X-Couple-Id") String coupleId,
            @PathVariable UUID id) {
        menstrualCycleService.delete(UUID.fromString(coupleId), id);
        return ResponseEntity.noContent().build();
    }
}
