package com.ridelink.driver_service.dto;

import com.ridelink.driver_service.model.DriverStatus;
import jakarta.validation.constraints.NotNull;

public class UpdateStatusRequest {

    @NotNull(message = "Status is required (AVAILABLE, BUSY, OFFLINE)")
    private DriverStatus status;

    public UpdateStatusRequest() {}

    public UpdateStatusRequest(DriverStatus status) {
        this.status = status;
    }

    public DriverStatus getStatus() {
        return status;
    }

    public void setStatus(DriverStatus status) {
        this.status = status;
    }
}
