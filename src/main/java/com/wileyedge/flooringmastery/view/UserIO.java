package com.wileyedge.flooringmastery.view;

import java.math.BigDecimal;

/**
 * Handles all user input/output for the application.
 */
public interface UserIO {

    // Display message to user
    void print(String msg);

    // Read basic inputs
    String readString(String prompt);
    int readInt(String prompt);

    // Read integer with min/max validation
    int readInt(String prompt, int min, int max);

    // Read decimal values (e.g. money, area)
    BigDecimal readBigDecimal(String prompt);

    // Read decimal with min/max validation
    BigDecimal readBigDecimal(String prompt, BigDecimal min, BigDecimal max);
}