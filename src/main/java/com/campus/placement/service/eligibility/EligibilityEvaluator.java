package com.campus.placement.service.eligibility;

import com.campus.placement.entity.Drive;
import com.campus.placement.entity.Student;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Evaluates all registered EligibilityRule beans polymorphically using Java Streams.
 */
@Component
public class EligibilityEvaluator {

    private final List<EligibilityRule> rules;

    public EligibilityEvaluator(List<EligibilityRule> rules) {
        this.rules = rules;
    }

    public List<String> findFailureReasons(Student student, Drive drive) {
        return rules.stream()
                .flatMap(rule -> rule.evaluate(student, drive).stream())
                .toList();
    }
}
