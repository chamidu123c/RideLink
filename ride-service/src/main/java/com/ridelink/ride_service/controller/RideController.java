package com.ridelink.ride_service.controller;

import com.ridelink.ride_service.dto.CancelRideRequest;
import com.ridelink.ride_service.dto.CreateRideRequest;
import com.ridelink.ride_service.dto.RideResponse;
import com.ridelink.ride_service.dto.UpdateRideStatusRequest;
import com.ridelink.ride_service.service.RideService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rides")
@Tag(name = "Ride Management Controller", description = "Endpoints for booking, status transitions, driver assignment, and ride retrieval")
public class RideController {

    private final RideService rideService;

    public RideController(RideService rideService) {
        this.rideService = rideService;
    }

    @PostMapping
    @Operation(summary = "Request and book a new ride (triggers fare estimation and driver assignment)", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<RideResponse> createRide(@Valid @RequestBody CreateRideRequest request) {
        RideResponse response = rideService.createRide(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{rideId}")
    @Operation(summary = "Get ride details by ride ID", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<RideResponse> getRideById(@PathVariable Long rideId) {
        RideResponse response = rideService.getRideById(rideId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/passenger/{passengerId}")
    @Operation(summary = "Get ride history for a specific passenger ID", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<RideResponse>> getRidesByPassengerId(@PathVariable Long passengerId) {
        List<RideResponse> responses = rideService.getRidesByPassengerId(passengerId);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/driver/{driverId}")
    @Operation(summary = "Get ride history for a specific driver ID", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<RideResponse>> getRidesByDriverId(@PathVariable Long driverId) {
        List<RideResponse> responses = rideService.getRidesByDriverId(driverId);
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/{rideId}/status")
    @Operation(summary = "Update ride status lifecycle (DRIVER_ARRIVED, IN_PROGRESS, COMPLETED)", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<RideResponse> updateRideStatus(
            @PathVariable Long rideId,
            @Valid @RequestBody UpdateRideStatusRequest request) {
        RideResponse response = rideService.updateStatus(rideId, request.getStatus());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{rideId}/cancel")
    @Operation(summary = "Cancel an active ride request (releases assigned driver)", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<RideResponse> cancelRide(
            @PathVariable Long rideId,
            @Valid @RequestBody CancelRideRequest request) {
        RideResponse response = rideService.cancelRide(rideId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "List all rides in the system", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<RideResponse>> getAllRides() {
        List<RideResponse> rides = rideService.getAllRides();
        return ResponseEntity.ok(rides);
    }
}
