package com.wileyedge.flooringmastery.dto;

import java.math.BigDecimal;

/*
 * DTO = Data Transfer Object
 *
 * This class stores information about a flooring product.
 * Example products:
 * - Wood
 * - Tile
 * - Carpet
 *
 * The class only stores data and contains no business logic.
 */
public class Product {

    // Name/type of flooring product
    private String productType;

    // Material cost per square foot
    // Example: $5.15 per sq ft
    private BigDecimal costPerSquareFoot;

    // Labor cost per square foot
    // Example: $4.75 per sq ft
    private BigDecimal laborCostPerSquareFoot;

    /*
     * Empty constructor
     *
     * Allows Java to create an empty Product object first
     * and set values later using setters.
     */
    public Product() {
    }

    // ===== GETTERS AND SETTERS =====
    // Getters return data
    // Setters update/change data

    // Return product type/name
    public String getProductType() {
        return productType;
    }

    // Update product type/name
    public void setProductType(String productType) {
        this.productType = productType;
    }

    // Return material cost per square foot
    public BigDecimal getCostPerSquareFoot() {
        return costPerSquareFoot;
    }

    // Update material cost per square foot
    public void setCostPerSquareFoot(BigDecimal costPerSquareFoot) {
        this.costPerSquareFoot = costPerSquareFoot;
    }

    // Return labor cost per square foot
    public BigDecimal getLaborCostPerSquareFoot() {
        return laborCostPerSquareFoot;
    }

    // Update labor cost per square foot
    public void setLaborCostPerSquareFoot(BigDecimal laborCostPerSquareFoot) {
        this.laborCostPerSquareFoot = laborCostPerSquareFoot;
    }
}