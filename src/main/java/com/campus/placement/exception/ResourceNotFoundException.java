package com.campus.placement.exception;

/**
 * Thrown when a requested entity (student, drive, company, application) does not exist.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
