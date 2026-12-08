package com.campus.placement.exception;

/**
 * Thrown when an officer attempts an invalid round jump (e.g., APPLIED directly to SELECTED).
 */
public class InvalidRoundTransitionException extends RuntimeException {
    public InvalidRoundTransitionException(String message) {
        super(message);
    }
}
