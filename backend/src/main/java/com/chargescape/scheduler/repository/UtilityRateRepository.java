package com.chargescape.scheduler.repository;

import com.chargescape.scheduler.domain.UtilityRate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UtilityRateRepository extends JpaRepository<UtilityRate, Long> {
    List<UtilityRate> findByActiveTrue();
}
