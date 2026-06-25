package com.chargescape.scheduler.service;

import com.chargescape.scheduler.domain.Vehicle;
import com.chargescape.scheduler.dto.VehicleDto;
import com.chargescape.scheduler.repository.UserRepository;
import com.chargescape.scheduler.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;

    public List<VehicleDto.Response> getVehiclesForUser(String username) {
        var user = userRepository.findByUsername(username).orElseThrow();
        return vehicleRepository.findByUserId(user.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    public VehicleDto.Response createVehicle(String username, VehicleDto.CreateRequest req) {
        var user = userRepository.findByUsername(username).orElseThrow();
        var vehicle = Vehicle.builder()
                .name(req.name())
                .model(req.model())
                .batteryCapacityKwh(req.batteryCapacityKwh())
                .currentChargePercent(req.currentChargePercent())
                .targetChargePercent(req.targetChargePercent() > 0 ? req.targetChargePercent() : 80.0)
                .maxCostCap(req.maxCostCap() > 0 ? req.maxCostCap() : 5.0)
                .user(user)
                .build();
        return toResponse(vehicleRepository.save(vehicle));
    }

    public VehicleDto.Response getVehicle(Long vehicleId, String username) {
        var vehicle = vehicleRepository.findById(vehicleId)
                .filter(v -> v.getUser().getUsername().equals(username))
                .orElseThrow(() -> new NoSuchElementException("Vehicle not found"));
        return toResponse(vehicle);
    }

    public void deleteVehicle(Long vehicleId, String username) {
        var vehicle = vehicleRepository.findById(vehicleId)
                .filter(v -> v.getUser().getUsername().equals(username))
                .orElseThrow(() -> new NoSuchElementException("Vehicle not found"));
        vehicleRepository.delete(vehicle);
    }

    private VehicleDto.Response toResponse(Vehicle v) {
        return new VehicleDto.Response(
                v.getId(), v.getName(), v.getModel(),
                v.getBatteryCapacityKwh(), v.getCurrentChargePercent(),
                v.getTargetChargePercent(), v.getMaxCostCap());
    }
}
