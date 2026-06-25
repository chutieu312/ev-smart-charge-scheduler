package com.chargescape.scheduler.service;

import com.chargescape.scheduler.domain.ChargingSchedule;
import com.chargescape.scheduler.domain.User;
import com.chargescape.scheduler.domain.UtilityRate;
import com.chargescape.scheduler.domain.Vehicle;
import com.chargescape.scheduler.dto.ScheduleDto;
import com.chargescape.scheduler.repository.ScheduleRepository;
import com.chargescape.scheduler.repository.UtilityRateRepository;
import com.chargescape.scheduler.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScheduleServiceTest {

    @Mock private ScheduleRepository scheduleRepository;
    @Mock private VehicleRepository vehicleRepository;
    @Mock private UtilityRateRepository rateRepository;
    @Mock private SqsPublisherService sqsPublisher;
    @Mock private ChargingEventService chargingEventService;

    @InjectMocks
    private ScheduleService scheduleService;

    private User user;
    private Vehicle vehicle;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).username("driver").email("d@test.com").password("x").build();
        vehicle = Vehicle.builder()
                .id(10L).name("Tesla").model("Model 3")
                .batteryCapacityKwh(80.0).currentChargePercent(20.0)
                .targetChargePercent(80.0).maxCostCap(5.0).user(user).build();
    }

    @Test
    @DisplayName("requestSchedule picks the cheapest rate window")
    void requestSchedule_picksCheapestRate() {
        var rates = List.of(
                buildRate("On-Peak", LocalTime.of(17, 0), LocalTime.of(21, 0), 0.32),
                buildRate("Off-Peak", LocalTime.of(23, 0), LocalTime.of(6, 0), 0.08),
                buildRate("Mid-Peak", LocalTime.of(9, 0), LocalTime.of(17, 0), 0.18)
        );

        when(vehicleRepository.findById(10L)).thenReturn(Optional.of(vehicle));
        when(rateRepository.findByActiveTrue()).thenReturn(rates);

        var savedSchedule = ChargingSchedule.builder()
                .id(1L).vehicle(vehicle)
                .status(ChargingSchedule.ScheduleStatus.PENDING)
                .estimatedCostUsd(3.84).targetChargePercent(80.0)
                .optimizerNote("Off-Peak window").build();
        when(scheduleRepository.save(any())).thenReturn(savedSchedule);

        var req = new ScheduleDto.CreateRequest(10L, 80.0);
        var result = scheduleService.requestSchedule(req, "driver");

        assertThat(result).isNotNull();

        // Verify the saved schedule used the cheapest rate
        ArgumentCaptor<ChargingSchedule> captor = ArgumentCaptor.forClass(ChargingSchedule.class);
        verify(scheduleRepository).save(captor.capture());
        assertThat(captor.getValue().getOptimizerNote()).contains("Off-Peak");

        // Verify SQS was notified
        verify(sqsPublisher).publishScheduleRequest(any(), eq(10L));
        // Verify DynamoDB event was logged
        verify(chargingEventService).logEvent(eq(10L), any(), eq("SCHEDULE_REQUESTED"));
    }

    @Test
    @DisplayName("requestSchedule throws when vehicle not owned by user")
    void requestSchedule_throwsWhenNotOwner() {
        var otherUser = User.builder().id(99L).username("hacker").build();
        var otherVehicle = Vehicle.builder().id(10L).user(otherUser).build();

        when(vehicleRepository.findById(10L)).thenReturn(Optional.of(otherVehicle));

        assertThatThrownBy(() ->
                scheduleService.requestSchedule(new ScheduleDto.CreateRequest(10L, 80.0), "driver"))
                .isInstanceOf(java.util.NoSuchElementException.class);
    }

    private UtilityRate buildRate(String label, LocalTime start, LocalTime end, double rate) {
        return UtilityRate.builder().label(label).windowStart(start).windowEnd(end).ratePerKwh(rate).active(true).build();
    }
}
