package com.ridelink.driver_service.dto;

import jakarta.validation.constraints.NotNull;

public class UpdateLocationRequest {

    @NotNull(message = "Latitude is required")
    private Double latitude;

    @NotNull(message = "Longitude is required")
    private Double longitude;

    private String serviceCity;

    public UpdateLocationRequest() {}

    public UpdateLocationRequest(Double latitude, Double longitude, String serviceCity) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.serviceCity = serviceCity;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getServiceCity() {
        return serviceCity;
    }

    public void setServiceCity(String serviceCity) {
        this.serviceCity = serviceCity;
    }
}
