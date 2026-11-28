package com.srs.exception;

/**
 * Thrown when a database/JDBC operation fails.
 */
public class DataPersistenceException extends StudentRecordException {
    public DataPersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
