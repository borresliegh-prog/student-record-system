package com.srs.exception;

/**
 * Thrown when a requested student ID does not exist in the database.
 */
public class StudentNotFoundException extends StudentRecordException {
    public StudentNotFoundException(String message) {
        super(message);
    }
}
