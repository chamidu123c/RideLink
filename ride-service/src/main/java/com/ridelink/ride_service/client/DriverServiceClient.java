package com.ridelink.ride_service.client;

import com.ridelink.ride_service.dto.interservice.DriverInfoResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;

@Component
public class DriverServiceClient {

    private static final Logger log = LoggerFactory.getLogger(DriverServiceClient.class);

    private final RestTemplate restTemplate;

    @Value("${services.driver.url:http://localhost:8082}")
    private String driverServiceUrl;

    public DriverServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public List<DriverInfoResponse> getAvailableDrivers(String serviceCity) {
        try {
            String url = driverServiceUrl + "/api/drivers/available";
            if (serviceCity != null && !serviceCity.isBlank()) {
                url += "?serviceCity=" + serviceCity;
            }
            ResponseEntity<List<DriverInfoResponse>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<DriverInfoResponse>>() {}
            );
            return response.getBody() != null ? response.getBody() : Collections.emptyList();
        } catch (Exception e) {
            log.warn("Failed to fetch available drivers from Driver Service: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    public DriverInfoResponse assignDriver(Long driverId) {
        try {
            String url = driverServiceUrl + "/api/drivers/" + driverId + "/assign";
            return restTemplate.postForObject(url, null, DriverInfoResponse.class);
        } catch (Exception e) {
            log.error("Failed to assign driver {} via Driver Service: {}", driverId, e.getMessage());
            return null;
        }
    }

    public void releaseDriver(Long driverId) {
        try {
            String url = driverServiceUrl + "/api/drivers/" + driverId + "/release";
            restTemplate.postForObject(url, null, Void.class);
            log.info("Successfully released driver {}", driverId);
        } catch (Exception e) {
            log.warn("Failed to release driver {} via Driver Service: {}", driverId, e.getMessage());
        }
    }
}
