package com.cirms.exception;

/**
 * Custom exception for handling cases where a criminal record cannot be found
 */
public class RecordNotFoundException extends Exception {
    private static final long serialVersionUID = 1L;
    
    public RecordNotFoundException() {
        super("Criminal record not found");
    }
    
    public RecordNotFoundException(String message) {
        super(message);
    }
    
    public RecordNotFoundException(int id) {
        super("Criminal record with ID " + id + " not found");
    }
    
    public RecordNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
} 