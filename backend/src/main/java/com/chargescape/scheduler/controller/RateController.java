package com.chargescape.scheduler.controller;

import com.chargescape.scheduler.dto.RateDto;
import com.chargescape.scheduler.service.RateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rates")
@RequiredArgsConstructor
@Tag(name = "Utility Rates", description = "View time-of-use utility rate windows")
public class RateController {

    private final RateService rateService;

    @GetMapping
    @Operation(summary = "List all active utility rate windows")
    public ResponseEntity<List<RateDto>> getActive() {
        return ResponseEntity.ok(rateService.getActiveRates());
    }

    @GetMapping("/all")
    @Operation(summary = "List all rate windows including inactive")
    public ResponseEntity<List<RateDto>> getAll() {
        return ResponseEntity.ok(rateService.getAllRates());
    }
}
