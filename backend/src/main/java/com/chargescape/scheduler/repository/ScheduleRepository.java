package com.chargescape.scheduler.repository;

import com.chargescape.scheduler.domain.ChargingSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ScheduleRepository extends JpaRepository<ChargingSchedule, Long> {
    List<ChargingSchedule> findByVehicleId(Long vehicleId);
    List<ChargingSchedule> findByVehicleUserId(Long userId);
}
