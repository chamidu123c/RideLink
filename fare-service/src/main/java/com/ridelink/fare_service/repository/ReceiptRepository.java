package com.ridelink.fare_service.repository;

import com.ridelink.fare_service.model.Receipt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReceiptRepository extends JpaRepository<Receipt, Long> {
    Optional<Receipt> findByReceiptNumber(String receiptNumber);
    Optional<Receipt> findByRideId(Long rideId);
    Optional<Receipt> findByPaymentId(Long paymentId);
}
