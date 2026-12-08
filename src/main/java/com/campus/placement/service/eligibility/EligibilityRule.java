package com.campus.placement.service.eligibility;

import com.campus.placement.entity.Drive;
import com.campus.placement.entity.Student;
import java.util.List;

/**
 * Polymorphic contract for placement drive eligibility rules.
 * New rules can be added as Spring @Component implementations without changing callers.
 */
public interface EligibilityRule {

    /**
     * Evaluates a student against a drive and returns any failure reasons (empty if passed).
     */
    List<String> evaluate(Student student, Drive drive);
}
