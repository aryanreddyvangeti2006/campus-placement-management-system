package com.campus.placement.dto;

import java.math.BigDecimal;

public class CompanySelectionReportResponse {

    private Long companyId;
    private String companyName;
    private String industry;
    private Long totalDrives;
    private Long totalApplicants;
    private Long totalSelected;
    private BigDecimal selectionRatioPct;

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

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        this.industry = industry;
    }

    public Long getTotalDrives() {
        return totalDrives;
    }

    public void setTotalDrives(Long totalDrives) {
        this.totalDrives = totalDrives;
    }

    public Long getTotalApplicants() {
        return totalApplicants;
    }

    public void setTotalApplicants(Long totalApplicants) {
        this.totalApplicants = totalApplicants;
    }

    public Long getTotalSelected() {
        return totalSelected;
    }

    public void setTotalSelected(Long totalSelected) {
        this.totalSelected = totalSelected;
    }

    public BigDecimal getSelectionRatioPct() {
        return selectionRatioPct;
    }

    public void setSelectionRatioPct(BigDecimal selectionRatioPct) {
        this.selectionRatioPct = selectionRatioPct;
    }
}
