package com.ridelink.ride_service.service;

import com.ridelink.ride_service.client.DriverServiceClient;
import com.ridelink.ride_service.client.FareServiceClient;
import com.ridelink.ride_service.dto.CancelRideRequest;
import com.ridelink.ride_service.dto.CreateRideRequest;
import com.ridelink.ride_service.dto.RideResponse;
import com.ridelink.ride_service.dto.interservice.DriverInfoResponse;
import com.ridelink.ride_service.exception.InvalidStateTransitionException;
import com.ridelink.ride_service.exception.NoAvailableDriverException;
import com.ridelink.ride_service.exception.ResourceNotFoundException;
import com.ridelink.ride_service.model.Ride;
import com.ridelink.ride_service.model.RideStatus;
import com.ridelink.ride_service.repository.RideRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RideService {

    private final RideRepository rideRepository;
    private final DriverServiceClient driverServiceClient;
    private final FareServiceClient fareServiceClient;

    public RideService(RideRepository rideRepository,
                       DriverServiceClient driverServiceClient,
                       FareServiceClient fareServiceClient) {
        this.rideRepository = rideRepository;
        this.driverServiceClient = driverServiceClient;
        this.fareServiceClient = fareServiceClient;
    }

    @Transactional
    public RideResponse createRide(CreateRideRequest request) {
        // Step 1: Interservice call to Fare Service for upfront fare estimation
        BigDecimal estimatedFare = fareServiceClient.estimateFare(
                request.getPickupLocation(),
                request.getDropoffLocation(),
                request.getEstimatedDistanceKm(),
                1.0
        );

        // Step 2: Interservice call to Driver Service to query available drivers
        List<DriverInfoResponse> availableDrivers = driverServiceClient.getAvailableDrivers(request.getServiceCity());
        if (availableDrivers == null || availableDrivers.isEmpty()) {
            throw new NoAvailableDriverException("No available drivers found in service city: " + request.getServiceCity());
        }

        // Step 3: Match and atomically assign first eligible driver
        DriverInfoResponse selectedDriver = availableDrivers.get(0);
        DriverInfoResponse assigned = driverServiceClient.assignDriver(selectedDriver.getId());
        Long assignedDriverId = (assigned != null) ? assigned.getId() : selectedDriver.getId();

        // Step 4: Persist ride entity
        Ride ride = new Ride();
        ride.setPassengerId(request.getPassengerId());
        ride.setDriverId(assignedDriverId);
        ride.setPickupLocation(request.getPickupLocation());
        ride.setDropoffLocation(request.getDropoffLocation());
        ride.setPickupLat(request.getPickupLat());
        ride.setPickupLng(request.getPickupLng());
        ride.setDropoffLat(request.getDropoffLat());
        ride.setDropoffLng(request.getDropoffLng());
        ride.setEstimatedDistanceKm(request.getEstimatedDistanceKm());
        ride.setServiceCity(request.getServiceCity());
        ride.setEstimatedFare(estimatedFare);
        ride.setStatus(RideStatus.MATCHED);
        ride.setMatchedAt(LocalDateTime.now());

        Ride savedRide = rideRepository.save(ride);
        return RideResponse.fromEntity(savedRide);
    }

    @Transactional
    public RideResponse updateStatus(Long rideId, RideStatus newStatus) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found with id: " + rideId));

        validateStateTransition(ride.getStatus(), newStatus);

        ride.setStatus(newStatus);

        if (newStatus == RideStatus.IN_PROGRESS) {
            ride.setStartedAt(LocalDateTime.now());
        } else if (newStatus == RideStatus.COMPLETED) {
            ride.setCompletedAt(LocalDateTime.now());

            int durationMinutes = 15;
            if (ride.getStartedAt() != null) {
                durationMinutes = (int) Math.max(1, Duration.between(ride.getStartedAt(), ride.getCompletedAt()).toMinutes());
            }

            // Interservice interaction: Calculate final fare via Fare Service
            BigDecimal finalFare = fareServiceClient.calculateFinalFare(
                    ride.getId(),
                    ride.getEstimatedDistanceKm(),
                    durationMinutes,
                    1.0
            );
            ride.setFinalFare(finalFare);

            // Interservice interaction: Release driver in Driver Service
            if (ride.getDriverId() != null) {
                driverServiceClient.releaseDriver(ride.getDriverId());
            }
        }

        Ride updated = rideRepository.save(ride);
        return RideResponse.fromEntity(updated);
    }

    @Transactional
    public RideResponse cancelRide(Long rideId, CancelRideRequest request) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found with id: " + rideId));

        if (ride.getStatus() == RideStatus.COMPLETED) {
            throw new InvalidStateTransitionException("Cannot cancel a ride that has already been COMPLETED");
        }
        if (ride.getStatus() == RideStatus.CANCELLED) {
            throw new InvalidStateTransitionException("Ride is already CANCELLED");
        }

        ride.setStatus(RideStatus.CANCELLED);
        ride.setCancelledAt(LocalDateTime.now());
        ride.setCancellationReason(request.getReason());

        // Release driver if assigned
        if (ride.getDriverId() != null) {
            driverServiceClient.releaseDriver(ride.getDriverId());
        }

        Ride updated = rideRepository.save(ride);
        return RideResponse.fromEntity(updated);
    }

    public RideResponse getRideById(Long id) {
        Ride ride = rideRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found with id: " + id));
        return RideResponse.fromEntity(ride);
    }

    public List<RideResponse> getRidesByPassengerId(Long passengerId) {
        return rideRepository.findByPassengerId(passengerId).stream()
                .map(RideResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public List<RideResponse> getRidesByDriverId(Long driverId) {
        return rideRepository.findByDriverId(driverId).stream()
                .map(RideResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public List<RideResponse> getAllRides() {
        return rideRepository.findAll().stream()
                .map(RideResponse::fromEntity)
                .collect(Collectors.toList());
    }

    private void validateStateTransition(RideStatus current, RideStatus target) {
        if (current == target) {
            return;
        }

        boolean valid = switch (current) {
            case REQUESTED -> target == RideStatus.MATCHED || target == RideStatus.CANCELLED;
            case MATCHED -> target == RideStatus.DRIVER_ARRIVED || target == RideStatus.CANCELLED;
            case DRIVER_ARRIVED -> target == RideStatus.IN_PROGRESS || target == RideStatus.CANCELLED;
            case IN_PROGRESS -> target == RideStatus.COMPLETED;
            case COMPLETED, CANCELLED -> false;
        };

        if (!valid) {
            throw new InvalidStateTransitionException(
                    "Invalid state transition from " + current + " to " + target
            );
        }
    }
}
