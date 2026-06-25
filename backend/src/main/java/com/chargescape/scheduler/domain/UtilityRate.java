package com.chargescape.scheduler.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalTime;

@Entity
@Table(name = "utility_rates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UtilityRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String label;       // e.g. "Off-Peak", "Mid-Peak", "On-Peak"

    @Column(nullable = false)
    private LocalTime windowStart;

    @Column(nullable = false)
    private LocalTime windowEnd;

    @Column(nullable = false)
    private double ratePerKwh;  // USD

    @Column(nullable = false)
    private boolean active = true;
}
