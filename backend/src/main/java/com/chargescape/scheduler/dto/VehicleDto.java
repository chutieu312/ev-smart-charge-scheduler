package com.chargescape.scheduler.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public class VehicleDto {

    public record CreateRequest(
            @NotBlank String name,
            @NotBlank String model,
            @PositiveOrZero double batteryCapacityKwh,
            @PositiveOrZero double currentChargePercent,
            double targetChargePercent,
            double maxCostCap
    ) {}

    public record Response(
            Long id,
            String name,
            String model,
            double batteryCapacityKwh,
            double currentChargePercent,
            double targetChargePercent,
            double maxCostCap
    ) {}
}
