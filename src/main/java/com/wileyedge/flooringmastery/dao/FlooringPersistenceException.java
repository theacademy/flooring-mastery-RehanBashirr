package com.wileyedge.flooringmastery.dao;

/*
 * Custom exception used for file/data loading and saving errors.
 */
public class FlooringPersistenceException extends Exception {

    // Constructor with error message
    public FlooringPersistenceException(String message) {
        super(message);
    }

    // Constructor with error message and original exception
    public FlooringPersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}