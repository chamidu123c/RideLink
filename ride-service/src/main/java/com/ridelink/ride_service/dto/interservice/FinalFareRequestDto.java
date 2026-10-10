package com.ridelink.ride_service.dto.interservice;

public class FinalFareRequestDto {
    private Long rideId;
    private Double distanceKm;
    private Integer durationMinutes;
    private Double surgeMultiplier;

    public FinalFareRequestDto() {}

    public FinalFareRequestDto(Long rideId, Double distanceKm, Integer durationMinutes, Double surgeMultiplier) {
        this.rideId = rideId;
        this.distanceKm = distanceKm;
        this.durationMinutes = durationMinutes;
        this.surgeMultiplier = surgeMultiplier;
    }

    public Long getRideId() {
        return rideId;
    }

    public void setRideId(Long rideId) {
        this.rideId = rideId;
    }

    public Double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(Double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public Double getSurgeMultiplier() {
        return surgeMultiplier;
    }

    public void setSurgeMultiplier(Double surgeMultiplier) {
        this.surgeMultiplier = surgeMultiplier;
    }
}
