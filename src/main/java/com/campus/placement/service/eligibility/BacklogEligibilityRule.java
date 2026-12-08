package com.campus.placement.service.eligibility;

import com.campus.placement.entity.Drive;
import com.campus.placement.entity.Student;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * Checks whether the student's active backlogs are within the drive's allowed limit.
 */
@Component
public class BacklogEligibilityRule implements EligibilityRule {

    @Override
    public List<String> evaluate(Student student, Drive drive) {
        int actual = student.getActiveBacklogs() != null ? student.getActiveBacklogs() : 0;
        int allowed = drive.getMaxAllowedBacklogs() != null ? drive.getMaxAllowedBacklogs() : 0;

        if (actual > allowed) {
            return List.of(String.format("Active backlogs is %d, maximum allowed is %d", actual, allowed));
        }
        return Collections.emptyList();
    }
}
