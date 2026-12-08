package com.campus.placement.service;

import com.campus.placement.dto.DriveResponse;
import com.campus.placement.entity.*;
import com.campus.placement.entity.enums.DriveStatus;
import com.campus.placement.exception.ResourceNotFoundException;
import com.campus.placement.repository.*;
import com.campus.placement.service.eligibility.BacklogEligibilityRule;
import com.campus.placement.service.eligibility.DriveAvailabilityRule;
import com.campus.placement.service.eligibility.EligibilityEvaluator;
import com.campus.placement.service.eligibility.PercentageEligibilityRule;
import com.campus.placement.service.impl.DriveServiceImpl;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DriveServiceImplTest {

    @Mock private DriveRepository driveRepository;
    @Mock private CompanyRepository companyRepository;
    @Mock private OfficerRepository officerRepository;
    @Mock private StudentRepository studentRepository;
    @Mock private ApplicationRepository applicationRepository;

    private DriveServiceImpl driveService;

    @BeforeEach
    void setUp() {
        EligibilityEvaluator evaluator = new EligibilityEvaluator(List.of(
                new PercentageEligibilityRule(),
                new BacklogEligibilityRule(),
                new DriveAvailabilityRule()
        ));
        driveService = new DriveServiceImpl(
                driveRepository, companyRepository, officerRepository,
                studentRepository, applicationRepository, evaluator, new DtoMapper()
        );
    }

    @Test
    void getDrivesForStudent_shouldFilterEligibleDrives_whenEligibleOnlyIsTrue() {
        User u = new User();
        u.setId(3L);
        Student student = new Student();
        student.setId(1L);
        student.setUser(u);
        student.setTenthPercentage(new BigDecimal("70.00"));
        student.setTwelfthPercentage(new BigDecimal("70.00"));
        student.setUgPercentage(new BigDecimal("70.00"));
        student.setActiveBacklogs(0);

        Company company = new Company();
        company.setId(1L);
        company.setName("Infosys");
        company.setIndustry("IT");
        Officer officer = new Officer();
        officer.setFullName("Officer");

        Drive d1 = new Drive();
        d1.setId(1L);
        d1.setCompany(company);
        d1.setCreatedByOfficer(officer);
        d1.setJobRole("Systems Engineer");
        d1.setMinTenthPct(new BigDecimal("60.00"));
        d1.setMinTwelfthPct(new BigDecimal("60.00"));
        d1.setMinUgPct(new BigDecimal("60.00"));
        d1.setMaxAllowedBacklogs(0);
        d1.setStatus(DriveStatus.OPEN);
        d1.setApplicationDeadline(LocalDate.now().plusDays(10));

        Drive d2 = new Drive();
        d2.setId(2L);
        d2.setCompany(company);
        d2.setCreatedByOfficer(officer);
        d2.setJobRole("Specialist Programmer");
        d2.setMinTenthPct(new BigDecimal("80.00"));
        d2.setMinTwelfthPct(new BigDecimal("80.00"));
        d2.setMinUgPct(new BigDecimal("80.00"));
        d2.setMaxAllowedBacklogs(0);
        d2.setStatus(DriveStatus.OPEN);
        d2.setApplicationDeadline(LocalDate.now().plusDays(10));

        when(studentRepository.findByUserId(3L)).thenReturn(Optional.of(student));
        when(applicationRepository.findByStudentIdWithDetails(1L)).thenReturn(List.of());
        when(driveRepository.findByStatusWithDetails(DriveStatus.OPEN)).thenReturn(List.of(d1, d2));

        List<DriveResponse> eligibleOnly = driveService.getDrivesForStudent(3L, true);

        assertEquals(1, eligibleOnly.size());
        assertEquals("Systems Engineer", eligibleOnly.get(0).getJobRole());
    }

    @Test
    void closeDrive_shouldThrowResourceNotFound_whenDriveMissing() {
        when(driveRepository.findByIdWithDetails(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> driveService.closeDrive(999L));
    }
}
