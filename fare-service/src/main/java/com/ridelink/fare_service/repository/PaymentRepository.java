package com.ridelink.fare_service.repository;

import com.ridelink.fare_service.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByRideId(Long rideId);
    Optional<Payment> findByTransactionId(String transactionId);
    List<Payment> findByPassengerId(Long passengerId);
    List<Payment> findByDriverId(Long driverId);
}
