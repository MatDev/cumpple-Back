package com.cumpple.user.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
    name = "invite_links",
    indexes = {
        @Index(name = "idx_invite_links_token", columnList = "token", unique = true),
        @Index(name = "idx_invite_links_creator", columnList = "created_by_user_id")
    }
)
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class InviteLink {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String token;

    @Column(name = "created_by_user_id", nullable = false)
    private UUID createdByUserId;

    @Column(name = "couple_id", nullable = false)
    private UUID coupleId;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(nullable = false)
    private boolean used = false;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
