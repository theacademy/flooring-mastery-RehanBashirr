package com.wileyedge.flooringmastery.controller;

// Imports exception used for file/database persistence errors
import com.wileyedge.flooringmastery.dao.FlooringPersistenceException;

// Imports DTO/model classes
import com.wileyedge.flooringmastery.dto.Order;
import com.wileyedge.flooringmastery.dto.Product;

// Imports service layer classes/interfaces
import com.wileyedge.flooringmastery.service.*;

// Imports the view layer
import com.wileyedge.flooringmastery.view.FlooringView;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/*
 * Controller Layer
 *
 * The controller acts as the "manager" of the application.
 * It connects:
 *
 * View  <-->  Service Layer
 *
 * Responsibilities:
 * - Handles menu choices
 * - Controls application flow
 * - Calls service methods
 * - Calls view methods
 * - Handles exceptions
 */
public class FlooringController {

    // View object used for user input/output
    private final FlooringView view;

    // Service object used for business logic
    private final FlooringService service;


    public FlooringController(FlooringView view, FlooringService service) {
        this.view = view; // Stores the incoming view object inside the controller
        this.service = service;  // Stores the incoming service object inside the controller
    }

    /*
     * Main program loop
     *
     * Keeps showing the menu until the user chooses Quit.
     */
    public void run() {

        // Controls whether the application continues running
        boolean keepGoing = true;

        // Main application loop
        while (keepGoing) {

            try {

                // Display menu and get user's choice
                int choice = view.printMenuAndGetSelection();

                // Decide which method to run based on menu choice
                switch (choice) {

                    // Display orders
                    case 1:
                        displayOrders();
                        break;

                    // Add new order
                    case 2:
                        addOrder();
                        break;

                    // Edit existing order
                    case 3:
                        editOrder();
                        break;

                    // Remove existing order
                    case 4:
                        removeOrder();
                        break;

                    // Export all order data
                    case 5:
                        exportData();
                        break;

                    // Quit application
                    case 6:
                        keepGoing = false;
                        break;

                    // Invalid menu choice
                    default:
                        view.displayUnknownCommand();
                }

            } catch (Exception e) {

                // Handles any exception and displays error message to user
                view.displayErrorMessage(e.getMessage());
            }
        }

        // Displays goodbye message when application exits
        view.displayExitMessage();
    }

    /*
     * Displays all orders for a specific date
    // It does NOT handle errors itself — instead, it "throws" them upward
    // so the controller (run() method) can catch and handle them.
     */
    private void displayOrders() throws FlooringPersistenceException {

        // Show add order banner (VIEW layer: just displays text on screen)
        view.displayListAllOrdersBanner();

        // Ask user for order date
        LocalDate date = view.getOrderDate();

        // Get all orders for that date from service layer
        Map<Integer, Order> orders = service.getOrdersByDate(date);

        // Display orders to user
        view.displayOrders(orders);
    }

    /*
     * Adds a new order
     */
    private void addOrder() throws Exception {

        // VIEW: shows "Add Order" message
        view.displayAddOrderBanner();

        // VIEW: user enters a future date
        LocalDate date = view.getFutureOrderDate();

        // Create empty order object
        Order order = new Order();

        // Collect customer information from user
        order.setCustomerName(view.getCustomerName());

        // Get and set state
        order.setState(view.getState());

        // Retrieve all available products from service layer
        List<Product> products = service.getAllProducts();

        // Let user choose product type
        order.setProductType(view.getProductType(products));

        // Get area from user
        order.setArea(view.getArea());

        /*
         * Calculates:
         * - tax rate
         * - material cost
         * - labor cost
         * - tax
         * - total
         *
         * Business logic belongs in service layer
         */
        service.calculateOrder(order);

        /*
         * Confirm order before saving

    // VIEW: asks user "Do you want to place this order? (Y/N)"
         */
        if (view.confirmOrder()) {


            // SERVICE: saves order and returns the final saved version
            Order savedOrder = service.addOrder(date, order);

            // Display final saved order with real order number
            view.displayOrder(savedOrder);

            // Success message
            view.displaySuccessMessage("Order added successfully.");
        }
    }

    /*
     * Edits an existing order
     */
    private void editOrder() throws Exception {

        // Show edit banner
        view.displayEditOrderBanner();

        // Ask user for date
        LocalDate date = view.getOrderDate();

        // Ask user for order number
        int orderNumber = view.getOrderNumber();

        // SERVICE: retrieves an existing order from storage (via DAO/files) using the given date and order number,
// and stores it in the variable so it can be edited.
        Order existing = service.getOrder(date, orderNumber);

        /*
         * Create new edited order object
         *
         * Safer than modifying original object directly
         */
        Order editedOrder = new Order();

        // Keep same order number
        editedOrder.setOrderNumber(existing.getOrderNumber());


        // VIEW: shows current name, user can edit or keep it, then stores in editedOrder
        editedOrder.setCustomerName(
                view.getEditCustomerName(existing.getCustomerName())
        );

        // VIEW: shows current state, user can change or keep it
        editedOrder.setState(
                view.getEditState(existing.getState())
        );

        // Gets a list of all available products from the service layer (which reads from the products file via DAO)
// and stores them so the user can choose a product type.
        List<Product> products = service.getAllProducts();

        // VIEW: user selects product or keeps existing one
        editedOrder.setProductType(
                view.getEditProductType(existing.getProductType(), products)
        );

        editedOrder.setArea(
                view.getEditArea(existing.getArea())
        );


        // SERVICE: recalculates tax, costs, and total if anything changed
        service.calculateOrder(editedOrder);

        // Display edited order summary
        view.displayOrder(editedOrder);

        // Ask user to confirm changes
        if (view.confirmOrder()) {

            // Save updated order
            service.editOrder(date, editedOrder);

            // Success message
            view.displaySuccessMessage("Order edited successfully.");
        }
    }

    /*
     * Removes an existing order
     */
    private void removeOrder() throws Exception {

        // Show remove order banner
        view.displayRemoveOrderBanner();

        // Get order date from user
        LocalDate date = view.getOrderDate();

        // Get order number from user
        int orderNumber = view.getOrderNumber();

        // Retrieve order to display before deletion
        Order order = service.getOrder(date, orderNumber);

        // Display order details
        view.displayOrder(order);

        // Ask user for confirmation
        if (view.confirmOrder()) {

            // Remove order through service layer
            service.removeOrder(date, orderNumber);

            // Success message
            view.displaySuccessMessage("Order removed successfully.");
        }
    }

    /*
     * Exports all order data into a single file.
     */
    private void exportData() throws FlooringPersistenceException {

        // Show export banner
        view.displayExportAllDataBanner();

        // Call service layer export method
        service.exportAllData();

        // Display success message
        view.displaySuccessMessage("Data exported successfully.");
    }
}