package com.campus.placement.service.impl;

import com.campus.placement.dto.CompanySelectionReportResponse;
import com.campus.placement.dto.DriveReportResponse;
import com.campus.placement.dto.StudentProfileResponse;
import com.campus.placement.repository.ApplicationRepository;
import com.campus.placement.repository.StudentRepository;
import com.campus.placement.service.ReportService;
import com.campus.placement.service.mapper.DtoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReportServiceImpl implements ReportService {

    private final ApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final DtoMapper dtoMapper;

    public ReportServiceImpl(ApplicationRepository applicationRepository,
                             StudentRepository studentRepository,
                             DtoMapper dtoMapper) {
        this.applicationRepository = applicationRepository;
        this.studentRepository = studentRepository;
        this.dtoMapper = dtoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DriveReportResponse> getApplicationsPerDrive() {
        return applicationRepository.fetchApplicationsPerDriveReport().stream()
                .map(dtoMapper::toDriveReportResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompanySelectionReportResponse> getSelectionRatioPerCompany() {
        return applicationRepository.fetchSelectionRatioPerCompanyReport().stream()
                .map(dtoMapper::toCompanySelectionReportResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentProfileResponse> getStudentsWithNoApplications() {
        return studentRepository.findStudentsWithNoApplications().stream()
                .map(dtoMapper::toStudentProfileResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DriveReportResponse> getTop5DrivesByApplicants() {
        return applicationRepository.fetchTop5DrivesByApplicants().stream()
                .map(dtoMapper::toDriveReportResponse)
                .toList();
    }
}
