package com.wileyedge.flooringmastery.dao;

import com.wileyedge.flooringmastery.dto.Order; // Import the Order class so it can be used in this interface
import java.time.LocalDate; // Import LocalDate for working with order dates
import java.util.Map;

/*
 * Interface for managing order data.
 */
public interface OrderDao {

    // Gets all orders for a specific date
    Map<Integer, Order> getOrdersByDate(LocalDate date)
            throws FlooringPersistenceException;

    // Adds a new order
    Order addOrder(LocalDate date, Order order)
            throws FlooringPersistenceException;

    // Edits an existing order
    Order editOrder(LocalDate date, Order order)
            throws FlooringPersistenceException;

    // Removes an order
    Order removeOrder(LocalDate date, int orderNumber)
            throws FlooringPersistenceException;

    // Gets one order by date and order number
    Order getOrder(LocalDate date, int orderNumber)
            throws FlooringPersistenceException;

    // Gets the next available order number
    int getNextOrderNumber(LocalDate date)
            throws FlooringPersistenceException;

    // Exports all order data
    void exportAllData()
            throws FlooringPersistenceException;
}