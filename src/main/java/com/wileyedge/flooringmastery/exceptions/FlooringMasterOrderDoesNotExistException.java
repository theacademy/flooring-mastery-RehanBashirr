package com.wileyedge.flooringmastery.exceptions;

/*
 * Custom exception used when an order cannot be found.
 *
 * Examples:
 * - editing a non-existing order
 * - removing a non-existing order
 * - searching for an invalid order number
 */
public class FlooringMasterOrderDoesNotExistException extends Exception {

    /*
     * Constructor used to send an error message.
     */
    public FlooringMasterOrderDoesNotExistException(String message) {

        // Sends message to parent Exception class
        super(message);
    }

    /*
     * Constructor used to send:
     * - error message
     * - original exception cause
     */
    public FlooringMasterOrderDoesNotExistException(String message, Throwable cause) {

        // Sends message and cause to parent Exception class
        super(message, cause);
    }
}