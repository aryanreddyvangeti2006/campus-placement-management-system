package com.campus.placement.dto;

import com.campus.placement.entity.enums.DriveStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class DriveResponse {

    private Long id;
    private Long companyId;
    private String companyName;
    private String companyIndustry;
    private String createdByOfficerName;
    private String jobRole;
    private BigDecimal packageLpa;
    private String jobLocation;
    private LocalDate driveDate;
    private LocalDate applicationDeadline;
    private BigDecimal minTenthPct;
    private BigDecimal minTwelfthPct;
    private BigDecimal minUgPct;
    private Integer maxAllowedBacklogs;
    private DriveStatus status;

    // Populated for student views so UI shows eligibility & clear failure reasons
    private Boolean eligible;
    private List<String> ineligibilityReasons;
    private Boolean alreadyApplied;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Long companyId) {
        this.companyId = companyId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getCompanyIndustry() {
        return companyIndustry;
    }

    public void setCompanyIndustry(String companyIndustry) {
        this.companyIndustry = companyIndustry;
    }

    public String getCreatedByOfficerName() {
        return createdByOfficerName;
    }

    public void setCreatedByOfficerName(String createdByOfficerName) {
        this.createdByOfficerName = createdByOfficerName;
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

    public Boolean getEligible() {
        return eligible;
    }

    public void setEligible(Boolean eligible) {
        this.eligible = eligible;
    }

    public List<String> getIneligibilityReasons() {
        return ineligibilityReasons;
    }

    public void setIneligibilityReasons(List<String> ineligibilityReasons) {
        this.ineligibilityReasons = ineligibilityReasons;
    }

    public Boolean getAlreadyApplied() {
        return alreadyApplied;
    }

    public void setAlreadyApplied(Boolean alreadyApplied) {
        this.alreadyApplied = alreadyApplied;
    }
}
