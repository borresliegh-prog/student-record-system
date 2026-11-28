package com.srs.exception;

/**
 * Thrown when attempting to enroll a student in the same course
 * and semester more than once.
 */
public class DuplicateEnrollmentException extends StudentRecordException {
    public DuplicateEnrollmentException(String message) {
        super(message);
    }
}
