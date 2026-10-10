package com.ridelink.fare_service.service;

import com.ridelink.fare_service.dto.PaymentRequest;
import com.ridelink.fare_service.dto.PaymentResponse;
import com.ridelink.fare_service.dto.ReceiptResponse;
import com.ridelink.fare_service.exception.BadRequestException;
import com.ridelink.fare_service.exception.PaymentFailedException;
import com.ridelink.fare_service.exception.ResourceNotFoundException;
import com.ridelink.fare_service.model.Payment;
import com.ridelink.fare_service.model.PaymentMethod;
import com.ridelink.fare_service.model.PaymentStatus;
import com.ridelink.fare_service.model.Receipt;
import com.ridelink.fare_service.repository.PaymentRepository;
import com.ridelink.fare_service.repository.ReceiptRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final ReceiptRepository receiptRepository;

    public PaymentService(PaymentRepository paymentRepository, ReceiptRepository receiptRepository) {
        this.paymentRepository = paymentRepository;
        this.receiptRepository = receiptRepository;
    }

    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        // Verify if payment already completed for this ride
        Optional<Payment> existing = paymentRepository.findByRideId(request.getRideId());
        if (existing.isPresent() && existing.get().getStatus() == PaymentStatus.COMPLETED) {
            throw new BadRequestException("Ride " + request.getRideId() + " has already been paid for.");
        }

        Payment payment = existing.orElseGet(Payment::new);
        payment.setRideId(request.getRideId());
        payment.setPassengerId(request.getPassengerId());
        payment.setDriverId(request.getDriverId());
        payment.setAmount(request.getAmount());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setTransactionId(UUID.randomUUID().toString());

        // Negative scenario simulation: Card numbers ending with "0000" trigger declined card simulation
        if (request.getPaymentMethod() == PaymentMethod.CARD && 
                request.getCardNumber() != null && 
                request.getCardNumber().endsWith("0000")) {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason("Card declined: Insufficient funds or invalid card details");
            paymentRepository.save(payment);
            throw new PaymentFailedException("Payment declined by payment gateway simulator (Card ending in 0000)");
        }

        // Happy path
        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setPaidAt(LocalDateTime.now());
        payment.setFailureReason(null);

        Payment savedPayment = paymentRepository.save(payment);

        // Generate official receipt
        Receipt receipt = new Receipt();
        receipt.setReceiptNumber("REC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        receipt.setPaymentId(savedPayment.getId());
        receipt.setRideId(savedPayment.getRideId());
        receipt.setPassengerId(savedPayment.getPassengerId());
        receipt.setDriverId(savedPayment.getDriverId());
        receipt.setTotalAmount(savedPayment.getAmount());
        receipt.setDistanceKm(5.0); // Recorded ride distance
        Receipt savedReceipt = receiptRepository.save(receipt);

        return PaymentResponse.fromEntity(savedPayment, savedReceipt.getReceiptNumber());
    }

    public PaymentResponse getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));
        String receiptNumber = receiptRepository.findByPaymentId(payment.getId())
                .map(Receipt::getReceiptNumber).orElse(null);
        return PaymentResponse.fromEntity(payment, receiptNumber);
    }

    public PaymentResponse getPaymentByRideId(Long rideId) {
        Payment payment = paymentRepository.findByRideId(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for ride id: " + rideId));
        String receiptNumber = receiptRepository.findByPaymentId(payment.getId())
                .map(Receipt::getReceiptNumber).orElse(null);
        return PaymentResponse.fromEntity(payment, receiptNumber);
    }

    public ReceiptResponse getReceiptByNumber(String receiptNumber) {
        Receipt receipt = receiptRepository.findByReceiptNumber(receiptNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Receipt not found: " + receiptNumber));
        return ReceiptResponse.fromEntity(receipt);
    }

    public ReceiptResponse getReceiptByRideId(Long rideId) {
        Receipt receipt = receiptRepository.findByRideId(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Receipt not found for ride id: " + rideId));
        return ReceiptResponse.fromEntity(receipt);
    }
}
