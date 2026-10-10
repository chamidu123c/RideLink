package com.ridelink.fare_service.service;

import com.ridelink.fare_service.dto.*;
import com.ridelink.fare_service.model.FareEstimate;
import com.ridelink.fare_service.repository.FareEstimateRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class FareCalculationService {

    public static final BigDecimal BASE_FARE = new BigDecimal("200.00");
    public static final BigDecimal PER_KM_RATE = new BigDecimal("80.00");
    public static final BigDecimal PER_MINUTE_RATE = new BigDecimal("10.00");

    private final FareEstimateRepository fareEstimateRepository;

    public FareCalculationService(FareEstimateRepository fareEstimateRepository) {
        this.fareEstimateRepository = fareEstimateRepository;
    }

    @Transactional
    public FareEstimateResponse estimateFare(FareEstimateRequest request) {
        double surge = (request.getSurgeMultiplier() != null && request.getSurgeMultiplier() > 0)
                ? request.getSurgeMultiplier() : 1.0;

        BigDecimal distanceAmount = PER_KM_RATE.multiply(BigDecimal.valueOf(request.getDistanceKm()));
        BigDecimal subTotal = BASE_FARE.add(distanceAmount);
        BigDecimal total = subTotal.multiply(BigDecimal.valueOf(surge)).setScale(2, RoundingMode.HALF_UP);

        FareEstimate estimate = new FareEstimate();
        estimate.setPickupLocation(request.getPickupLocation());
        estimate.setDropoffLocation(request.getDropoffLocation());
        estimate.setDistanceKm(request.getDistanceKm());
        estimate.setBaseFare(BASE_FARE);
        estimate.setPerKmRate(PER_KM_RATE);
        estimate.setSurgeMultiplier(surge);
        estimate.setEstimatedFare(total);

        fareEstimateRepository.save(estimate);

        return new FareEstimateResponse(
                request.getPickupLocation(),
                request.getDropoffLocation(),
                request.getDistanceKm(),
                BASE_FARE,
                PER_KM_RATE,
                surge,
                total
        );
    }

    public FinalFareCalculationResponse calculateFinalFare(FinalFareCalculationRequest request) {
        double surge = (request.getSurgeMultiplier() != null && request.getSurgeMultiplier() > 0)
                ? request.getSurgeMultiplier() : 1.0;

        BigDecimal distanceFare = PER_KM_RATE.multiply(BigDecimal.valueOf(request.getDistanceKm()))
                .setScale(2, RoundingMode.HALF_UP);

        int duration = request.getDurationMinutes() != null ? request.getDurationMinutes() : 0;
        BigDecimal timeFare = PER_MINUTE_RATE.multiply(BigDecimal.valueOf(duration))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal subTotal = BASE_FARE.add(distanceFare).add(timeFare);
        BigDecimal finalFare = subTotal.multiply(BigDecimal.valueOf(surge))
                .setScale(2, RoundingMode.HALF_UP);

        FinalFareCalculationResponse response = new FinalFareCalculationResponse();
        response.setRideId(request.getRideId());
        response.setDistanceKm(request.getDistanceKm());
        response.setDurationMinutes(duration);
        response.setBaseFare(BASE_FARE);
        response.setDistanceFare(distanceFare);
        response.setTimeFare(timeFare);
        response.setSurgeMultiplier(surge);
        response.setFinalFare(finalFare);

        return response;
    }
}
