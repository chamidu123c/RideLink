package com.ridelink.fare_service.dto;

import com.ridelink.fare_service.model.Receipt;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ReceiptResponse {

    private Long id;
    private String receiptNumber;
    private Long paymentId;
    private Long rideId;
    private Long passengerId;
    private Long driverId;
    private BigDecimal totalAmount;
    private Double distanceKm;
    private LocalDateTime issuedAt;
    private String currency = "LKR";

    public ReceiptResponse() {}

    public static ReceiptResponse fromEntity(Receipt receipt) {
        ReceiptResponse response = new ReceiptResponse();
        response.setId(receipt.getId());
        response.setReceiptNumber(receipt.getReceiptNumber());
        response.setPaymentId(receipt.getPaymentId());
        response.setRideId(receipt.getRideId());
        response.setPassengerId(receipt.getPassengerId());
        response.setDriverId(receipt.getDriverId());
        response.setTotalAmount(receipt.getTotalAmount());
        response.setDistanceKm(receipt.getDistanceKm());
        response.setIssuedAt(receipt.getIssuedAt());
        response.setCurrency("LKR");
        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getReceiptNumber() {
        return receiptNumber;
    }

    public void setReceiptNumber(String receiptNumber) {
        this.receiptNumber = receiptNumber;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Long paymentId) {
        this.paymentId = paymentId;
    }

    public Long getRideId() {
        return rideId;
    }

    public void setRideId(Long rideId) {
        this.rideId = rideId;
    }

    public Long getPassengerId() {
        return passengerId;
    }

    public void setPassengerId(Long passengerId) {
        this.passengerId = passengerId;
    }

    public Long getDriverId() {
        return driverId;
    }

    public void setDriverId(Long driverId) {
        this.driverId = driverId;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(Double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(LocalDateTime issuedAt) {
        this.issuedAt = issuedAt;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}
