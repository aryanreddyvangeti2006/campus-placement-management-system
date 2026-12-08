package com.campus.placement.entity;

import com.campus.placement.entity.enums.DriveStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Campus recruitment drive posted by a placement officer for a company.
 */
@Entity
@Table(name = "drives")
public class Drive {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by_officer_id", nullable = false)
    private Officer createdByOfficer;

    @Column(name = "job_role", nullable = false, length = 150)
    private String jobRole;

    @Column(name = "package_lpa", nullable = false, precision = 6, scale = 2)
    private BigDecimal packageLpa;

    @Column(name = "job_location", nullable = false, length = 120)
    private String jobLocation;

    @Column(name = "drive_date", nullable = false)
    private LocalDate driveDate;

    @Column(name = "application_deadline", nullable = false)
    private LocalDate applicationDeadline;

    @Column(name = "min_tenth_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal minTenthPct = new BigDecimal("60.00");

    @Column(name = "min_twelfth_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal minTwelfthPct = new BigDecimal("60.00");

    @Column(name = "min_ug_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal minUgPct = new BigDecimal("60.00");

    @Column(name = "max_allowed_backlogs", nullable = false)
    private Integer maxAllowedBacklogs = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private DriveStatus status = DriveStatus.OPEN;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "drive", fetch = FetchType.LAZY)
    private List<Application> applications = new ArrayList<>();

    public Drive() {
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (this.createdAt == null) {
            this.createdAt = now;
        }
        this.updatedAt = now;
        if (this.status == null) {
            this.status = DriveStatus.OPEN;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    public Officer getCreatedByOfficer() {
        return createdByOfficer;
    }

    public void setCreatedByOfficer(Officer createdByOfficer) {
        this.createdByOfficer = createdByOfficer;
    }

    public String getJobRole() {
        return jobRole;
    }

    public void setJobRole(String jobRole) {
        this.jobRole = jobRole;
    }

    public BigDecimal getPackageLpa() {
        return packageLpa;
    }

    public void setPackageLpa(BigDecimal packageLpa) {
        this.packageLpa = packageLpa;
    }

    public String getJobLocation() {
        return jobLocation;
    }

    public void setJobLocation(String jobLocation) {
        this.jobLocation = jobLocation;
    }

    public LocalDate getDriveDate() {
        return driveDate;
    }

    public void setDriveDate(LocalDate driveDate) {
        this.driveDate = driveDate;
    }

    public LocalDate getApplicationDeadline() {
        return applicationDeadline;
    }

    public void setApplicationDeadline(LocalDate applicationDeadline) {
        this.applicationDeadline = applicationDeadline;
    }

    public BigDecimal getMinTenthPct() {
        return minTenthPct;
    }

    public void setMinTenthPct(BigDecimal minTenthPct) {
        this.minTenthPct = minTenthPct;
    }

    public BigDecimal getMinTwelfthPct() {
        return minTwelfthPct;
    }

    public void setMinTwelfthPct(BigDecimal minTwelfthPct) {
        this.minTwelfthPct = minTwelfthPct;
    }

    public BigDecimal getMinUgPct() {
        return minUgPct;
    }

    public void setMinUgPct(BigDecimal minUgPct) {
        this.minUgPct = minUgPct;
    }

    public Integer getMaxAllowedBacklogs() {
        return maxAllowedBacklogs;
    }

    public void setMaxAllowedBacklogs(Integer maxAllowedBacklogs) {
        this.maxAllowedBacklogs = maxAllowedBacklogs;
    }

    public DriveStatus getStatus() {
        return status;
    }

    public void setStatus(DriveStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<Application> getApplications() {
        return applications;
    }

    public void setApplications(List<Application> applications) {
        this.applications = applications;
    }
}
