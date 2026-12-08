package com.campus.placement.dto;

import jakarta.validation.constraints.NotNull;

public class ApplyDriveRequest {

    @NotNull(message = "Drive ID is required")
    private Long driveId;

    public Long getDriveId() {
        return driveId;
    }

    public void setDriveId(Long driveId) {
        this.driveId = driveId;
    }
}
