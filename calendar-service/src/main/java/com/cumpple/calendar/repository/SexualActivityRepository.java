package com.cumpple.calendar.repository;

import com.cumpple.calendar.entity.SexualActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SexualActivityRepository extends JpaRepository<SexualActivity, UUID> {

    List<SexualActivity> findByCoupleIdOrderByActivityDateDesc(UUID coupleId);

    List<SexualActivity> findByCoupleIdAndActivityDateBetweenOrderByActivityDateDesc(
            UUID coupleId, LocalDate from, LocalDate to);

    Optional<SexualActivity> findByIdAndCoupleId(UUID id, UUID coupleId);
}
