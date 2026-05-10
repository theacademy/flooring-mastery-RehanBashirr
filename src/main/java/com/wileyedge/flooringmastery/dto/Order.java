package com.wileyedge.flooringmastery.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/*
 * DTO = Data Transfer Object
 *
 * This class is used to store all information about a flooring order.
 * It only holds data (properties/fields) and does not contain business logic.
 */
public class Order {

    // Unique ID for the order
    private int orderNumber;

    // Customer's name
    private String customerName;

    // State abbreviation (example: TX, CA)
    private String state;

    // Tax percentage for the state
    private BigDecimal taxRate;

    // Product chosen (Wood, Tile, Carpet, etc.)
    private String productType;

    // Flooring area in square feet
    private BigDecimal area;

    // Material cost per square foot
    private BigDecimal costPerSquareFoot;

    // Labor cost per square foot
    private BigDecimal laborCostPerSquareFoot;

    // Total material cost
    // Formula: area * costPerSquareFoot
    private BigDecimal materialCost;

    // Total labour cost
    // Formula: area * laborCostPerSquareFoot
    private BigDecimal laborCost;

    // Tax amount for the order
    private BigDecimal tax;

    // Final total cost of the order
    // Includes material cost + labour cost + tax
    private BigDecimal total;

    // Date the order belongs to
    private LocalDate orderDate;

    /*
     * Empty constructor
     *
     * Needed so Java can create an empty Order object first
     * and then set values later using setters.
     */
    public Order() {
    }

    /*
     * Full constructor
     *
     * Allows creating a complete Order object in one step.
     */
    public Order(int orderNumber, String customerName, String state, BigDecimal taxRate,
                 String productType, BigDecimal area, BigDecimal costPerSquareFoot,
                 BigDecimal laborCostPerSquareFoot, BigDecimal materialCost,
                 BigDecimal laborCost, BigDecimal tax, BigDecimal total, LocalDate orderDate) {

        // "this" refers to the current object's fields

        this.orderNumber = orderNumber;
        this.customerName = customerName;
        this.state = state;
        this.taxRate = taxRate;
        this.productType = productType;
        this.area = area;
        this.costPerSquareFoot = costPerSquareFoot;
        this.laborCostPerSquareFoot = laborCostPerSquareFoot;
        this.materialCost = materialCost;
        this.laborCost = laborCost;
        this.tax = tax;
        this.total = total;
        this.orderDate = orderDate;
    }

    // ===== GETTERS AND SETTERS =====
    // Getters return data
    // Setters update/change data

    // Return the order number
    public int getOrderNumber() {
        return orderNumber;
    }

    // Update the order number
    public void setOrderNumber(int orderNumber) {
        this.orderNumber = orderNumber;
    }

    // Return customer name
    public String getCustomerName() {
        return customerName;
    }

    // Update customer name
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    // Return state abbreviation
    public String getState() {
        return state;
    }

    // Update state abbreviation
    public void setState(String state) {
        this.state = state;
    }

    // Return tax rate
    public BigDecimal getTaxRate() {
        return taxRate;
    }

    // Update tax rate
    public void setTaxRate(BigDecimal taxRate) {
        this.taxRate = taxRate;
    }

    // Return product type
    public String getProductType() {
        return productType;
    }

    // Update product type
    public void setProductType(String productType) {
        this.productType = productType;
    }

    // Return flooring area
    public BigDecimal getArea() {
        return area;
    }

    // Update flooring area
    public void setArea(BigDecimal area) {
        this.area = area;
    }

    // Return material cost per square foot
    public BigDecimal getCostPerSquareFoot() {
        return costPerSquareFoot;
    }

    // Update material cost per square foot
    public void setCostPerSquareFoot(BigDecimal costPerSquareFoot) {
        this.costPerSquareFoot = costPerSquareFoot;
    }

    // Return labour cost per square foot
    public BigDecimal getLaborCostPerSquareFoot() {
        return laborCostPerSquareFoot;
    }

    // Update labour cost per square foot
    public void setLaborCostPerSquareFoot(BigDecimal laborCostPerSquareFoot) {
        this.laborCostPerSquareFoot = laborCostPerSquareFoot;
    }

    // Return total material cost
    public BigDecimal getMaterialCost() {
        return materialCost;
    }

    // Update material cost
    public void setMaterialCost(BigDecimal materialCost) {
        this.materialCost = materialCost;
    }

    // Return total labour cost
    public BigDecimal getLaborCost() {
        return laborCost;
    }

    // Update labour cost
    public void setLaborCost(BigDecimal laborCost) {
        this.laborCost = laborCost;
    }

    // Return tax amount
    public BigDecimal getTax() {
        return tax;
    }

    // Update tax amount
    public void setTax(BigDecimal tax) {
        this.tax = tax;
    }

    // Return final total cost
    public BigDecimal getTotal() {
        return total;
    }

    // Update total cost
    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    // Return order date
    public LocalDate getOrderDate() {
        return orderDate;
    }

    // Update order date
    public void setOrderDate(LocalDate orderDate) {
        this.orderDate = orderDate;
    }
}