package com.campus.placement.service;

import com.campus.placement.dto.CompanySelectionReportResponse;
import com.campus.placement.dto.DriveReportResponse;
import com.campus.placement.dto.StudentProfileResponse;
import java.util.List;

public interface ReportService {

    List<DriveReportResponse> getApplicationsPerDrive();

    List<CompanySelectionReportResponse> getSelectionRatioPerCompany();

    List<StudentProfileResponse> getStudentsWithNoApplications();

    List<DriveReportResponse> getTop5DrivesByApplicants();
}
