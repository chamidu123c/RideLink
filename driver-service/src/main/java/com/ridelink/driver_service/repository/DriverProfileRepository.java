package com.ridelink.driver_service.repository;

import com.ridelink.driver_service.model.DriverProfile;
import com.ridelink.driver_service.model.DriverStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverProfileRepository extends JpaRepository<DriverProfile, Long> {
    Optional<DriverProfile> findByAccountId(Long accountId);
    Optional<DriverProfile> findByLicenseNumber(String licenseNumber);
    boolean existsByAccountId(Long accountId);
    boolean existsByLicenseNumber(String licenseNumber);
    List<DriverProfile> findByStatus(DriverStatus status);
    List<DriverProfile> findByStatusAndServiceCityIgnoreCase(DriverStatus status, String serviceCity);
}
