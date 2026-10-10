package com.ridelink.ride_service.service;

import com.ridelink.ride_service.client.DriverServiceClient;
import com.ridelink.ride_service.client.FareServiceClient;
import com.ridelink.ride_service.dto.CancelRideRequest;
import com.ridelink.ride_service.dto.CreateRideRequest;
import com.ridelink.ride_service.dto.RideResponse;
import com.ridelink.ride_service.dto.interservice.DriverInfoResponse;
import com.ridelink.ride_service.exception.InvalidStateTransitionException;
import com.ridelink.ride_service.exception.NoAvailableDriverException;
import com.ridelink.ride_service.model.Ride;
import com.ridelink.ride_service.model.RideStatus;
import com.ridelink.ride_service.repository.RideRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RideServiceTest {

    @Mock
    private RideRepository rideRepository;

    @Mock
    private DriverServiceClient driverServiceClient;

    @Mock
    private FareServiceClient fareServiceClient;

    @InjectMocks
    private RideService rideService;

    private CreateRideRequest rideRequest;
    private DriverInfoResponse mockDriver;
    private Ride sampleRide;

    @BeforeEach
    void setUp() {
        rideRequest = new CreateRideRequest(
                100L, "Colombo Fort", "Mount Lavinia",
                6.9344, 79.8428, 6.8400, 79.8712,
                12.5, "Colombo"
        );

        mockDriver = new DriverInfoResponse();
        mockDriver.setId(1L);
        mockDriver.setFullName("Sunil Silva");
        mockDriver.setServiceCity("Colombo");
        mockDriver.setStatus("AVAILABLE");

        sampleRide = new Ride();
        sampleRide.setId(10L);
        sampleRide.setPassengerId(100L);
        sampleRide.setDriverId(1L);
        sampleRide.setPickupLocation("Colombo Fort");
        sampleRide.setDropoffLocation("Mount Lavinia");
        sampleRide.setEstimatedDistanceKm(12.5);
        sampleRide.setServiceCity("Colombo");
        sampleRide.setEstimatedFare(new BigDecimal("1200.00"));
        sampleRide.setStatus(RideStatus.MATCHED);
        sampleRide.setRequestedAt(LocalDateTime.now().minusMinutes(20));
        sampleRide.setMatchedAt(LocalDateTime.now().minusMinutes(19));
    }

    @Test
    void testCreateRide_Success() {
        when(fareServiceClient.estimateFare(any(), any(), anyDouble(), anyDouble()))
                .thenReturn(new BigDecimal("1200.00"));
        when(driverServiceClient.getAvailableDrivers("Colombo"))
                .thenReturn(Collections.singletonList(mockDriver));
        when(driverServiceClient.assignDriver(1L)).thenReturn(mockDriver);
        when(rideRepository.save(any(Ride.class))).thenReturn(sampleRide);

        RideResponse response = rideService.createRide(rideRequest);

        assertNotNull(response);
        assertEquals(RideStatus.MATCHED, response.getStatus());
        assertEquals(1L, response.getDriverId());
        verify(driverServiceClient).assignDriver(1L);
        verify(rideRepository).save(any(Ride.class));
    }

    @Test
    void testCreateRide_NoDriversAvailable_NegativeScenario1() {
        when(fareServiceClient.estimateFare(any(), any(), anyDouble(), anyDouble()))
                .thenReturn(new BigDecimal("1200.00"));
        when(driverServiceClient.getAvailableDrivers("Colombo"))
                .thenReturn(Collections.emptyList());

        assertThrows(NoAvailableDriverException.class, () -> rideService.createRide(rideRequest));
        verify(driverServiceClient, never()).assignDriver(anyLong());
        verify(rideRepository, never()).save(any(Ride.class));
    }

    @Test
    void testUpdateStatus_ValidTransitionFlow() {
        // MATCHED -> DRIVER_ARRIVED
        when(rideRepository.findById(10L)).thenReturn(Optional.of(sampleRide));
        when(rideRepository.save(any(Ride.class))).thenAnswer(i -> i.getArgument(0));

        RideResponse arrived = rideService.updateStatus(10L, RideStatus.DRIVER_ARRIVED);
        assertEquals(RideStatus.DRIVER_ARRIVED, arrived.getStatus());

        // DRIVER_ARRIVED -> IN_PROGRESS
        RideResponse inProgress = rideService.updateStatus(10L, RideStatus.IN_PROGRESS);
        assertEquals(RideStatus.IN_PROGRESS, inProgress.getStatus());
        assertNotNull(sampleRide.getStartedAt());

        // IN_PROGRESS -> COMPLETED
        when(fareServiceClient.calculateFinalFare(eq(10L), eq(12.5), anyInt(), eq(1.0)))
                .thenReturn(new BigDecimal("1350.00"));

        RideResponse completed = rideService.updateStatus(10L, RideStatus.COMPLETED);
        assertEquals(RideStatus.COMPLETED, completed.getStatus());
        assertEquals(new BigDecimal("1350.00"), sampleRide.getFinalFare());
        verify(driverServiceClient).releaseDriver(1L);
    }

    @Test
    void testUpdateStatus_InvalidTransition_NegativeScenario2() {
        // Attempting to jump directly from MATCHED to COMPLETED is forbidden
        when(rideRepository.findById(10L)).thenReturn(Optional.of(sampleRide));

        assertThrows(InvalidStateTransitionException.class, () ->
                rideService.updateStatus(10L, RideStatus.COMPLETED));
    }

    @Test
    void testCancelRide_AlreadyCompleted_NegativeScenario2() {
        sampleRide.setStatus(RideStatus.COMPLETED);
        when(rideRepository.findById(10L)).thenReturn(Optional.of(sampleRide));

        CancelRideRequest cancelReq = new CancelRideRequest("Change of plans");
        assertThrows(InvalidStateTransitionException.class, () ->
                rideService.cancelRide(10L, cancelReq));
    }

    @Test
    void testCancelRide_Success() {
        when(rideRepository.findById(10L)).thenReturn(Optional.of(sampleRide));
        when(rideRepository.save(any(Ride.class))).thenAnswer(i -> i.getArgument(0));

        CancelRideRequest cancelReq = new CancelRideRequest("Passenger cancelled");
        RideResponse response = rideService.cancelRide(10L, cancelReq);

        assertNotNull(response);
        assertEquals(RideStatus.CANCELLED, response.getStatus());
        assertEquals("Passenger cancelled", sampleRide.getCancellationReason());
        verify(driverServiceClient).releaseDriver(1L);
    }
}
