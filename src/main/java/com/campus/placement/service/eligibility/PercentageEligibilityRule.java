package com.campus.placement.service.eligibility;

import com.campus.placement.entity.Drive;
import com.campus.placement.entity.Student;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Checks 10th, 12th, and UG percentage minimums for a drive.
 */
@Component
public class PercentageEligibilityRule implements EligibilityRule {

    @Override
    public List<String> evaluate(Student student, Drive drive) {
        List<String> reasons = new ArrayList<>();
        checkMin("10th %", student.getTenthPercentage(), drive.getMinTenthPct(), reasons);
        checkMin("12th %", student.getTwelfthPercentage(), drive.getMinTwelfthPct(), reasons);
        checkMin("UG %", student.getUgPercentage(), drive.getMinUgPct(), reasons);
        return reasons;
    }

    private void checkMin(String label, BigDecimal actual, BigDecimal required, List<String> reasons) {
        if (actual == null || actual.compareTo(required) < 0) {
            reasons.add(String.format("%s is %s, required %s",
                    label,
                    actual != null ? actual.toPlainString() : "0.00",
                    required.toPlainString()));
        }
    }
}
