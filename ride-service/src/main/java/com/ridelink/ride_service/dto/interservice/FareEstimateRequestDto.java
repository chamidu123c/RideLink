package com.ridelink.ride_service.dto.interservice;

public class FareEstimateRequestDto {
    private String pickupLocation;
    private String dropoffLocation;
    private Double distanceKm;
    private Double surgeMultiplier;

    public FareEstimateRequestDto() {}

    public FareEstimateRequestDto(String pickupLocation, String dropoffLocation, Double distanceKm, Double surgeMultiplier) {
        this.pickupLocation = pickupLocation;
        this.dropoffLocation = dropoffLocation;
        this.distanceKm = distanceKm;
        this.surgeMultiplier = surgeMultiplier;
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

    public Double getSurgeMultiplier() {
        return surgeMultiplier;
    }

    public void setSurgeMultiplier(Double surgeMultiplier) {
        this.surgeMultiplier = surgeMultiplier;
    }
}
