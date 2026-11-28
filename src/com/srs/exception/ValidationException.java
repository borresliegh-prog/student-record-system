package com.srs.exception;

/**
 * Thrown when user input fails validation rules (e.g., blank fields,
 * malformed email, invalid ID format, or non-positive credit units).
 */
public class ValidationException extends StudentRecordException {
    public ValidationException(String message) {
        super(message);
    }
}
