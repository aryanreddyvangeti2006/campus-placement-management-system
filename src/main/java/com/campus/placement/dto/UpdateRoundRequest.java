package com.campus.placement.dto;

import com.campus.placement.entity.enums.ApplicationRound;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class UpdateRoundRequest {

    @NotNull(message = "Target round is required")
    private ApplicationRound targetRound;

    @Size(max = 500, message = "Remarks cannot exceed 500 characters")
    private String remarks;

    public ApplicationRound getTargetRound() {
        return targetRound;
    }

    public void setTargetRound(ApplicationRound targetRound) {
        this.targetRound = targetRound;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
