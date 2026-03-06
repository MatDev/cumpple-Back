package com.cumpple.calendar.repository;

import com.cumpple.calendar.entity.MenstrualCycle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MenstrualCycleRepository extends JpaRepository<MenstrualCycle, UUID> {

    List<MenstrualCycle> findByCoupleIdOrderByStartDateDesc(UUID coupleId);

    /** Ciclo activo: sin end_date o el más reciente sin cerrar */
    @Query("""
        SELECT m FROM MenstrualCycle m
        WHERE m.coupleId = :coupleId
          AND m.endDate IS NULL
        ORDER BY m.startDate DESC
        LIMIT 1
        """)
    Optional<MenstrualCycle> findCurrentByCoupleId(UUID coupleId);

    Optional<MenstrualCycle> findByIdAndCoupleId(UUID id, UUID coupleId);

    /** Todos los ciclos ordenados por startDate ASC para calcular intervalos */
    List<MenstrualCycle> findByCoupleIdOrderByStartDateAsc(UUID coupleId);
}
