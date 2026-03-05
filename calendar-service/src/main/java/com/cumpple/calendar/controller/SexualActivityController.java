package com.cumpple.calendar.controller;

import com.cumpple.calendar.dto.SexualActivityRequest;
import com.cumpple.calendar.dto.SexualActivityResponse;
import com.cumpple.calendar.service.SexualActivityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/calendar/activities")
@RequiredArgsConstructor
public class SexualActivityController {

    private final SexualActivityService sexualActivityService;

    @PostMapping
    public ResponseEntity<SexualActivityResponse> create(
            @RequestHeader("X-Couple-Id") String coupleId,
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody SexualActivityRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(sexualActivityService.create(
                        UUID.fromString(coupleId), UUID.fromString(userId), request));
    }

    @GetMapping
    public ResponseEntity<List<SexualActivityResponse>> findAll(
            @RequestHeader("X-Couple-Id") String coupleId) {
        return ResponseEntity.ok(sexualActivityService.findAll(UUID.fromString(coupleId)));
    }

    @GetMapping("/by-date")
    public ResponseEntity<List<SexualActivityResponse>> findByDateRange(
            @RequestHeader("X-Couple-Id") String coupleId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(
                sexualActivityService.findByDateRange(UUID.fromString(coupleId), from, to));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SexualActivityResponse> findById(
            @RequestHeader("X-Couple-Id") String coupleId,
            @PathVariable UUID id) {
        return ResponseEntity.ok(sexualActivityService.findById(UUID.fromString(coupleId), id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SexualActivityResponse> update(
            @RequestHeader("X-Couple-Id") String coupleId,
            @RequestHeader("X-User-Id") String userId,
            @PathVariable UUID id,
            @Valid @RequestBody SexualActivityRequest request) {
        return ResponseEntity.ok(sexualActivityService.update(
                UUID.fromString(coupleId), id, UUID.fromString(userId), request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @RequestHeader("X-Couple-Id") String coupleId,
            @PathVariable UUID id) {
        sexualActivityService.delete(UUID.fromString(coupleId), id);
        return ResponseEntity.noContent().build();
    }
}
