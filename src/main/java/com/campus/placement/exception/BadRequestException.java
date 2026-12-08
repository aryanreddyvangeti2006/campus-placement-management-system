package com.campus.placement.exception;

/**
 * Thrown for general client input/business errors (e.g., duplicate email/roll number).
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
