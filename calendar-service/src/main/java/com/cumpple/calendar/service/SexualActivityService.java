package com.cumpple.calendar.service;

import com.cumpple.calendar.dto.SexualActivityRequest;
import com.cumpple.calendar.dto.SexualActivityResponse;
import com.cumpple.calendar.entity.SexualActivity;
import com.cumpple.calendar.exception.CalendarException;
import com.cumpple.calendar.repository.SexualActivityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SexualActivityService {

    private final SexualActivityRepository sexualActivityRepository;

    @Transactional
    public SexualActivityResponse create(UUID coupleId, UUID userId, SexualActivityRequest request) {
        SexualActivity activity = SexualActivity.builder()
                .coupleId(coupleId)
                .activityDate(request.getActivityDate())
                .usedCondom(request.isUsedCondom())
                .tookPill(request.isTookPill())
                .notes(request.getNotes())
                .createdBy(userId)
                .build();
        return toResponse(sexualActivityRepository.save(activity));
    }

    public List<SexualActivityResponse> findAll(UUID coupleId) {
        return sexualActivityRepository.findByCoupleIdOrderByActivityDateDesc(coupleId)
                .stream().map(this::toResponse).toList();
    }

    public SexualActivityResponse findById(UUID coupleId, UUID activityId) {
        return sexualActivityRepository.findByIdAndCoupleId(activityId, coupleId)
                .map(this::toResponse)
                .orElseThrow(() -> new CalendarException("Actividad no encontrada"));
    }

    public List<SexualActivityResponse> findByDateRange(UUID coupleId, LocalDate from, LocalDate to) {
        return sexualActivityRepository
                .findByCoupleIdAndActivityDateBetweenOrderByActivityDateDesc(coupleId, from, to)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public SexualActivityResponse update(UUID coupleId, UUID activityId, UUID userId, SexualActivityRequest request) {
        SexualActivity activity = sexualActivityRepository.findByIdAndCoupleId(activityId, coupleId)
                .orElseThrow(() -> new CalendarException("Actividad no encontrada"));

        activity.setActivityDate(request.getActivityDate());
        activity.setUsedCondom(request.isUsedCondom());
        activity.setTookPill(request.isTookPill());
        activity.setNotes(request.getNotes());
        activity.setUpdatedBy(userId);

        return toResponse(sexualActivityRepository.save(activity));
    }

    @Transactional
    public void delete(UUID coupleId, UUID activityId) {
        SexualActivity activity = sexualActivityRepository.findByIdAndCoupleId(activityId, coupleId)
                .orElseThrow(() -> new CalendarException("Actividad no encontrada"));
        sexualActivityRepository.delete(activity);
    }

    private SexualActivityResponse toResponse(SexualActivity a) {
        return SexualActivityResponse.builder()
                .id(a.getId())
                .coupleId(a.getCoupleId())
                .activityDate(a.getActivityDate())
                .usedCondom(a.isUsedCondom())
                .tookPill(a.isTookPill())
                .notes(a.getNotes())
                .createdBy(a.getCreatedBy())
                .updatedBy(a.getUpdatedBy())
                .createdAt(a.getCreatedAt())
                .updatedAt(a.getUpdatedAt())
                .build();
    }
}
