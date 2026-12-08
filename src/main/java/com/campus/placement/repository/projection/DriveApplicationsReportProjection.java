package com.campus.placement.repository.projection;

import java.math.BigDecimal;

/**
 * Projection for SQL-driven "applications per drive" report.
 */
public interface DriveApplicationsReportProjection {
    Long getDriveId();
    String getCompanyName();
    String getJobRole();
    BigDecimal getPackageLpa();
    String getDriveStatus();
    Long getTotalApplicants();
    Long getShortlistedCount();
    Long getSelectedCount();
    Long getRejectedCount();
}
