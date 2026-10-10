package com.ridelink.fare_service.dto;

import java.math.BigDecimal;

public class FareEstimateResponse {

    private String pickupLocation;
    private String dropoffLocation;
    private Double distanceKm;
    private BigDecimal baseFare;
    private BigDecimal perKmRate;
    private Double surgeMultiplier;
    private BigDecimal estimatedFare;
    private String currency = "LKR";

    public FareEstimateResponse() {}

    public FareEstimateResponse(String pickupLocation, String dropoffLocation, Double distanceKm,
                                BigDecimal baseFare, BigDecimal perKmRate, Double surgeMultiplier,
                                BigDecimal estimatedFare) {
        this.pickupLocation = pickupLocation;
        this.dropoffLocation = dropoffLocation;
        this.distanceKm = distanceKm;
        this.baseFare = baseFare;
        this.perKmRate = perKmRate;
        this.surgeMultiplier = surgeMultiplier;
        this.estimatedFare = estimatedFare;
        this.currency = "LKR";
    }

    public String getPickupLocation() {
        return pickupLocation;
    }

    public void setPickupLocation(String pickupLocation) {
        this.pickupLocation = pickupLocation;
    }

    public String getDropoffLocation() {
        return dropoffLocation;
    }

    public void setDropoffLocation(String dropoffLocation) {
        this.dropoffLocation = dropoffLocation;
    }

    public Double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(Double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public BigDecimal getBaseFare() {
        return baseFare;
    }

    public void setBaseFare(BigDecimal baseFare) {
        this.baseFare = baseFare;
    }

    public BigDecimal getPerKmRate() {
        return perKmRate;
    }

    public void setPerKmRate(BigDecimal perKmRate) {
        this.perKmRate = perKmRate;
    }

    public Double getSurgeMultiplier() {
        return surgeMultiplier;
    }

    public void setSurgeMultiplier(Double surgeMultiplier) {
        this.surgeMultiplier = surgeMultiplier;
    }

    public BigDecimal getEstimatedFare() {
        return estimatedFare;
    }

    public void setEstimatedFare(BigDecimal estimatedFare) {
        this.estimatedFare = estimatedFare;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}
