package com.wileyedge.flooringmastery.dto;

import java.math.BigDecimal;

/*
 * DTO = Data Transfer Object
 *
 * This class stores tax information for each state.
 * It is used to determine how much tax is applied to an order
 * based on the state the customer is located in.
 *
 * This class only stores data and contains no business logic.
 */
public class Tax {

    // State abbreviation (e.g. TX, CA)
    private String stateAbbreviation;

    // Full state name (e.g. Texas, California)
    private String stateName;

    // Tax rate percentage for the state
    // Example: 6.25
    private BigDecimal taxRate;

    /*
     * Empty constructor
     *
     * Used so Java can create an empty object first
     * and populate it later using setters.
     */
    public Tax() {
    }

    // ===== GETTERS AND SETTERS =====
    // Getters return values
    // Setters update values

    // Return state abbreviation
    public String getStateAbbreviation() {
        return stateAbbreviation;
    }

    // Update state abbreviation
    public void setStateAbbreviation(String stateAbbreviation) {
        this.stateAbbreviation = stateAbbreviation;
    }

    // Return full state name
    public String getStateName() {
        return stateName;
    }

    // Update full state name
    public void setStateName(String stateName) {
        this.stateName = stateName;
    }

    // Return tax rate percentage
    public BigDecimal getTaxRate() {
        return taxRate;
    }

    // Update tax rate percentage
    public void setTaxRate(BigDecimal taxRate) {
        this.taxRate = taxRate;
    }
}