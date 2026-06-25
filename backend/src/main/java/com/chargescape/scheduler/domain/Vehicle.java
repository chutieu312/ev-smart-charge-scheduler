package com.chargescape.scheduler.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "vehicles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String name;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String model;

    @PositiveOrZero
    @Column(nullable = false)
    private double batteryCapacityKwh;

    @PositiveOrZero
    @Column(nullable = false)
    private double currentChargePercent;

    @Column(nullable = false)
    private double targetChargePercent = 80.0;

    @Column(nullable = false)
    private double maxCostCap = 5.0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ChargingSchedule> schedules;
}
