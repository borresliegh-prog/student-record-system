package com.srs.exception;

/**
 * Base checked exception for all domain and persistence errors
 * in the Student Record System.
 */
public class StudentRecordException extends Exception {
    public StudentRecordException(String message) {
        super(message);
    }

    public StudentRecordException(String message, Throwable cause) {
        super(message, cause);
    }
}
