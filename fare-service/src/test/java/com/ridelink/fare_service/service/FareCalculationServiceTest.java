package com.ridelink.fare_service.service;

import com.ridelink.fare_service.dto.FareEstimateRequest;
import com.ridelink.fare_service.dto.FareEstimateResponse;
import com.ridelink.fare_service.dto.FinalFareCalculationRequest;
import com.ridelink.fare_service.dto.FinalFareCalculationResponse;
import com.ridelink.fare_service.model.FareEstimate;
import com.ridelink.fare_service.repository.FareEstimateRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FareCalculationServiceTest {

    @Mock
    private FareEstimateRepository fareEstimateRepository;

    @InjectMocks
    private FareCalculationService fareCalculationService;

    @Test
    void testEstimateFare_StandardRate() {
        // Distance = 10km, surge = 1.0 -> (200 + 10 * 80) * 1.0 = 1000.00
        FareEstimateRequest request = new FareEstimateRequest("Colombo Fort", "Mount Lavinia", 10.0, 1.0);
        when(fareEstimateRepository.save(any(FareEstimate.class))).thenAnswer(i -> i.getArgument(0));

        FareEstimateResponse response = fareCalculationService.estimateFare(request);

        assertNotNull(response);
        assertEquals(new BigDecimal("1000.00"), response.getEstimatedFare());
        verify(fareEstimateRepository, times(1)).save(any(FareEstimate.class));
    }

    @Test
    void testEstimateFare_WithSurge() {
        // Distance = 5km, surge = 1.5 -> (200 + 5 * 80) * 1.5 = 600 * 1.5 = 900.00
        FareEstimateRequest request = new FareEstimateRequest("Bambalapitiya", "Nugegoda", 5.0, 1.5);
        when(fareEstimateRepository.save(any(FareEstimate.class))).thenAnswer(i -> i.getArgument(0));

        FareEstimateResponse response = fareCalculationService.estimateFare(request);

        assertNotNull(response);
        assertEquals(new BigDecimal("900.00"), response.getEstimatedFare());
    }

    @Test
    void testCalculateFinalFare() {
        // Base = 200, Distance 10km * 80 = 800, Duration 20 mins * 10 = 200, Surge = 1.0 -> 1200.00
        FinalFareCalculationRequest request = new FinalFareCalculationRequest(1L, 10.0, 20, 1.0);

        FinalFareCalculationResponse response = fareCalculationService.calculateFinalFare(request);

        assertNotNull(response);
        assertEquals(1L, response.getRideId());
        assertEquals(new BigDecimal("1200.00"), response.getFinalFare());
    }
}
