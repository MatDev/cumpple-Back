package com.cumpple.user.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Representa el ambiente compartido entre dos usuarios (relación 1:1).
 * Los dos miembros son referenciados por su UUID de perfil.
 */
@Entity
@Table(name = "couples")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Couple {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "member_one_id", nullable = false, unique = true)
    private UUID memberOneId;

    @Column(name = "member_two_id", unique = true)
    private UUID memberTwoId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CoupleStatus status;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public enum CoupleStatus {
        PENDING,   // esperando que el segundo miembro acepte el invite
        ACTIVE,    // pareja activa con 2 miembros
        DISSOLVED  // pareja disuelta
    }
}
