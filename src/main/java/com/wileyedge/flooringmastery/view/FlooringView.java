package com.wileyedge.flooringmastery.view;

import com.wileyedge.flooringmastery.dto.Order;
import com.wileyedge.flooringmastery.dto.Product;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

public class FlooringView {
    private final UserIO io;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MM-dd-yyyy");
    private static final String CUSTOMER_NAME_REGEX = "[a-zA-Z0-9 .,]+";
    private static final BigDecimal MINIMUM_AREA = new BigDecimal("100");

    public FlooringView(UserIO io) {
        this.io = io;
    }

    // ===== MENU =====

    public int printMenuAndGetSelection() {
        io.print("* * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * *");
        io.print("* <<Flooring Program>>");
        io.print("* 1. Display Orders");
        io.print("* 2. Add an Order");
        io.print("* 3. Edit an Order");
        io.print("* 4. Remove an Order");
        io.print("* 5. Export All Data");
        io.print("* 6. Quit");
        io.print("* * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * *");
        return io.readInt("Select:", 1, 6);
    }



    public void displayAddOrderBanner() {
        io.print("=== Add an Order ===");
    }

    public void displayEditOrderBanner() {
        io.print("=== Edit an Order ===");
    }

    public void displayRemoveOrderBanner() {
        io.print("=== Remove an Order ===");
    }

    public void displayListAllOrdersBanner() {
        io.print("=== Display Orders ===");
    }

    public void displayExportAllDataBanner() {
        io.print("=== Export All Data ===");
    }

    public void displayExitMessage() {
        io.print("Good bye!");
    }

    public void displayUnknownCommand() {
        io.print("Unknown command. Please try again.");
    }

    public void displayErrorMessage(String errorMsg) {
        io.print("ERROR: " + errorMsg);
    }

    public void displaySuccessMessage(String message) {
        io.print("SUCCESS: " + message);
    }

    // ===== DATE INPUT =====

    public LocalDate getOrderDate() {

        // Keep asking until the user enters a valid date
        while (true) {

            try {

                // Read the user's input as a String (text)
                String dateStr = io.readString("Enter order date (MM-DD-YYYY):");

                // Convert the String into a LocalDate object
                // If the format is correct, return the date and end the method
                return LocalDate.parse(dateStr, DATE_FORMAT);

            } catch (DateTimeParseException e) {

                // If the user enters an invalid date,
                // show an error message instead of crashing
                io.print("Invalid date format. Please use MM-DD-YYYY.");
            }
        }
    }

    public LocalDate getFutureOrderDate() {
        while (true) {
            LocalDate date = getOrderDate();
            if (date.isAfter(LocalDate.now())) {
                return date;
            }
            io.print("Date must be in the future. Please try again.");
        }
    }

    // ===== ORDER NUMBER =====

    public int getOrderNumber() {
        return io.readInt("Enter order number:");
    }

    // ===== ADD ORDER INPUTS =====

    // Regex validation: spec requires only [a-zA-Z0-9 .,]
    public String getCustomerName() {
        while (true) {
            String name = io.readString("Enter customer name:");
            if (name != null && !name.trim().isEmpty()
                    && name.matches(CUSTOMER_NAME_REGEX)) {
                return name;
            }
            io.print("Name cannot be blank and may only contain letters, " +
                    "numbers, spaces, periods, and commas.");
        }
    }

    public String getState() {
        while (true) {
            String state = io.readString("Enter state abbreviation:");
            if (state != null && !state.trim().isEmpty()) {
                return state.toUpperCase();
            }
            io.print("State cannot be blank. Please try again.");
        }
    }

    public String getProductType(List<Product> products) {
        displayAvailableProducts(products);
        while (true) {
            String productType = io.readString("Enter product type:");
            if (productType != null && !productType.trim().isEmpty()) {
                return productType;
            }
            io.print("Product type cannot be blank. Please try again.");
        }
    }

    public BigDecimal getArea() {

        // Keep asking until the user enters a valid area
        while (true) {

            // Read area input from user
            BigDecimal area = io.readBigDecimal("Enter area (minimum 100 sq ft):");

            // Check if area meets minimum business rule (100 sq ft)
            if (area.compareTo(MINIMUM_AREA) >= 0) {
                return area; // valid input, return value
            }

            // If invalid, show error and repeat
            io.print("Area must be at least 100 sq ft. Please try again.");
        }
    }

    // ===== EDIT ORDER INPUTS =====
    // Pressing Enter keeps the existing value.
    // input.trim() applied before returning to avoid accidental whitespace.

    public String getEditCustomerName(String existingName) {
        while (true) {
            String input = io.readString("Enter customer name (" + existingName + "):");
            if (input == null || input.trim().isEmpty()) {
                return existingName;
            }
            String trimmed = input.trim();
            if (trimmed.matches(CUSTOMER_NAME_REGEX)) {
                return trimmed;
            }
            io.print("Name may only contain letters, numbers, spaces, periods, and commas.");
        }
    }

    public String getEditState(String existingState) {
        String input = io.readString("Enter state abbreviation (" + existingState + "):");
        if (input == null || input.trim().isEmpty()) {
            return existingState;
        }
        return input.trim().toUpperCase();
    }

    public String getEditProductType(String existingProductType, List<Product> products) {
        displayAvailableProducts(products);
        String input = io.readString("Enter product type (" + existingProductType + "):");
        if (input == null || input.trim().isEmpty()) {
            return existingProductType;
        }
        return input.trim();
    }

    public BigDecimal getEditArea(BigDecimal existingArea) {
        while (true) {
            String input = io.readString("Enter area (" + existingArea + " sq ft):");
            if (input == null || input.trim().isEmpty()) {
                return existingArea;
            }
            try {
                BigDecimal area = new BigDecimal(input.trim());
                if (area.compareTo(MINIMUM_AREA) >= 0) {
                    return area;
                }
                io.print("Area must be at least 100 sq ft. Please try again.");
            } catch (NumberFormatException e) {
                io.print("Invalid input. Please enter a decimal number.");
            }
        }
    }

    // ===== DISPLAY METHODS =====

    public void displayOrders(Map<Integer, Order> orders) {
        if (orders == null || orders.isEmpty()) {
            io.print("No orders found for that date.");
        } else {
            for (Order o : orders.values()) {
                displayOrder(o);
            }
        }
    }

    public void displayOrder(Order order) {
        io.print("Order #" + order.getOrderNumber()
                + " | " + order.getCustomerName()
                + " | " + order.getState()
                + " | " + order.getProductType()
                + " | Area: " + order.getArea()
                + " | Total: $" + order.getTotal());
    }


    public boolean confirmOrder() {
        while (true) {
            String input = io.readString("Confirm? (Y/N):");
            if ("Y".equalsIgnoreCase(input)) return true;
            if ("N".equalsIgnoreCase(input)) return false;
            io.print("Please enter Y or N.");
        }
    }

    private void displayAvailableProducts(List<Product> products) {
        io.print("Available products:");
        for (Product p : products) {
            io.print(p.getProductType() + " - $" + p.getCostPerSquareFoot()
                    + "/sqft material, $" + p.getLaborCostPerSquareFoot() + "/sqft labor");
        }
    }
}