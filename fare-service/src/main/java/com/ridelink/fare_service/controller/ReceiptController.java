package com.ridelink.fare_service.controller;

import com.ridelink.fare_service.dto.ReceiptResponse;
import com.ridelink.fare_service.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/receipts")
@Tag(name = "Receipt Controller", description = "Endpoints for retrieving official payment receipts")
public class ReceiptController {

    private final PaymentService paymentService;

    public ReceiptController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/{receiptNumber}")
    @Operation(summary = "Get receipt by unique receipt number", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ReceiptResponse> getReceiptByNumber(@PathVariable String receiptNumber) {
        ReceiptResponse response = paymentService.getReceiptByNumber(receiptNumber);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/ride/{rideId}")
    @Operation(summary = "Get receipt for a given ride ID", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ReceiptResponse> getReceiptByRideId(@PathVariable Long rideId) {
        ReceiptResponse response = paymentService.getReceiptByRideId(rideId);
        return ResponseEntity.ok(response);
    }
}
