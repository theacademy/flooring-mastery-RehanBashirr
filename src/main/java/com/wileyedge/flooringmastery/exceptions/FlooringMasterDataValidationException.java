package com.wileyedge.flooringmastery.exceptions;

/*
 * Custom exception used for validation errors.
 *
 * Thrown when user input breaks business rules.
 *
 * Examples:
 * - blank customer name
 * - invalid state
 * - invalid product
 * - area below 100 sq ft
 */
public class FlooringMasterDataValidationException extends Exception {

    /*
     * Constructor used to send an error message.
     */
    public FlooringMasterDataValidationException(String message) {

        // Sends message to parent Exception class
        super(message);
    }

    /*
     * Constructor used to send:
     * - error message
     * - original exception cause
     */
    public FlooringMasterDataValidationException(String message, Throwable cause) {

        // Sends message and cause to parent Exception class
        super(message, cause);
    }
}