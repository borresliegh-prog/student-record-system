package com.srs.exception;

/**
 * Thrown when a numeric grade is outside the valid range [0.0, 100.0]
 * or cannot be parsed.
 */
public class InvalidGradeException extends StudentRecordException {
    public InvalidGradeException(String message) {
        super(message);
    }
}
