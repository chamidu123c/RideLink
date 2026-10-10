package com.ridelink.fare_service.service;

import com.ridelink.fare_service.dto.PaymentRequest;
import com.ridelink.fare_service.dto.PaymentResponse;
import com.ridelink.fare_service.exception.BadRequestException;
import com.ridelink.fare_service.exception.PaymentFailedException;
import com.ridelink.fare_service.model.Payment;
import com.ridelink.fare_service.model.PaymentMethod;
import com.ridelink.fare_service.model.PaymentStatus;
import com.ridelink.fare_service.model.Receipt;
import com.ridelink.fare_service.repository.PaymentRepository;
import com.ridelink.fare_service.repository.ReceiptRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private ReceiptRepository receiptRepository;

    @InjectMocks
    private PaymentService paymentService;

    private PaymentRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new PaymentRequest(
                1L, 100L, 200L, new BigDecimal("1200.00"),
                PaymentMethod.CARD, "4111222233334444"
        );
    }

    @Test
    void testProcessPayment_Success() {
        when(paymentRepository.findByRideId(1L)).thenReturn(Optional.empty());
        when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> {
            Payment p = i.getArgument(0);
            p.setId(10L);
            return p;
        });
        when(receiptRepository.save(any(Receipt.class))).thenAnswer(i -> {
            Receipt r = i.getArgument(0);
            r.setId(50L);
            return r;
        });

        PaymentResponse response = paymentService.processPayment(validRequest);

        assertNotNull(response);
        assertEquals(PaymentStatus.COMPLETED, response.getStatus());
        assertEquals(new BigDecimal("1200.00"), response.getAmount());
        assertNotNull(response.getReceiptNumber());
        assertTrue(response.getReceiptNumber().startsWith("REC-"));
        verify(receiptRepository, times(1)).save(any(Receipt.class));
    }

    @Test
    void testProcessPayment_FailedSimulation_ThrowsPaymentFailed() {
        // Card ending in 0000 simulates decline
        PaymentRequest declinedRequest = new PaymentRequest(
                1L, 100L, 200L, new BigDecimal("1200.00"),
                PaymentMethod.CARD, "4111222233330000"
        );

        when(paymentRepository.findByRideId(1L)).thenReturn(Optional.empty());

        assertThrows(PaymentFailedException.class, () -> paymentService.processPayment(declinedRequest));
        verify(paymentRepository, times(1)).save(any(Payment.class));
        verify(receiptRepository, never()).save(any(Receipt.class));
    }

    @Test
    void testProcessPayment_AlreadyPaid_ThrowsBadRequest() {
        Payment existingPayment = new Payment();
        existingPayment.setStatus(PaymentStatus.COMPLETED);
        when(paymentRepository.findByRideId(1L)).thenReturn(Optional.of(existingPayment));

        assertThrows(BadRequestException.class, () -> paymentService.processPayment(validRequest));
    }
}
