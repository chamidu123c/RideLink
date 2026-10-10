package com.ridelink.fare_service.controller;

import com.ridelink.fare_service.dto.FareEstimateRequest;
import com.ridelink.fare_service.dto.FareEstimateResponse;
import com.ridelink.fare_service.dto.FinalFareCalculationRequest;
import com.ridelink.fare_service.dto.FinalFareCalculationResponse;
import com.ridelink.fare_service.service.FareCalculationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fares")
@Tag(name = "Fare Controller", description = "Endpoints for upfront fare estimation and final ride fare computation")
public class FareController {

    private final FareCalculationService fareService;

    public FareController(FareCalculationService fareService) {
        this.fareService = fareService;
    }

    @PostMapping("/estimate")
    @Operation(summary = "Estimate ride fare based on distance and optional surge multiplier")
    public ResponseEntity<FareEstimateResponse> estimateFare(@Valid @RequestBody FareEstimateRequest request) {
        FareEstimateResponse response = fareService.estimateFare(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/calculate")
    @Operation(summary = "Calculate final fare upon ride completion (Interservice endpoint)")
    public ResponseEntity<FinalFareCalculationResponse> calculateFinalFare(@Valid @RequestBody FinalFareCalculationRequest request) {
        FinalFareCalculationResponse response = fareService.calculateFinalFare(request);
        return ResponseEntity.ok(response);
    }
}
