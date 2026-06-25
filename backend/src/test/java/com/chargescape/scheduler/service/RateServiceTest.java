package com.chargescape.scheduler.service;

import com.chargescape.scheduler.domain.UtilityRate;
import com.chargescape.scheduler.dto.RateDto;
import com.chargescape.scheduler.repository.UtilityRateRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RateServiceTest {

    @Mock
    private UtilityRateRepository rateRepository;

    @InjectMocks
    private RateService rateService;

    private List<UtilityRate> rates;

    @BeforeEach
    void setUp() {
        rates = List.of(
                buildRate(1L, "On-Peak", LocalTime.of(17, 0), LocalTime.of(21, 0), 0.32),
                buildRate(2L, "Off-Peak", LocalTime.of(23, 0), LocalTime.of(6, 0), 0.08),
                buildRate(3L, "Mid-Peak", LocalTime.of(9, 0), LocalTime.of(17, 0), 0.18)
        );
    }

    @Test
    @DisplayName("getActiveRates returns rates sorted by windowStart ascending")
    void getActiveRates_returnsSortedByWindowStart() {
        when(rateRepository.findByActiveTrue()).thenReturn(rates);

        List<RateDto> result = rateService.getActiveRates();

        assertThat(result).hasSize(3);
        assertThat(result.get(0).windowStart()).isEqualTo(LocalTime.of(9, 0));
        assertThat(result.get(1).windowStart()).isEqualTo(LocalTime.of(17, 0));
        assertThat(result.get(2).windowStart()).isEqualTo(LocalTime.of(23, 0));
    }

    @Test
    @DisplayName("getActiveRates maps all fields correctly")
    void getActiveRates_mapsFieldsCorrectly() {
        when(rateRepository.findByActiveTrue()).thenReturn(List.of(rates.get(1)));

        RateDto dto = rateService.getActiveRates().get(0);

        assertThat(dto.label()).isEqualTo("Off-Peak");
        assertThat(dto.ratePerKwh()).isEqualTo(0.08);
        assertThat(dto.id()).isEqualTo(2L);
    }

    private UtilityRate buildRate(Long id, String label, LocalTime start, LocalTime end, double rate) {
        return UtilityRate.builder()
                .id(id).label(label)
                .windowStart(start).windowEnd(end)
                .ratePerKwh(rate).active(true).build();
    }
}
