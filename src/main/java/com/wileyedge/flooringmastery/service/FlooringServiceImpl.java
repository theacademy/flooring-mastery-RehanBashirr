package com.wileyedge.flooringmastery.service;

import com.wileyedge.flooringmastery.dao.FlooringPersistenceException;
import com.wileyedge.flooringmastery.dao.OrderDao;
import com.wileyedge.flooringmastery.dao.ProductDao;
import com.wileyedge.flooringmastery.dao.TaxDao;
import com.wileyedge.flooringmastery.dto.Order;
import com.wileyedge.flooringmastery.dto.Product;
import com.wileyedge.flooringmastery.dto.Tax;
import com.wileyedge.flooringmastery.exceptions.FlooringMasterDataValidationException;
import com.wileyedge.flooringmastery.exceptions.FlooringMasterOrderDoesNotExistException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/*
 * Service layer implementation.
 *
 * This class contains business logic for:
 * - validation
 * - calculations
 * - adding/editing/removing orders
 * - communicating with DAO classes
 */
public class FlooringServiceImpl implements FlooringService {
    // Regex rule:
    // Customer name can contain letters, numbers,
    // spaces, periods, and commas
    private static final String CUSTOMER_NAME_REGEX =
            "[a-zA-Z0-9 .,]+";
    private static final BigDecimal MINIMUM_AREA = new BigDecimal("100");
    private static final String ORDER_NOT_FOUND_MESSAGE = "Order does not exist.";

    // DAO objects used for accessing data
    private final OrderDao orderDao;
    private final ProductDao productDao;
    private final TaxDao taxDao;

    /*
     * Constructor injection.
     */
    public FlooringServiceImpl(OrderDao orderDao,
                               ProductDao productDao,
                               TaxDao taxDao) {

        this.orderDao = orderDao;
        this.productDao = productDao;
        this.taxDao = taxDao;
    }

    /*
     * Returns all orders for a specific date.
     */
    @Override
    public Map<Integer, Order> getOrdersByDate(LocalDate date)
            throws FlooringPersistenceException {

        return orderDao.getOrdersByDate(date);
    }

    /*
     * Adds a new order.
     */
    @Override
    public Order addOrder(LocalDate date, Order order)
            throws FlooringPersistenceException,
            FlooringMasterDataValidationException {

        // Validates order data
        validateOrder(order);

        // Generates next order number
        order.setOrderNumber(orderDao.getNextOrderNumber(date));

        // Calculates all order totals
        calculateOrder(order);

        // Saves order
        return orderDao.addOrder(date, order);
    }

    /*
     * Edits an existing order.
     */
    @Override
    public Order editOrder(LocalDate date, Order order)
            throws FlooringPersistenceException,
            FlooringMasterOrderDoesNotExistException,
            FlooringMasterDataValidationException {

        // Checks if order exists
        requireExistingOrder(date, order.getOrderNumber());

        // Validates edited order
        validateOrder(order);

        // Recalculates totals
        calculateOrder(order);

        // Saves updated order
        return orderDao.editOrder(date, order);
    }

    /*
     * Removes an order.
     */
    @Override
    public Order removeOrder(LocalDate date, int orderNumber)
            throws FlooringPersistenceException,
            FlooringMasterOrderDoesNotExistException {

        Order removed = orderDao.removeOrder(date, orderNumber);

        if (removed == null) {
            throw new FlooringMasterOrderDoesNotExistException(
                    ORDER_NOT_FOUND_MESSAGE);
        }

        return removed;
    }

    /*
     * Finds a single order.
     */
    @Override
    public Order getOrder(LocalDate date, int orderNumber)
            throws FlooringPersistenceException,
            FlooringMasterOrderDoesNotExistException {

        return requireExistingOrder(date, orderNumber);
    }

    /*
     * Returns all available products.
     */
    @Override
    public List<Product> getAllProducts()
            throws FlooringPersistenceException {

        return productDao.getAllProducts();
    }

    /*
     * Calculates:
     * - material cost
     * - labor cost
     * - tax
     * - total
     */
    @Override
    public void calculateOrder(Order order)
            throws FlooringPersistenceException,
            FlooringMasterDataValidationException {

        // Gets matching product
        Product product =
                productDao.getProduct(order.getProductType());

        // Gets matching state tax
        Tax tax =
                taxDao.getTax(order.getState());

        // Validates product
        if (product == null) {
            throw new FlooringMasterDataValidationException(
                    "Invalid product.");
        }

        // Validates state
        if (tax == null) {
            throw new FlooringMasterDataValidationException(
                    "Invalid state.");
        }

        // Sets tax rate
        order.setTaxRate(tax.getTaxRate());

        // Sets product pricing
        order.setCostPerSquareFoot(
                product.getCostPerSquareFoot());

        order.setLaborCostPerSquareFoot(
                product.getLaborCostPerSquareFoot());

        // Calculates material cost
        BigDecimal materialCost =
                order.getArea()
                        .multiply(order.getCostPerSquareFoot());

        // Calculates labor cost
        BigDecimal laborCost =
                order.getArea()
                        .multiply(order.getLaborCostPerSquareFoot());

        // Calculates tax amount
        BigDecimal taxAmount =
                materialCost.add(laborCost)
                        .multiply(order.getTaxRate()
                                .divide(new BigDecimal("100")));

        // Calculates total cost
        BigDecimal total =
                materialCost.add(laborCost).add(taxAmount);

        // Sets rounded values
        order.setMaterialCost(
                materialCost.setScale(2, RoundingMode.HALF_UP));

        order.setLaborCost(
                laborCost.setScale(2, RoundingMode.HALF_UP));

        order.setTax(
                taxAmount.setScale(2, RoundingMode.HALF_UP));

        order.setTotal(
                total.setScale(2, RoundingMode.HALF_UP));
    }

    /*
     * Validates order data before saving.
     */
    private void validateOrder(Order order)
            throws FlooringMasterDataValidationException {

        // Checks if order exists
        if (order == null) {

            throw new FlooringMasterDataValidationException(
                    "Order cannot be null.");
        }

        // Checks customer name
        if (order.getCustomerName() == null
                || order.getCustomerName().trim().isEmpty()) {

            throw new FlooringMasterDataValidationException(
                    "Customer name required.");
        }

        // Check if customer name matches the regex rule
        if (!order.getCustomerName()
                .matches(CUSTOMER_NAME_REGEX)) {

            // If invalid, throw a validation exception
            throw new FlooringMasterDataValidationException(
                    "Invalid customer name.");
        }

        // Checks area is entered
        if (order.getArea() == null) {

            throw new FlooringMasterDataValidationException(
                    "Area is required.");
        }

        // Minimum area check
        if (order.getArea()
                .compareTo(MINIMUM_AREA) < 0) {

            throw new FlooringMasterDataValidationException(
                    "Minimum area is 100 sq ft.");
        }
    }

    /*
     * Exports all order data.
     */
    @Override
    public void exportAllData()
            throws FlooringPersistenceException {

        orderDao.exportAllData();
    }

    private Order requireExistingOrder(LocalDate date, int orderNumber)
            throws FlooringPersistenceException,
            FlooringMasterOrderDoesNotExistException {
        Order order = orderDao.getOrder(date, orderNumber);
        if (order == null) {
            throw new FlooringMasterOrderDoesNotExistException(
                    ORDER_NOT_FOUND_MESSAGE);
        }
        return order;
    }
}