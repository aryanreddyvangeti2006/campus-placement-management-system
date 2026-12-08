package com.campus.placement.repository.projection;

import java.math.BigDecimal;

/**
 * Projection for SQL-driven "selection ratio per company" report.
 */
public interface CompanySelectionReportProjection {
    Long getCompanyId();
    String getCompanyName();
    String getIndustry();
    Long getTotalDrives();
    Long getTotalApplicants();
    Long getTotalSelected();
    BigDecimal getSelectionRatioPct();
}
