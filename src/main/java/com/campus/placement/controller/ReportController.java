package com.campus.placement.controller;

import com.campus.placement.config.SessionAuthHelper;
import com.campus.placement.dto.CompanySelectionReportResponse;
import com.campus.placement.dto.DriveReportResponse;
import com.campus.placement.dto.StudentProfileResponse;
import com.campus.placement.entity.enums.Role;
import com.campus.placement.service.ReportService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;
    private final SessionAuthHelper sessionAuthHelper;

    public ReportController(ReportService reportService, SessionAuthHelper sessionAuthHelper) {
        this.reportService = reportService;
        this.sessionAuthHelper = sessionAuthHelper;
    }

    @GetMapping("/applications-per-drive")
    public ResponseEntity<List<DriveReportResponse>> applicationsPerDrive(HttpServletRequest httpRequest) {
        sessionAuthHelper.requireRole(httpRequest.getSession(false), Role.PLACEMENT_OFFICER);
        return ResponseEntity.ok(reportService.getApplicationsPerDrive());
    }

    @GetMapping("/selection-ratio")
    public ResponseEntity<List<CompanySelectionReportResponse>> selectionRatioPerCompany(HttpServletRequest httpRequest) {
        sessionAuthHelper.requireRole(httpRequest.getSession(false), Role.PLACEMENT_OFFICER);
        return ResponseEntity.ok(reportService.getSelectionRatioPerCompany());
    }

    @GetMapping("/students-without-applications")
    public ResponseEntity<List<StudentProfileResponse>> studentsWithoutApplications(HttpServletRequest httpRequest) {
        sessionAuthHelper.requireRole(httpRequest.getSession(false), Role.PLACEMENT_OFFICER);
        return ResponseEntity.ok(reportService.getStudentsWithNoApplications());
    }

    @GetMapping("/top-drives")
    public ResponseEntity<List<DriveReportResponse>> topDrives(HttpServletRequest httpRequest) {
        sessionAuthHelper.requireRole(httpRequest.getSession(false), Role.PLACEMENT_OFFICER);
        return ResponseEntity.ok(reportService.getTop5DrivesByApplicants());
    }
}
