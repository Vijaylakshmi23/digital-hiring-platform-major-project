package com.digitalhiring.dto;

import com.digitalhiring.entity.DisputeResolutionOutcome;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class DisputeResolutionRequest {

    @NotNull(message = "Resolution outcome is required")
    private DisputeResolutionOutcome outcome;

    @NotBlank(message = "Resolution notes are required")
    @Size(max = 1000, message = "Resolution notes cannot exceed 1000 characters")
    private String notes;

    public DisputeResolutionRequest() {
    }

    public DisputeResolutionOutcome getOutcome() {
        return outcome;
    }

    public void setOutcome(DisputeResolutionOutcome outcome) {
        this.outcome = outcome;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
