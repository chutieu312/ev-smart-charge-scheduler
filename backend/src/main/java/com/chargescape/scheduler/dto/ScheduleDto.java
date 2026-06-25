package com.chargescape.scheduler.dto;

import com.chargescape.scheduler.domain.ChargingSchedule;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public class ScheduleDto {

    public record CreateRequest(
            @NotNull Long vehicleId,
            @Positive double targetChargePercent
    ) {}

    public record Response(
            Long id,
            Long vehicleId,
            String vehicleName,
            LocalDateTime scheduledStart,
            LocalDateTime scheduledEnd,
            double estimatedCostUsd,
            double targetChargePercent,
            ChargingSchedule.ScheduleStatus status,
            String optimizerNote
    ) {}
}
