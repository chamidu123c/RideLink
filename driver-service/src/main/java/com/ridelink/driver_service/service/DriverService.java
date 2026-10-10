package com.ridelink.driver_service.service;

import com.ridelink.driver_service.dto.*;
import com.ridelink.driver_service.exception.BadRequestException;
import com.ridelink.driver_service.exception.ResourceNotFoundException;
import com.ridelink.driver_service.model.DriverProfile;
import com.ridelink.driver_service.model.DriverStatus;
import com.ridelink.driver_service.model.Vehicle;
import com.ridelink.driver_service.repository.DriverProfileRepository;
import com.ridelink.driver_service.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DriverService {

    private final DriverProfileRepository driverRepository;
    private final VehicleRepository vehicleRepository;

    public DriverService(DriverProfileRepository driverRepository, VehicleRepository vehicleRepository) {
        this.driverRepository = driverRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @Transactional
    public DriverResponse registerDriver(DriverRegistrationRequest request) {
        if (driverRepository.existsByAccountId(request.getAccountId())) {
            throw new BadRequestException("Driver profile already exists for account ID: " + request.getAccountId());
        }
        if (driverRepository.existsByLicenseNumber(request.getLicenseNumber())) {
            throw new BadRequestException("License number already registered: " + request.getLicenseNumber());
        }
        if (vehicleRepository.existsByLicensePlate(request.getVehicle().getLicensePlate())) {
            throw new BadRequestException("License plate already registered: " + request.getVehicle().getLicensePlate());
        }

        DriverProfile profile = new DriverProfile();
        profile.setAccountId(request.getAccountId());
        profile.setFullName(request.getFullName());
        profile.setLicenseNumber(request.getLicenseNumber());
        profile.setPhoneNumber(request.getPhoneNumber());
        profile.setStatus(DriverStatus.AVAILABLE);
        profile.setCurrentLatitude(request.getCurrentLatitude() != null ? request.getCurrentLatitude() : 6.9271); // Default Colombo lat
        profile.setCurrentLongitude(request.getCurrentLongitude() != null ? request.getCurrentLongitude() : 79.8612); // Default Colombo lng
        profile.setServiceCity(request.getServiceCity());

        Vehicle vehicle = new Vehicle();
        vehicle.setMake(request.getVehicle().getMake());
        vehicle.setModel(request.getVehicle().getModel());
        vehicle.setLicensePlate(request.getVehicle().getLicensePlate());
        vehicle.setColor(request.getVehicle().getColor());
        vehicle.setVehicleType(request.getVehicle().getVehicleType());
        vehicle.setCapacity(request.getVehicle().getCapacity());

        profile.setVehicle(vehicle);

        DriverProfile saved = driverRepository.save(profile);
        return DriverResponse.fromEntity(saved);
    }

    public DriverResponse getDriverById(Long id) {
        DriverProfile profile = driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + id));
        return DriverResponse.fromEntity(profile);
    }

    public DriverResponse getDriverByAccountId(Long accountId) {
        DriverProfile profile = driverRepository.findByAccountId(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found for account ID: " + accountId));
        return DriverResponse.fromEntity(profile);
    }

    @Transactional
    public DriverResponse updateStatus(Long id, DriverStatus status) {
        DriverProfile profile = driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + id));
        profile.setStatus(status);
        DriverProfile updated = driverRepository.save(profile);
        return DriverResponse.fromEntity(updated);
    }

    @Transactional
    public DriverResponse updateLocation(Long id, Double latitude, Double longitude, String serviceCity) {
        DriverProfile profile = driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + id));
        profile.setCurrentLatitude(latitude);
        profile.setCurrentLongitude(longitude);
        if (serviceCity != null && !serviceCity.isBlank()) {
            profile.setServiceCity(serviceCity);
        }
        DriverProfile updated = driverRepository.save(profile);
        return DriverResponse.fromEntity(updated);
    }

    public List<DriverResponse> getAvailableDrivers(String serviceCity) {
        List<DriverProfile> drivers;
        if (serviceCity != null && !serviceCity.isBlank()) {
            drivers = driverRepository.findByStatusAndServiceCityIgnoreCase(DriverStatus.AVAILABLE, serviceCity);
        } else {
            drivers = driverRepository.findByStatus(DriverStatus.AVAILABLE);
        }
        return drivers.stream().map(DriverResponse::fromEntity).collect(Collectors.toList());
    }

    @Transactional
    public DriverResponse assignDriver(Long driverId) {
        DriverProfile profile = driverRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + driverId));

        if (profile.getStatus() != DriverStatus.AVAILABLE) {
            throw new BadRequestException("Driver " + driverId + " is currently " + profile.getStatus() + " and cannot be assigned");
        }

        profile.setStatus(DriverStatus.BUSY);
        DriverProfile saved = driverRepository.save(profile);
        return DriverResponse.fromEntity(saved);
    }

    @Transactional
    public DriverResponse releaseDriver(Long driverId) {
        DriverProfile profile = driverRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + driverId));

        profile.setStatus(DriverStatus.AVAILABLE);
        DriverProfile saved = driverRepository.save(profile);
        return DriverResponse.fromEntity(saved);
    }
}
