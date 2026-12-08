package com.campus.placement.service;

import com.campus.placement.entity.Drive;
import com.campus.placement.entity.Student;
import com.campus.placement.entity.enums.DriveStatus;
import com.campus.placement.service.eligibility.BacklogEligibilityRule;
import com.campus.placement.service.eligibility.DriveAvailabilityRule;
import com.campus.placement.service.eligibility.EligibilityEvaluator;
import com.campus.placement.service.eligibility.PercentageEligibilityRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EligibilityEvaluatorTest {

    private EligibilityEvaluator evaluator;
    private Student student;
    private Drive drive;

    @BeforeEach
    void setUp() {
        evaluator = new EligibilityEvaluator(List.of(
                new PercentageEligibilityRule(),
                new BacklogEligibilityRule(),
                new DriveAvailabilityRule()
        ));

        student = new Student();
        student.setId(1L);
        student.setFullName("Aarav Sharma");
        student.setTenthPercentage(new BigDecimal("85.00"));
        student.setTwelfthPercentage(new BigDecimal("82.00"));
        student.setUgPercentage(new BigDecimal("78.00"));
        student.setActiveBacklogs(0);

        drive = new Drive();
        drive.setId(1L);
        drive.setJobRole("Systems Engineer");
        drive.setMinTenthPct(new BigDecimal("60.00"));
        drive.setMinTwelfthPct(new BigDecimal("60.00"));
        drive.setMinUgPct(new BigDecimal("60.00"));
        drive.setMaxAllowedBacklogs(0);
        drive.setStatus(DriveStatus.OPEN);
        drive.setApplicationDeadline(LocalDate.now().plusDays(15));
    }

    @Test
    void evaluate_shouldPass_whenAllCriteriaMet() {
        List<String> reasons = evaluator.findFailureReasons(student, drive);
        assertTrue(reasons.isEmpty(), "Expected no failure reasons for eligible student");
    }

    @Test
    void evaluate_shouldFailWithClearReason_whenTwelfthPercentageBelowMinimum() {
        student.setTwelfthPercentage(new BigDecimal("58.00"));

        List<String> reasons = evaluator.findFailureReasons(student, drive);

        assertEquals(1, reasons.size());
        assertTrue(reasons.get(0).contains("12th % is 58.00, required 60.00"));
    }

    @Test
    void evaluate_shouldFailWithMultipleReasons_whenPercentagesAndBacklogsFail() {
        student.setTenthPercentage(new BigDecimal("55.00"));
        student.setUgPercentage(new BigDecimal("59.00"));
        student.setActiveBacklogs(2);

        List<String> reasons = evaluator.findFailureReasons(student, drive);

        assertEquals(3, reasons.size());
        assertTrue(reasons.stream().anyMatch(r -> r.contains("10th % is 55.00")));
        assertTrue(reasons.stream().anyMatch(r -> r.contains("UG % is 59.00")));
        assertTrue(reasons.stream().anyMatch(r -> r.contains("Active backlogs is 2, maximum allowed is 0")));
    }

    @Test
    void evaluate_shouldFail_whenDriveClosedOrDeadlinePassed() {
        drive.setStatus(DriveStatus.CLOSED);
        drive.setApplicationDeadline(LocalDate.now().minusDays(1));

        List<String> reasons = evaluator.findFailureReasons(student, drive);

        assertEquals(2, reasons.size());
        assertTrue(reasons.stream().anyMatch(r -> r.contains("CLOSED")));
        assertTrue(reasons.stream().anyMatch(r -> r.contains("deadline")));
    }
}
