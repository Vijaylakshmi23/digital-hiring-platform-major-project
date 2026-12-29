package com.digitalhiring.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class BookingCancellationRequest {

    @NotBlank(message = "Cancellation reason is required")
    @Size(max = 1000, message = "Cancellation reason cannot exceed 1000 characters")
    private String reason;

    public BookingCancellationRequest() {
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
