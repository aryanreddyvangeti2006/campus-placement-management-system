package com.campus.placement.service;

import com.campus.placement.dto.ApplicationResponse;
import com.campus.placement.dto.UpdateRoundRequest;
import com.campus.placement.entity.*;
import com.campus.placement.entity.enums.ApplicationRound;
import com.campus.placement.entity.enums.DriveStatus;
import com.campus.placement.exception.DuplicateApplicationException;
import com.campus.placement.exception.EligibilityException;
import com.campus.placement.exception.InvalidRoundTransitionException;
import com.campus.placement.exception.ResourceNotFoundException;
import com.campus.placement.repository.*;
import com.campus.placement.service.eligibility.BacklogEligibilityRule;
import com.campus.placement.service.eligibility.DriveAvailabilityRule;
import com.campus.placement.service.eligibility.EligibilityEvaluator;
import com.campus.placement.service.eligibility.PercentageEligibilityRule;
import com.campus.placement.service.impl.ApplicationServiceImpl;
import com.campus.placement.service.mapper.DtoMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceImplTest {

    @Mock private ApplicationRepository applicationRepository;
    @Mock private ApplicationStatusHistoryRepository historyRepository;
    @Mock private StudentRepository studentRepository;
    @Mock private DriveRepository driveRepository;
    @Mock private OfficerRepository officerRepository;

    private ApplicationServiceImpl applicationService;
    private Student eligibleStudent;
    private Drive openDrive;
    private Officer officer;

    @BeforeEach
    void setUp() {
        EligibilityEvaluator evaluator = new EligibilityEvaluator(List.of(
                new PercentageEligibilityRule(),
                new BacklogEligibilityRule(),
                new DriveAvailabilityRule()
        ));
        applicationService = new ApplicationServiceImpl(
                applicationRepository,
                historyRepository,
                studentRepository,
                driveRepository,
                officerRepository,
                evaluator,
                new DtoMapper()
        );

        User studentUser = new User();
        studentUser.setId(3L);
        studentUser.setEmail("aarav@campus.edu");

        eligibleStudent = new Student();
        eligibleStudent.setId(1L);
        eligibleStudent.setUser(studentUser);
        eligibleStudent.setRollNumber("21CS001");
        eligibleStudent.setFullName("Aarav Sharma");
        eligibleStudent.setDepartment("CSE");
        eligibleStudent.setTenthPercentage(new BigDecimal("90.00"));
        eligibleStudent.setTwelfthPercentage(new BigDecimal("88.00"));
        eligibleStudent.setUgPercentage(new BigDecimal("82.00"));
        eligibleStudent.setActiveBacklogs(0);

        Company company = new Company();
        company.setId(1L);
        company.setName("Infosys Limited");

        officer = new Officer();
        officer.setId(1L);
        officer.setFullName("Dr. Rajeshwari Menon");

        openDrive = new Drive();
        openDrive.setId(10L);
        openDrive.setCompany(company);
        openDrive.setCreatedByOfficer(officer);
        openDrive.setJobRole("Systems Engineer");
        openDrive.setPackageLpa(new BigDecimal("3.60"));
        openDrive.setMinTenthPct(new BigDecimal("60.00"));
        openDrive.setMinTwelfthPct(new BigDecimal("60.00"));
        openDrive.setMinUgPct(new BigDecimal("60.00"));
        openDrive.setMaxAllowedBacklogs(0);
        openDrive.setStatus(DriveStatus.OPEN);
        openDrive.setApplicationDeadline(LocalDate.now().plusDays(10));
    }

    @Test
    void applyToDrive_shouldSucceedAndRecordInitialHistory_whenEligible() {
        when(studentRepository.findByUserId(3L)).thenReturn(Optional.of(eligibleStudent));
        when(driveRepository.findByIdWithDetails(10L)).thenReturn(Optional.of(openDrive));
        when(applicationRepository.existsByStudentIdAndDriveId(1L, 10L)).thenReturn(false);
        when(applicationRepository.save(any(Application.class))).thenAnswer(inv -> {
            Application app = inv.getArgument(0);
            app.setId(100L);
            return app;
        });
        when(historyRepository.save(any(ApplicationStatusHistory.class))).thenAnswer(inv -> {
            ApplicationStatusHistory h = inv.getArgument(0);
            h.setId(200L);
            return h;
        });

        ApplicationResponse response = applicationService.applyToDrive(3L, 10L);

        assertEquals(100L, response.getId());
        assertEquals(ApplicationRound.APPLIED, response.getCurrentRound());
        assertEquals(1, response.getHistory().size());
        verify(applicationRepository).save(any(Application.class));
        verify(historyRepository).save(any(ApplicationStatusHistory.class));
    }

    @Test
    void applyToDrive_shouldThrowDuplicateApplicationException_whenAlreadyApplied() {
        when(studentRepository.findByUserId(3L)).thenReturn(Optional.of(eligibleStudent));
        when(driveRepository.findByIdWithDetails(10L)).thenReturn(Optional.of(openDrive));
        when(applicationRepository.existsByStudentIdAndDriveId(1L, 10L)).thenReturn(true);

        assertThrows(DuplicateApplicationException.class, () -> applicationService.applyToDrive(3L, 10L));
        verify(applicationRepository, never()).save(any());
    }

    @Test
    void applyToDrive_shouldThrowEligibilityException_whenIneligible() {
        eligibleStudent.setTwelfthPercentage(new BigDecimal("58.00"));
        when(studentRepository.findByUserId(3L)).thenReturn(Optional.of(eligibleStudent));
        when(driveRepository.findByIdWithDetails(10L)).thenReturn(Optional.of(openDrive));
        when(applicationRepository.existsByStudentIdAndDriveId(1L, 10L)).thenReturn(false);

        EligibilityException ex = assertThrows(EligibilityException.class,
                () -> applicationService.applyToDrive(3L, 10L));
        assertTrue(ex.getMessage().contains("12th % is 58.00, required 60.00"));
        verify(applicationRepository, never()).save(any());
    }

    @Test
    void applyToDrive_shouldThrowResourceNotFound_whenDriveMissing() {
        when(studentRepository.findByUserId(3L)).thenReturn(Optional.of(eligibleStudent));
        when(driveRepository.findByIdWithDetails(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> applicationService.applyToDrive(3L, 999L));
    }

    @Test
    void updateApplicationRound_shouldAdvanceRoundAndWriteHistory_whenValidTransition() {
        Application existing = new Application();
        existing.setId(50L);
        existing.setStudent(eligibleStudent);
        existing.setDrive(openDrive);
        existing.setCurrentRound(ApplicationRound.APPLIED);

        UpdateRoundRequest req = new UpdateRoundRequest();
        req.setTargetRound(ApplicationRound.APTITUDE);
        req.setRemarks("Shortlisted for aptitude test");

        when(officerRepository.findByUserId(1L)).thenReturn(Optional.of(officer));
        when(applicationRepository.findByIdWithDetails(50L)).thenReturn(Optional.of(existing));
        when(applicationRepository.save(any(Application.class))).thenAnswer(inv -> inv.getArgument(0));
        when(historyRepository.save(any(ApplicationStatusHistory.class))).thenAnswer(inv -> inv.getArgument(0));
        when(historyRepository.findByApplicationIdOrderByChangedAtAsc(50L)).thenReturn(List.of());

        ApplicationResponse response = applicationService.updateApplicationRound(1L, 50L, req);

        assertEquals(ApplicationRound.APTITUDE, response.getCurrentRound());
        verify(historyRepository).save(any(ApplicationStatusHistory.class));
    }

    @Test
    void updateApplicationRound_shouldRejectInvalidJump_fromAppliedToSelected() {
        Application existing = new Application();
        existing.setId(50L);
        existing.setStudent(eligibleStudent);
        existing.setDrive(openDrive);
        existing.setCurrentRound(ApplicationRound.APPLIED);

        UpdateRoundRequest req = new UpdateRoundRequest();
        req.setTargetRound(ApplicationRound.SELECTED);

        when(officerRepository.findByUserId(1L)).thenReturn(Optional.of(officer));
        when(applicationRepository.findByIdWithDetails(50L)).thenReturn(Optional.of(existing));

        assertThrows(InvalidRoundTransitionException.class,
                () -> applicationService.updateApplicationRound(1L, 50L, req));
        verify(applicationRepository, never()).save(any());
        verify(historyRepository, never()).save(any());
    }
}
