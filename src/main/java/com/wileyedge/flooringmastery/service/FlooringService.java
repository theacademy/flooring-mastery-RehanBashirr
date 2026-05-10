package com.wileyedge.flooringmastery.service;

import com.wileyedge.flooringmastery.dao.FlooringPersistenceException;
import com.wileyedge.flooringmastery.dto.Order;
import com.wileyedge.flooringmastery.dto.Product;
import com.wileyedge.flooringmastery.exceptions.FlooringMasterDataValidationException;
import com.wileyedge.flooringmastery.exceptions.FlooringMasterOrderDoesNotExistException;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/*
 * Service layer interface.
 *
 * The service layer contains business logic and
 * sits between the controller and DAO layers.
 *
 * Responsibilities:
 * - validation
 * - calculations
 * - order management
 * - calling DAO methods
 */
public interface FlooringService {

    /*
     * Gets all orders for a specific date.
     */
    Map<Integer, Order> getOrdersByDate(LocalDate date)
            throws FlooringPersistenceException;

    /*
     * Adds a new order.
     */
    Order addOrder(LocalDate date, Order order)
            throws FlooringPersistenceException,
            FlooringMasterDataValidationException;

    /*
     * Edits an existing order.
     */
    Order editOrder(LocalDate date, Order order)
            throws FlooringPersistenceException,
            FlooringMasterOrderDoesNotExistException,
            FlooringMasterDataValidationException;

    /*
     * Removes an order.
     */
    Order removeOrder(LocalDate date, int orderNumber)
            throws FlooringPersistenceException,
            FlooringMasterOrderDoesNotExistException;

    /*
     * Finds one order by date and order number.
     */
    Order getOrder(LocalDate date, int orderNumber)
            throws FlooringPersistenceException,
            FlooringMasterOrderDoesNotExistException;

    /*
     * Returns all available products.
     */
    List<Product> getAllProducts()
            throws FlooringPersistenceException;

    /*
     * Calculates all order costs:
     * - material cost
     * - labor cost
     * - tax
     * - total
     */
    void calculateOrder(Order order)
            throws FlooringPersistenceException,
            FlooringMasterDataValidationException;

    /*
     * Exports all order data into one file.
     */
    void exportAllData()
            throws FlooringPersistenceException;
}