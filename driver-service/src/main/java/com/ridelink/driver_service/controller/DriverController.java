package com.ridelink.driver_service.controller;

import com.ridelink.driver_service.dto.*;
import com.ridelink.driver_service.service.DriverService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drivers")
@Tag(name = "Driver Management Controller", description = "Endpoints for driver onboarding, vehicles, availability, and location")
public class DriverController {

    private final DriverService driverService;

    public DriverController(DriverService driverService) {
        this.driverService = driverService;
    }

    @PostMapping
    @Operation(summary = "Register new driver profile and vehicle details", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<DriverResponse> registerDriver(@Valid @RequestBody DriverRegistrationRequest request) {
        DriverResponse response = driverService.registerDriver(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{driverId}")
    @Operation(summary = "Get driver profile by driver ID", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<DriverResponse> getDriverById(@PathVariable Long driverId) {
        DriverResponse response = driverService.getDriverById(driverId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/account/{accountId}")
    @Operation(summary = "Get driver profile by user Account ID", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<DriverResponse> getDriverByAccountId(@PathVariable Long accountId) {
        DriverResponse response = driverService.getDriverByAccountId(accountId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{driverId}/status")
    @Operation(summary = "Update driver availability status (AVAILABLE, BUSY, OFFLINE)", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<DriverResponse> updateStatus(
            @PathVariable Long driverId,
            @Valid @RequestBody UpdateStatusRequest request) {
        DriverResponse response = driverService.updateStatus(driverId, request.getStatus());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{driverId}/location")
    @Operation(summary = "Update simulated GPS coordinates and service city", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<DriverResponse> updateLocation(
            @PathVariable Long driverId,
            @Valid @RequestBody UpdateLocationRequest request) {
        DriverResponse response = driverService.updateLocation(driverId, request.getLatitude(), request.getLongitude(), request.getServiceCity());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/available")
    @Operation(summary = "List currently available drivers, optionally filtered by service city")
    public ResponseEntity<List<DriverResponse>> getAvailableDrivers(
            @RequestParam(required = false) String serviceCity) {
        List<DriverResponse> drivers = driverService.getAvailableDrivers(serviceCity);
        return ResponseEntity.ok(drivers);
    }

    @PostMapping("/{driverId}/assign")
    @Operation(summary = "Interservice Endpoint: Atomically assign driver to ride (sets status to BUSY)")
    public ResponseEntity<DriverResponse> assignDriver(@PathVariable Long driverId) {
        DriverResponse response = driverService.assignDriver(driverId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{driverId}/release")
    @Operation(summary = "Interservice Endpoint: Release driver back to AVAILABLE upon ride completion or cancellation")
    public ResponseEntity<DriverResponse> releaseDriver(@PathVariable Long driverId) {
        DriverResponse response = driverService.releaseDriver(driverId);
        return ResponseEntity.ok(response);
    }
}
