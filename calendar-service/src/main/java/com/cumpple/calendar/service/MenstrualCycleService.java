package com.cumpple.calendar.service;

import com.cumpple.calendar.dto.MenstrualCycleRequest;
import com.cumpple.calendar.dto.MenstrualCycleResponse;
import com.cumpple.calendar.entity.MenstrualCycle;
import com.cumpple.calendar.exception.CalendarException;
import com.cumpple.calendar.repository.MenstrualCycleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MenstrualCycleService {

    private final MenstrualCycleRepository menstrualCycleRepository;

    @Transactional
    public MenstrualCycleResponse create(UUID coupleId, UUID userId, MenstrualCycleRequest request) {
        MenstrualCycle cycle = MenstrualCycle.builder()
                .coupleId(coupleId)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .approximateDurationDays(request.getApproximateDurationDays())
                .notes(request.getNotes())
                .createdBy(userId)
                .build();
        return toResponse(menstrualCycleRepository.save(cycle));
    }

    public List<MenstrualCycleResponse> findAll(UUID coupleId) {
        return menstrualCycleRepository.findByCoupleIdOrderByStartDateDesc(coupleId)
                .stream().map(this::toResponse).toList();
    }

    public MenstrualCycleResponse findById(UUID coupleId, UUID cycleId) {
        return menstrualCycleRepository.findByIdAndCoupleId(cycleId, coupleId)
                .map(this::toResponse)
                .orElseThrow(() -> new CalendarException("Ciclo no encontrado"));
    }

    public MenstrualCycleResponse findCurrent(UUID coupleId) {
        return menstrualCycleRepository.findCurrentByCoupleId(coupleId)
                .map(this::toResponse)
                .orElseThrow(() -> new CalendarException("No hay ciclo activo registrado"));
    }

    @Transactional
    public MenstrualCycleResponse update(UUID coupleId, UUID cycleId, UUID userId, MenstrualCycleRequest request) {
        MenstrualCycle cycle = menstrualCycleRepository.findByIdAndCoupleId(cycleId, coupleId)
                .orElseThrow(() -> new CalendarException("Ciclo no encontrado"));

        cycle.setStartDate(request.getStartDate());
        cycle.setEndDate(request.getEndDate());
        cycle.setApproximateDurationDays(request.getApproximateDurationDays());
        cycle.setNotes(request.getNotes());
        cycle.setUpdatedBy(userId);

        return toResponse(menstrualCycleRepository.save(cycle));
    }

    @Transactional
    public void delete(UUID coupleId, UUID cycleId) {
        MenstrualCycle cycle = menstrualCycleRepository.findByIdAndCoupleId(cycleId, coupleId)
                .orElseThrow(() -> new CalendarException("Ciclo no encontrado"));
        menstrualCycleRepository.delete(cycle);
    }

    private MenstrualCycleResponse toResponse(MenstrualCycle c) {
        return MenstrualCycleResponse.builder()
                .id(c.getId())
                .coupleId(c.getCoupleId())
                .startDate(c.getStartDate())
                .endDate(c.getEndDate())
                .approximateDurationDays(c.getApproximateDurationDays())
                .notes(c.getNotes())
                .createdBy(c.getCreatedBy())
                .updatedBy(c.getUpdatedBy())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }
}
