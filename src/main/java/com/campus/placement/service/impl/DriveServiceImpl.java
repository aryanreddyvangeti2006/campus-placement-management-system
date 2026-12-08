package com.campus.placement.service.impl;

import com.campus.placement.dto.DriveRequest;
import com.campus.placement.dto.DriveResponse;
import com.campus.placement.dto.StudentProfileResponse;
import com.campus.placement.entity.Company;
import com.campus.placement.entity.Drive;
import com.campus.placement.entity.Officer;
import com.campus.placement.entity.Student;
import com.campus.placement.entity.enums.DriveStatus;
import com.campus.placement.exception.BadRequestException;
import com.campus.placement.exception.ResourceNotFoundException;
import com.campus.placement.repository.ApplicationRepository;
import com.campus.placement.repository.CompanyRepository;
import com.campus.placement.repository.DriveRepository;
import com.campus.placement.repository.OfficerRepository;
import com.campus.placement.repository.StudentRepository;
import com.campus.placement.service.DriveService;
import com.campus.placement.service.eligibility.EligibilityEvaluator;
import com.campus.placement.service.mapper.DtoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DriveServiceImpl implements DriveService {

    private static final BigDecimal DEFAULT_MIN_PCT = new BigDecimal("60.00");

    private final DriveRepository driveRepository;
    private final CompanyRepository companyRepository;
    private final OfficerRepository officerRepository;
    private final StudentRepository studentRepository;
    private final ApplicationRepository applicationRepository;
    private final EligibilityEvaluator eligibilityEvaluator;
    private final DtoMapper dtoMapper;

    public DriveServiceImpl(DriveRepository driveRepository,
                            CompanyRepository companyRepository,
                            OfficerRepository officerRepository,
                            StudentRepository studentRepository,
                            ApplicationRepository applicationRepository,
                            EligibilityEvaluator eligibilityEvaluator,
                            DtoMapper dtoMapper) {
        this.driveRepository = driveRepository;
        this.companyRepository = companyRepository;
        this.officerRepository = officerRepository;
        this.studentRepository = studentRepository;
        this.applicationRepository = applicationRepository;
        this.eligibilityEvaluator = eligibilityEvaluator;
        this.dtoMapper = dtoMapper;
    }

    @Override
    @Transactional
    public DriveResponse createDrive(Long officerUserId, DriveRequest request) {
        validateDates(request);

        Officer officer = officerRepository.findByUserId(officerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Officer profile not found for user ID: " + officerUserId));
        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with ID: " + request.getCompanyId()));

        Drive drive = new Drive();
        drive.setCompany(company);
        drive.setCreatedByOfficer(officer);
        applyDriveFields(drive, request);
        drive.setStatus(DriveStatus.OPEN);

        Drive saved = driveRepository.save(drive);
        return dtoMapper.toDriveResponse(saved, null, null, null);
    }

    @Override
    @Transactional
    public DriveResponse updateDrive(Long driveId, DriveRequest request) {
        validateDates(request);

        Drive drive = driveRepository.findByIdWithDetails(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("Drive not found with ID: " + driveId));
        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with ID: " + request.getCompanyId()));

        drive.setCompany(company);
        applyDriveFields(drive, request);

        Drive updated = driveRepository.save(drive);
        return dtoMapper.toDriveResponse(updated, null, null, null);
    }

    @Override
    @Transactional
    public DriveResponse closeDrive(Long driveId) {
        Drive drive = driveRepository.findByIdWithDetails(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("Drive not found with ID: " + driveId));
        drive.setStatus(DriveStatus.CLOSED);
        Drive saved = driveRepository.save(drive);
        return dtoMapper.toDriveResponse(saved, null, null, null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DriveResponse> getAllDrivesForOfficer() {
        return driveRepository.findAllWithDetails().stream()
                .map(drive -> dtoMapper.toDriveResponse(drive, null, null, null))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DriveResponse> getDrivesForStudent(Long studentUserId, boolean eligibleOnly) {
        Student student = studentRepository.findByUserId(studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for user ID: " + studentUserId));

        // Load already-applied drive IDs into a Set for O(1) lookups
        Set<Long> appliedDriveIds = applicationRepository.findByStudentIdWithDetails(student.getId()).stream()
                .map(app -> app.getDrive().getId())
                .collect(Collectors.toSet());

        return driveRepository.findByStatusWithDetails(DriveStatus.OPEN).stream()
                .map(drive -> {
                    List<String> reasons = eligibilityEvaluator.findFailureReasons(student, drive);
                    boolean isEligible = reasons.isEmpty();
                    boolean alreadyApplied = appliedDriveIds.contains(drive.getId());
                    return dtoMapper.toDriveResponse(drive, isEligible, reasons, alreadyApplied);
                })
                .filter(dto -> !eligibleOnly || Boolean.TRUE.equals(dto.getEligible()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DriveResponse getDriveById(Long driveId) {
        Drive drive = driveRepository.findByIdWithDetails(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("Drive not found with ID: " + driveId));
        return dtoMapper.toDriveResponse(drive, null, null, null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentProfileResponse> getEligibleStudentsForDrive(Long driveId) {
        Drive drive = driveRepository.findByIdWithDetails(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("Drive not found with ID: " + driveId));

        return studentRepository.findEligibleStudents(
                        drive.getMinTenthPct(),
                        drive.getMinTwelfthPct(),
                        drive.getMinUgPct(),
                        drive.getMaxAllowedBacklogs()
                ).stream()
                .map(dtoMapper::toStudentProfileResponse)
                .toList();
    }

    private void applyDriveFields(Drive drive, DriveRequest request) {
        drive.setJobRole(request.getJobRole().trim());
        drive.setPackageLpa(request.getPackageLpa());
        drive.setJobLocation(request.getJobLocation().trim());
        drive.setDriveDate(request.getDriveDate());
        drive.setApplicationDeadline(request.getApplicationDeadline());
        drive.setMinTenthPct(request.getMinTenthPct() != null ? request.getMinTenthPct() : DEFAULT_MIN_PCT);
        drive.setMinTwelfthPct(request.getMinTwelfthPct() != null ? request.getMinTwelfthPct() : DEFAULT_MIN_PCT);
        drive.setMinUgPct(request.getMinUgPct() != null ? request.getMinUgPct() : DEFAULT_MIN_PCT);
        drive.setMaxAllowedBacklogs(request.getMaxAllowedBacklogs() != null ? request.getMaxAllowedBacklogs() : 0);
    }

    private void validateDates(DriveRequest request) {
        if (request.getApplicationDeadline().isAfter(request.getDriveDate())) {
            throw new BadRequestException("Application deadline cannot be after the drive date");
        }
    }
}
