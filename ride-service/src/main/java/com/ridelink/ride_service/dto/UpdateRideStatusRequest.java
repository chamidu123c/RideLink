package com.ridelink.ride_service.dto;

import com.ridelink.ride_service.model.RideStatus;
import jakarta.validation.constraints.NotNull;

public class UpdateRideStatusRequest {

    @NotNull(message = "Status is required")
    private RideStatus status;

    public UpdateRideStatusRequest() {}

    public UpdateRideStatusRequest(RideStatus status) {
        this.status = status;
    }

    public RideStatus getStatus() {
        return status;
    }

    public void setStatus(RideStatus status) {
        this.status = status;
    }
}
