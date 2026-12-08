package com.campus.placement.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class DriveRequest {

    @NotNull(message = "Company ID is required")
    private Long companyId;

    @NotBlank(message = "Job role is required")
    @Size(max = 150)
    private String jobRole;

    @NotNull(message = "Package (LPA) is required")
    @DecimalMin(value = "0.10", message = "Package must be greater than 0")
    private BigDecimal packageLpa;

    @NotBlank(message = "Job location is required")
    @Size(max = 120)
    private String jobLocation;

    @NotNull(message = "Drive date is required")
    private LocalDate driveDate;

    @NotNull(message = "Application deadline is required")
    private LocalDate applicationDeadline;

    @DecimalMin(value = "0.00")
    @DecimalMax(value = "100.00")
    private BigDecimal minTenthPct;

    @DecimalMin(value = "0.00")
    @DecimalMax(value = "100.00")
    private BigDecimal minTwelfthPct;

    @DecimalMin(value = "0.00")
    @DecimalMax(value = "100.00")
    private BigDecimal minUgPct;

    @Min(value = 0, message = "Allowed backlogs cannot be negative")
    private Integer maxAllowedBacklogs;

    public Long getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Long companyId) {
        this.companyId = companyId;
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
}
