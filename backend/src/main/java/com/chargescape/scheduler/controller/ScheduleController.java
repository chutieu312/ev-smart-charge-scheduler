package com.chargescape.scheduler.controller;

import com.chargescape.scheduler.dto.ScheduleDto;
import com.chargescape.scheduler.service.ScheduleService;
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
@RequestMapping("/api/schedules")
@RequiredArgsConstructor
@SecurityRequirement(name = "BearerAuth")
@Tag(name = "Schedules", description = "Request and manage optimized charging schedules")
public class ScheduleController {

    private final ScheduleService scheduleService;

    @GetMapping
    @Operation(summary = "List all schedules for the current user")
    public ResponseEntity<List<ScheduleDto.Response>> list(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(scheduleService.getSchedulesForUser(user.getUsername()));
    }

    @GetMapping("/vehicle/{vehicleId}")
    @Operation(summary = "Get schedules for a specific vehicle")
    public ResponseEntity<List<ScheduleDto.Response>> byVehicle(
            @PathVariable Long vehicleId,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(scheduleService.getSchedulesForVehicle(vehicleId, user.getUsername()));
    }

    @PostMapping
    @Operation(summary = "Request an optimized charging schedule for a vehicle")
    public ResponseEntity<ScheduleDto.Response> request(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody ScheduleDto.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(scheduleService.requestSchedule(req, user.getUsername()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancel a charging schedule")
    public ResponseEntity<ScheduleDto.Response> cancel(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(scheduleService.cancelSchedule(id, user.getUsername()));
    }
}
