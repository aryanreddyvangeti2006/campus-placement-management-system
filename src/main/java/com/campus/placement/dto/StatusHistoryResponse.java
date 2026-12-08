package com.campus.placement.dto;

import com.campus.placement.entity.enums.ApplicationRound;
import java.time.LocalDateTime;

public class StatusHistoryResponse {

    private Long id;
    private ApplicationRound fromRound;
    private ApplicationRound toRound;
    private String changedByOfficerName;
    private String remarks;
    private LocalDateTime changedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ApplicationRound getFromRound() {
        return fromRound;
    }

    public void setFromRound(ApplicationRound fromRound) {
        this.fromRound = fromRound;
    }

    public ApplicationRound getToRound() {
        return toRound;
    }

    public void setToRound(ApplicationRound toRound) {
        this.toRound = toRound;
    }

    public String getChangedByOfficerName() {
        return changedByOfficerName;
    }

    public void setChangedByOfficerName(String changedByOfficerName) {
        this.changedByOfficerName = changedByOfficerName;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }
}
