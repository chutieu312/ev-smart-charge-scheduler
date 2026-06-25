package com.chargescape.scheduler.controller;

import com.chargescape.scheduler.service.ChargingEventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
@SecurityRequirement(name = "BearerAuth")
@Tag(name = "Charging Events", description = "DynamoDB-backed charging event log")
public class EventController {

    private final ChargingEventService chargingEventService;

    @GetMapping("/vehicle/{vehicleId}")
    @Operation(summary = "Get charging events for a vehicle from DynamoDB")
    public ResponseEntity<List<Map<String, AttributeValue>>> getEvents(@PathVariable Long vehicleId) {
        return ResponseEntity.ok(chargingEventService.getEventsForVehicle(vehicleId));
    }
}
