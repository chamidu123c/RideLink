package com.ridelink.ride_service.client;

import com.ridelink.ride_service.dto.interservice.FareEstimateRequestDto;
import com.ridelink.ride_service.dto.interservice.FareEstimateResponseDto;
import com.ridelink.ride_service.dto.interservice.FinalFareRequestDto;
import com.ridelink.ride_service.dto.interservice.FinalFareResponseDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

@Component
public class FareServiceClient {

    private static final Logger log = LoggerFactory.getLogger(FareServiceClient.class);

    private final RestTemplate restTemplate;

    @Value("${services.fare.url:http://localhost:8084}")
    private String fareServiceUrl;

    public FareServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public BigDecimal estimateFare(String pickup, String dropoff, Double distanceKm, Double surge) {
        try {
            String url = fareServiceUrl + "/api/fares/estimate";
            FareEstimateRequestDto request = new FareEstimateRequestDto(pickup, dropoff, distanceKm, surge);
            FareEstimateResponseDto response = restTemplate.postForObject(url, request, FareEstimateResponseDto.class);
            if (response != null && response.getEstimatedFare() != null) {
                return response.getEstimatedFare();
            }
        } catch (Exception e) {
            log.warn("Fare Service estimate call failed, falling back to local calculation: {}", e.getMessage());
        }
        // Graceful fallback if Fare Service is temporarily unreachable
        BigDecimal base = new BigDecimal("200.00");
        BigDecimal perKm = new BigDecimal("80.00");
        return base.add(perKm.multiply(BigDecimal.valueOf(distanceKm)));
    }

    public BigDecimal calculateFinalFare(Long rideId, Double distanceKm, Integer durationMinutes, Double surge) {
        try {
            String url = fareServiceUrl + "/api/fares/calculate";
            FinalFareRequestDto request = new FinalFareRequestDto(rideId, distanceKm, durationMinutes, surge);
            FinalFareResponseDto response = restTemplate.postForObject(url, request, FinalFareResponseDto.class);
            if (response != null && response.getFinalFare() != null) {
                return response.getFinalFare();
            }
        } catch (Exception e) {
            log.warn("Fare Service calculate call failed, falling back to local calculation: {}", e.getMessage());
        }
        BigDecimal base = new BigDecimal("200.00");
        BigDecimal perKm = new BigDecimal("80.00");
        BigDecimal perMinute = new BigDecimal("10.00");
        int minutes = durationMinutes != null ? durationMinutes : 10;
        return base.add(perKm.multiply(BigDecimal.valueOf(distanceKm)))
                .add(perMinute.multiply(BigDecimal.valueOf(minutes)));
    }
}
