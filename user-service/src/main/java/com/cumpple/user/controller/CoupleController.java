package com.cumpple.user.controller;

import com.cumpple.user.dto.CoupleResponse;
import com.cumpple.user.dto.InviteLinkResponse;
import com.cumpple.user.service.CoupleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/users/couples")
@RequiredArgsConstructor
public class CoupleController {

    private final CoupleService coupleService;

    /** Crear pareja y obtener link de invitación */
    @PostMapping
    public ResponseEntity<InviteLinkResponse> createCouple(
            @RequestHeader("X-User-Id") String userId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(coupleService.createCoupleAndGenerateInvite(UUID.fromString(userId)));
    }

    /** Obtener info de mi pareja */
    @GetMapping("/me")
    public ResponseEntity<CoupleResponse> getMyCouple(
            @RequestHeader("X-User-Id") String userId) {
        return ResponseEntity.ok(coupleService.getMyCouple(UUID.fromString(userId)));
    }

    /** Generar nuevo link de invitación */
    @PostMapping("/invite")
    public ResponseEntity<InviteLinkResponse> generateInvite(
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader("X-Couple-Id") String coupleId) {
        return ResponseEntity.ok(coupleService.generateInvite(
                UUID.fromString(userId), UUID.fromString(coupleId)));
    }

    /** Aceptar invitación y unirse a la pareja */
    @PostMapping("/join/{token}")
    public ResponseEntity<CoupleResponse> joinCouple(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String token) {
        return ResponseEntity.ok(coupleService.acceptInvite(UUID.fromString(userId), token));
    }

    /** Salir de la pareja */
    @DeleteMapping("/leave")
    public ResponseEntity<Void> leaveCouple(
            @RequestHeader("X-User-Id") String userId) {
        coupleService.leaveCouple(UUID.fromString(userId));
        return ResponseEntity.noContent().build();
    }
}
