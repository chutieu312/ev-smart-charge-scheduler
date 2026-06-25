package com.chargescape.scheduler.dto;

import java.time.LocalTime;

public record RateDto(
        Long id,
        String label,
        LocalTime windowStart,
        LocalTime windowEnd,
        double ratePerKwh
) {}
