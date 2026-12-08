package com.campus.placement.service.eligibility;

import com.campus.placement.entity.Drive;
import com.campus.placement.entity.Student;
import com.campus.placement.entity.enums.DriveStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Checks whether the drive is currently OPEN and before its application deadline.
 */
@Component
public class DriveAvailabilityRule implements EligibilityRule {

    @Override
    public List<String> evaluate(Student student, Drive drive) {
        List<String> reasons = new ArrayList<>();
        if (drive.getStatus() != DriveStatus.OPEN) {
            reasons.add("Drive is currently CLOSED");
        }
        if (drive.getApplicationDeadline() != null
                && LocalDate.now().isAfter(drive.getApplicationDeadline())) {
            reasons.add("Application deadline (" + drive.getApplicationDeadline() + ") has passed");
        }
        return reasons;
    }
}
