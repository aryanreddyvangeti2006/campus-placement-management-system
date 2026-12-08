package com.campus.placement.entity;

import com.campus.placement.entity.enums.ApplicationRound;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Audit trail entry recording every round change for an application.
 */
@Entity
@Table(name = "application_status_history")
public class ApplicationStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", nullable = false)
    private Application application;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_round", length = 30)
    private ApplicationRound fromRound;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_round", nullable = false, length = 30)
    private ApplicationRound toRound;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "changed_by_officer_id")
    private Officer changedByOfficer;

    @Column(name = "remarks", length = 500)
    private String remarks;

    @Column(name = "changed_at", nullable = false, updatable = false)
    private LocalDateTime changedAt;

    public ApplicationStatusHistory() {
    }

    @PrePersist
    protected void onCreate() {
        if (this.changedAt == null) {
            this.changedAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Application getApplication() {
        return application;
    }

    public void setApplication(Application application) {
        this.application = application;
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

    public Officer getChangedByOfficer() {
        return changedByOfficer;
    }

    public void setChangedByOfficer(Officer changedByOfficer) {
        this.changedByOfficer = changedByOfficer;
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
