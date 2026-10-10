package com.ridelink.driver_service.dto;

import com.ridelink.driver_service.model.DriverProfile;
import com.ridelink.driver_service.model.DriverStatus;

import java.time.LocalDateTime;

public class DriverResponse {

    private Long id;
    private Long accountId;
    private String fullName;
    private String licenseNumber;
    private String phoneNumber;
    private DriverStatus status;
    private Double currentLatitude;
    private Double currentLongitude;
    private String serviceCity;
    private VehicleDto vehicle;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public DriverResponse() {}

    public static DriverResponse fromEntity(DriverProfile profile) {
        DriverResponse response = new DriverResponse();
        response.setId(profile.getId());
        response.setAccountId(profile.getAccountId());
        response.setFullName(profile.getFullName());
        response.setLicenseNumber(profile.getLicenseNumber());
        response.setPhoneNumber(profile.getPhoneNumber());
        response.setStatus(profile.getStatus());
        response.setCurrentLatitude(profile.getCurrentLatitude());
        response.setCurrentLongitude(profile.getCurrentLongitude());
        response.setServiceCity(profile.getServiceCity());
        response.setVehicle(VehicleDto.fromEntity(profile.getVehicle()));
        response.setCreatedAt(profile.getCreatedAt());
        response.setUpdatedAt(profile.getUpdatedAt());
        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public DriverStatus getStatus() {
        return status;
    }

    public void setStatus(DriverStatus status) {
        this.status = status;
    }

    public Double getCurrentLatitude() {
        return currentLatitude;
    }

    public void setCurrentLatitude(Double currentLatitude) {
        this.currentLatitude = currentLatitude;
    }

    public Double getCurrentLongitude() {
        return currentLongitude;
    }

    public void setCurrentLongitude(Double currentLongitude) {
        this.currentLongitude = currentLongitude;
    }

    public String getServiceCity() {
        return serviceCity;
    }

    public void setServiceCity(String serviceCity) {
        this.serviceCity = serviceCity;
    }

    public VehicleDto getVehicle() {
        return vehicle;
    }

    public void setVehicle(VehicleDto vehicle) {
        this.vehicle = vehicle;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
