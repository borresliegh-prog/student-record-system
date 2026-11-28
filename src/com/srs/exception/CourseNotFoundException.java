package com.srs.exception;

/**
 * Thrown when a requested course code does not exist in the catalog.
 */
public class CourseNotFoundException extends StudentRecordException {
    public CourseNotFoundException(String message) {
        super(message);
    }
}
