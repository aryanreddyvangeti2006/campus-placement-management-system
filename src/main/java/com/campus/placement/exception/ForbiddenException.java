package com.campus.placement.exception;

/**
 * Thrown when an authenticated user lacks the required role for an endpoint.
 */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}
