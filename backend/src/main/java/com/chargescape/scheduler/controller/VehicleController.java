package com.chargescape.scheduler.controller;

import com.chargescape.scheduler.dto.VehicleDto;
import com.chargescape.scheduler.service.VehicleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
@SecurityRequirement(name = "BearerAuth")
@Tag(name = "Vehicles", description = "Manage EV vehicles for the authenticated driver")
public class VehicleController {

    private final VehicleService vehicleService;

    @GetMapping
    @Operation(summary = "List all vehicles for the current user")
    public ResponseEntity<List<VehicleDto.Response>> list(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(vehicleService.getVehiclesForUser(user.getUsername()));
    }

    @PostMapping
    @Operation(summary = "Register a new EV vehicle")
    public ResponseEntity<VehicleDto.Response> create(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody VehicleDto.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(vehicleService.createVehicle(user.getUsername(), req));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single vehicle by ID")
    public ResponseEntity<VehicleDto.Response> get(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(vehicleService.getVehicle(id, user.getUsername()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a vehicle")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user) {
        vehicleService.deleteVehicle(id, user.getUsername());
        return ResponseEntity.noContent().build();
    }
}
