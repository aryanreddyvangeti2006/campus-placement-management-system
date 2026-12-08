package com.campus.placement.exception;

import java.util.Collections;
import java.util.List;

/**
 * Thrown when a student does not meet a drive's academic or deadline eligibility criteria.
 */
public class EligibilityException extends RuntimeException {

    private final List<String> reasons;

    public EligibilityException(String message) {
        super(message);
        this.reasons = List.of(message);
    }

    public EligibilityException(List<String> reasons) {
        super(String.join("; ", reasons));
        this.reasons = reasons == null ? Collections.emptyList() : List.copyOf(reasons);
    }

    public List<String> getReasons() {
        return reasons;
    }
}
