package com.chargescape.scheduler.service;

import com.chargescape.scheduler.domain.UtilityRate;
import com.chargescape.scheduler.dto.RateDto;
import com.chargescape.scheduler.repository.UtilityRateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RateService {

    private final UtilityRateRepository rateRepository;

    public List<RateDto> getActiveRates() {
        return rateRepository.findByActiveTrue().stream()
                .sorted(Comparator.comparing(UtilityRate::getWindowStart))
                .map(r -> new RateDto(r.getId(), r.getLabel(),
                        r.getWindowStart(), r.getWindowEnd(), r.getRatePerKwh()))
                .toList();
    }

    public List<RateDto> getAllRates() {
        return rateRepository.findAll().stream()
                .sorted(Comparator.comparing(UtilityRate::getWindowStart))
                .map(r -> new RateDto(r.getId(), r.getLabel(),
                        r.getWindowStart(), r.getWindowEnd(), r.getRatePerKwh()))
                .toList();
    }
}
