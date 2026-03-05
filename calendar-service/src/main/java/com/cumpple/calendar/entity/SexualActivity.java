package com.cumpple.calendar.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
    name = "sexual_activities",
    indexes = {
        @Index(name = "idx_sexual_activities_couple_id", columnList = "couple_id"),
        @Index(name = "idx_sexual_activities_date", columnList = "couple_id, activity_date")
    }
)
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class SexualActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "couple_id", nullable = false)
    private UUID coupleId;

    @Column(name = "activity_date", nullable = false)
    private LocalDate activityDate;

    @Column(name = "used_condom", nullable = false)
    private boolean usedCondom;

    @Column(name = "took_pill", nullable = false)
    private boolean tookPill;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_by", nullable = false)
    private UUID createdBy;

    @Column(name = "updated_by")
    private UUID updatedBy;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
