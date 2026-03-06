package com.cumpple.calendar.service;

import com.cumpple.calendar.dto.MenstrualCyclePredictionResponse;
import com.cumpple.calendar.dto.MenstrualCycleRequest;
import com.cumpple.calendar.dto.MenstrualCycleResponse;
import com.cumpple.calendar.entity.MenstrualCycle;
import com.cumpple.calendar.exception.CalendarException;
import com.cumpple.calendar.repository.MenstrualCycleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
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

    /**
     * Predice la próxima regla basándose en el historial de ciclos de la pareja.
     *
     * Algoritmo:
     *  1. Obtiene todos los ciclos ordenados por startDate ASC.
     *  2. Calcula los intervalos de días entre startDates consecutivos.
     *  3. Promedia esos intervalos → longitud promedio del ciclo.
     *  4. predictedNextStartDate = último startDate + longitud promedio.
     *  5. Si solo hay 1 ciclo, usa 28 días por defecto y marca sufficientData=false.
     */
    public MenstrualCyclePredictionResponse getPrediction(UUID coupleId) {
        List<MenstrualCycle> cycles = menstrualCycleRepository.findByCoupleIdOrderByStartDateAsc(coupleId);

        if (cycles.isEmpty()) {
            throw new CalendarException("No hay ciclos registrados para calcular la predicción");
        }

        LocalDate lastStartDate = cycles.get(cycles.size() - 1).getStartDate();
        Integer avgDuration = calculateAveragePeriodDuration(cycles);

        if (cycles.size() == 1) {
            return MenstrualCyclePredictionResponse.builder()
                    .predictedNextStartDate(lastStartDate.plusDays(28))
                    .averageCycleLengthDays(28)
                    .averagePeriodDurationDays(avgDuration)
                    .cyclesAnalyzed(1)
                    .sufficientData(false)
                    .lastCycleStartDate(lastStartDate)
                    .build();
        }

        // Intervalos entre startDates consecutivos
        long totalIntervalDays = 0;
        for (int i = 1; i < cycles.size(); i++) {
            totalIntervalDays += ChronoUnit.DAYS.between(
                    cycles.get(i - 1).getStartDate(),
                    cycles.get(i).getStartDate()
            );
        }
        int intervals = cycles.size() - 1;
        int avgCycleLength = (int) Math.round((double) totalIntervalDays / intervals);

        return MenstrualCyclePredictionResponse.builder()
                .predictedNextStartDate(lastStartDate.plusDays(avgCycleLength))
                .averageCycleLengthDays(avgCycleLength)
                .averagePeriodDurationDays(avgDuration)
                .cyclesAnalyzed(cycles.size())
                .sufficientData(true)
                .lastCycleStartDate(lastStartDate)
                .build();
    }

    /** Promedia la duración del sangrado entre ciclos que tengan ese dato. */
    private Integer calculateAveragePeriodDuration(List<MenstrualCycle> cycles) {
        List<Integer> durations = cycles.stream()
                .map(c -> {
                    if (c.getApproximateDurationDays() != null) return c.getApproximateDurationDays();
                    if (c.getEndDate() != null)
                        return (int) ChronoUnit.DAYS.between(c.getStartDate(), c.getEndDate());
                    return null;
                })
                .filter(d -> d != null)
                .toList();

        if (durations.isEmpty()) return null;
        return (int) Math.round(durations.stream().mapToInt(Integer::intValue).average().orElse(0));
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
