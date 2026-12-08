package com.campus.placement.exception;

/**
 * Thrown when a student tries to apply to the same drive more than once.
 */
public class DuplicateApplicationException extends RuntimeException {
    public DuplicateApplicationException(String message) {
        super(message);
    }
}
