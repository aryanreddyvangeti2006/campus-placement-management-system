package com.campus.placement.service.mapper;

import com.campus.placement.dto.*;
import com.campus.placement.entity.*;
import com.campus.placement.entity.enums.ApplicationRound;
import com.campus.placement.repository.projection.CompanySelectionReportProjection;
import com.campus.placement.repository.projection.DriveApplicationsReportProjection;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * Maps JPA entities and SQL projections to DTOs so entities are never leaked from controllers.
 */
@Component
public class DtoMapper {

    public StudentProfileResponse toStudentProfileResponse(Student student) {
        StudentProfileResponse dto = new StudentProfileResponse();
        dto.setId(student.getId());
        dto.setUserId(student.getUser().getId());
        dto.setEmail(student.getUser().getEmail());
        dto.setRollNumber(student.getRollNumber());
        dto.setFullName(student.getFullName());
        dto.setDepartment(student.getDepartment());
        dto.setGraduationYear(student.getGraduationYear());
        dto.setTenthPercentage(student.getTenthPercentage());
        dto.setTwelfthPercentage(student.getTwelfthPercentage());
        dto.setUgCgpa(student.getUgCgpa());
        dto.setUgPercentage(student.getUgPercentage());
        dto.setActiveBacklogs(student.getActiveBacklogs());
        dto.setSkills(student.getSkills());
        dto.setPhone(student.getPhone());
        return dto;
    }

    public CompanyResponse toCompanyResponse(Company company) {
        CompanyResponse dto = new CompanyResponse();
        dto.setId(company.getId());
        dto.setName(company.getName());
        dto.setIndustry(company.getIndustry());
        dto.setWebsite(company.getWebsite());
        dto.setLocation(company.getLocation());
        dto.setDescription(company.getDescription());
        return dto;
    }

    public DriveResponse toDriveResponse(Drive drive,
                                         Boolean eligible,
                                         List<String> ineligibilityReasons,
                                         Boolean alreadyApplied) {
        DriveResponse dto = new DriveResponse();
        dto.setId(drive.getId());
        dto.setCompanyId(drive.getCompany().getId());
        dto.setCompanyName(drive.getCompany().getName());
        dto.setCompanyIndustry(drive.getCompany().getIndustry());
        dto.setCreatedByOfficerName(drive.getCreatedByOfficer().getFullName());
        dto.setJobRole(drive.getJobRole());
        dto.setPackageLpa(drive.getPackageLpa());
        dto.setJobLocation(drive.getJobLocation());
        dto.setDriveDate(drive.getDriveDate());
        dto.setApplicationDeadline(drive.getApplicationDeadline());
        dto.setMinTenthPct(drive.getMinTenthPct());
        dto.setMinTwelfthPct(drive.getMinTwelfthPct());
        dto.setMinUgPct(drive.getMinUgPct());
        dto.setMaxAllowedBacklogs(drive.getMaxAllowedBacklogs());
        dto.setStatus(drive.getStatus());
        dto.setEligible(eligible);
        dto.setIneligibilityReasons(ineligibilityReasons != null ? ineligibilityReasons : Collections.emptyList());
        dto.setAlreadyApplied(alreadyApplied);
        return dto;
    }

    public ApplicationResponse toApplicationResponse(Application app,
                                                     List<ApplicationRound> allowedNextRounds,
                                                     List<ApplicationStatusHistory> historyList) {
        ApplicationResponse dto = new ApplicationResponse();
        dto.setId(app.getId());
        dto.setStudentId(app.getStudent().getId());
        dto.setStudentRollNumber(app.getStudent().getRollNumber());
        dto.setStudentName(app.getStudent().getFullName());
        dto.setStudentEmail(app.getStudent().getUser() != null ? app.getStudent().getUser().getEmail() : null);
        dto.setStudentDepartment(app.getStudent().getDepartment());
        dto.setStudentUgPercentage(app.getStudent().getUgPercentage());
        dto.setStudentActiveBacklogs(app.getStudent().getActiveBacklogs());
        dto.setStudentSkills(app.getStudent().getSkills());

        dto.setDriveId(app.getDrive().getId());
        dto.setCompanyName(app.getDrive().getCompany().getName());
        dto.setJobRole(app.getDrive().getJobRole());
        dto.setPackageLpa(app.getDrive().getPackageLpa());

        dto.setCurrentRound(app.getCurrentRound());
        dto.setAllowedNextRounds(allowedNextRounds != null ? allowedNextRounds : Collections.emptyList());
        dto.setRemarks(app.getRemarks());
        dto.setAppliedAt(app.getAppliedAt());
        dto.setUpdatedAt(app.getUpdatedAt());

        if (historyList != null) {
            dto.setHistory(historyList.stream().map(this::toStatusHistoryResponse).toList());
        } else {
            dto.setHistory(Collections.emptyList());
        }
        return dto;
    }

    public StatusHistoryResponse toStatusHistoryResponse(ApplicationStatusHistory history) {
        StatusHistoryResponse dto = new StatusHistoryResponse();
        dto.setId(history.getId());
        dto.setFromRound(history.getFromRound());
        dto.setToRound(history.getToRound());
        dto.setChangedByOfficerName(
                history.getChangedByOfficer() != null ? history.getChangedByOfficer().getFullName() : "Student"
        );
        dto.setRemarks(history.getRemarks());
        dto.setChangedAt(history.getChangedAt());
        return dto;
    }

    public DriveReportResponse toDriveReportResponse(DriveApplicationsReportProjection proj) {
        DriveReportResponse dto = new DriveReportResponse();
        dto.setDriveId(proj.getDriveId());
        dto.setCompanyName(proj.getCompanyName());
        dto.setJobRole(proj.getJobRole());
        dto.setPackageLpa(proj.getPackageLpa());
        dto.setDriveStatus(proj.getDriveStatus());
        dto.setTotalApplicants(proj.getTotalApplicants());
        dto.setShortlistedCount(proj.getShortlistedCount());
        dto.setSelectedCount(proj.getSelectedCount());
        dto.setRejectedCount(proj.getRejectedCount());
        return dto;
    }

    public CompanySelectionReportResponse toCompanySelectionReportResponse(CompanySelectionReportProjection proj) {
        CompanySelectionReportResponse dto = new CompanySelectionReportResponse();
        dto.setCompanyId(proj.getCompanyId());
        dto.setCompanyName(proj.getCompanyName());
        dto.setIndustry(proj.getIndustry());
        dto.setTotalDrives(proj.getTotalDrives());
        dto.setTotalApplicants(proj.getTotalApplicants());
        dto.setTotalSelected(proj.getTotalSelected());
        dto.setSelectionRatioPct(proj.getSelectionRatioPct());
        return dto;
    }
}
