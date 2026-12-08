package com.campus.placement.exception;

/**
 * Thrown when authentication fails or no active session exists.
 */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
