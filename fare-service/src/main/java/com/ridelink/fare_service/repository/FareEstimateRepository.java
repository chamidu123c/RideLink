package com.ridelink.fare_service.repository;

import com.ridelink.fare_service.model.FareEstimate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FareEstimateRepository extends JpaRepository<FareEstimate, Long> {
}
