package com.chargescape.scheduler.service;

import com.chargescape.scheduler.domain.ChargingSchedule;
import com.chargescape.scheduler.domain.UtilityRate;
import com.chargescape.scheduler.dto.ScheduleDto;
import com.chargescape.scheduler.repository.ScheduleRepository;
import com.chargescape.scheduler.repository.UtilityRateRepository;
import com.chargescape.scheduler.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final VehicleRepository vehicleRepository;
    private final UtilityRateRepository rateRepository;
    private final SqsPublisherService sqsPublisher;
    private final ChargingEventService chargingEventService;

    public List<ScheduleDto.Response> getSchedulesForUser(String username) {
        return scheduleRepository.findByVehicleUserId(
                        vehicleRepository.findAll().stream()
                                .filter(v -> v.getUser().getUsername().equals(username))
                                .findFirst().map(v -> v.getUser().getId()).orElse(-1L))
                .stream().map(this::toResponse).toList();
    }

    public List<ScheduleDto.Response> getSchedulesForVehicle(Long vehicleId, String username) {
        vehicleRepository.findById(vehicleId)
                .filter(v -> v.getUser().getUsername().equals(username))
                .orElseThrow(() -> new NoSuchElementException("Vehicle not found"));
        return scheduleRepository.findByVehicleId(vehicleId)
                .stream().map(this::toResponse).toList();
    }

    public ScheduleDto.Response requestSchedule(ScheduleDto.CreateRequest req, String username) {
        var vehicle = vehicleRepository.findById(req.vehicleId())
                .filter(v -> v.getUser().getUsername().equals(username))
                .orElseThrow(() -> new NoSuchElementException("Vehicle not found"));

        // Find the best (cheapest) rate window starting from next hour
        var bestRate = rateRepository.findByActiveTrue().stream()
                .min(Comparator.comparingDouble(UtilityRate::getRatePerKwh))
                .orElseThrow(() -> new IllegalStateException("No utility rates configured"));

        LocalDateTime start = nextWindowStart(bestRate.getWindowStart());
        LocalDateTime end = nextWindowEnd(bestRate.getWindowEnd(), start);

        double kwhNeeded = vehicle.getBatteryCapacityKwh()
                * (req.targetChargePercent() - vehicle.getCurrentChargePercent()) / 100.0;
        double estimatedCost = Math.max(0, kwhNeeded * bestRate.getRatePerKwh());

        var schedule = ChargingSchedule.builder()
                .vehicle(vehicle)
                .scheduledStart(start)
                .scheduledEnd(end)
                .estimatedCostUsd(estimatedCost)
                .targetChargePercent(req.targetChargePercent())
                .status(ChargingSchedule.ScheduleStatus.PENDING)
                .optimizerNote("Assigned to %s window (%.4f $/kWh)".formatted(bestRate.getLabel(), bestRate.getRatePerKwh()))
                .build();

        schedule = scheduleRepository.save(schedule);

        // Log event to DynamoDB
        chargingEventService.logEvent(vehicle.getId(), schedule.getId(), "SCHEDULE_REQUESTED");

        // Publish to SQS for async optimizer Lambda
        sqsPublisher.publishScheduleRequest(schedule.getId(), vehicle.getId());

        log.info("Schedule {} created for vehicle {} — start={} cost={}",
                schedule.getId(), vehicle.getId(), start, estimatedCost);

        return toResponse(schedule);
    }

    public ScheduleDto.Response cancelSchedule(Long scheduleId, String username) {
        var schedule = scheduleRepository.findById(scheduleId)
                .filter(s -> s.getVehicle().getUser().getUsername().equals(username))
                .orElseThrow(() -> new NoSuchElementException("Schedule not found"));
        schedule.setStatus(ChargingSchedule.ScheduleStatus.CANCELLED);
        return toResponse(scheduleRepository.save(schedule));
    }

    // ---- helpers ----

    private LocalDateTime nextWindowStart(LocalTime windowStart) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime candidate = now.toLocalDate().atTime(windowStart);
        return candidate.isAfter(now) ? candidate : candidate.plusDays(1);
    }

    private LocalDateTime nextWindowEnd(LocalTime windowEnd, LocalDateTime start) {
        LocalDateTime candidate = start.toLocalDate().atTime(windowEnd);
        return candidate.isAfter(start) ? candidate : candidate.plusDays(1);
    }

    private ScheduleDto.Response toResponse(ChargingSchedule s) {
        return new ScheduleDto.Response(
                s.getId(),
                s.getVehicle().getId(),
                s.getVehicle().getName(),
                s.getScheduledStart(),
                s.getScheduledEnd(),
                s.getEstimatedCostUsd(),
                s.getTargetChargePercent(),
                s.getStatus(),
                s.getOptimizerNote());
    }
}
