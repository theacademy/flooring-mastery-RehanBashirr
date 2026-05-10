package com.wileyedge.flooringmastery.service;

import com.wileyedge.flooringmastery.dao.OrderDao;
import com.wileyedge.flooringmastery.dao.OrderDaoFileImpl;
import com.wileyedge.flooringmastery.dao.ProductDao;
import com.wileyedge.flooringmastery.dao.ProductDaoFileImpl;
import com.wileyedge.flooringmastery.dao.TaxDao;
import com.wileyedge.flooringmastery.dao.TaxDaoFileImpl;
import com.wileyedge.flooringmastery.dto.Order;
import com.wileyedge.flooringmastery.exceptions.FlooringMasterDataValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Unit tests for FlooringServiceImpl.
 *
 * These tests check:
 * - order calculations
 * - adding valid orders
 * - validation rules
 * - error handling
 */
public class FlooringServiceImplTest {

    // Service object being tested
    private FlooringService service;

    @BeforeEach
    public void setUp() {

        // Create DAO objects used by service layer
        OrderDao orderDao = new OrderDaoFileImpl();
        ProductDao productDao = new ProductDaoFileImpl();
        TaxDao taxDao = new TaxDaoFileImpl();

        // Create service object and inject dependencies
        service = new FlooringServiceImpl(
                orderDao,
                productDao,
                taxDao);
    }

    // Tests that order calculations work correctly
    @Test
    public void testCalculateOrder() throws Exception {

        // Create sample order
        Order order = new Order();

        order.setCustomerName("Test Customer");
        order.setState("TX");
        order.setProductType("Tile");
        order.setArea(new BigDecimal("200"));

        // Run calculation logic
        service.calculateOrder(order);

        // Verify calculated values were set
        assertNotNull(order.getMaterialCost());
        assertNotNull(order.getLaborCost());
        assertNotNull(order.getTax());
        assertNotNull(order.getTotal());
    }

    // Tests adding a valid order
    @Test
    public void testAddOrder() throws Exception {

        // Create valid test order
        Order order = new Order();

        order.setCustomerName("Test Customer");
        order.setState("TX");
        order.setProductType("Tile");
        order.setArea(new BigDecimal("200"));

        // Add order through service layer
        Order addedOrder = service.addOrder(
                LocalDate.now().plusDays(1),
                order);

        // Verify order was added successfully
        assertNotNull(addedOrder);

        // Verify customer name matches expected value
        assertEquals("Test Customer",
                addedOrder.getCustomerName());
    }

    // Tests customer name validation rule
    @Test
    public void testAddOrderInvalidName() {

        // Create order with invalid name
        Order order = new Order();

        order.setCustomerName("@@@");
        order.setState("TX");
        order.setProductType("Tile");
        order.setArea(new BigDecimal("200"));

        // Verify validation exception is thrown
        assertThrows(
                FlooringMasterDataValidationException.class,
                () -> service.addOrder(
                        LocalDate.now().plusDays(1),
                        order));
    }

    // Tests invalid state validation
    @Test
    public void testAddOrderInvalidState() {

        // Create order with invalid state
        Order order = new Order();

        order.setCustomerName("Test Customer");
        order.setState("ZZ");
        order.setProductType("Tile");
        order.setArea(new BigDecimal("200"));

        // Verify validation exception is thrown
        assertThrows(
                FlooringMasterDataValidationException.class,
                () -> service.addOrder(
                        LocalDate.now().plusDays(1),
                        order));
    }

    // Tests minimum area validation rule
    @Test
    public void testAddOrderInvalidArea() {

        // Create order with area below minimum
        Order order = new Order();

        order.setCustomerName("Test Customer");
        order.setState("TX");
        order.setProductType("Tile");
        order.setArea(new BigDecimal("50"));

        // Verify validation exception is thrown
        assertThrows(
                FlooringMasterDataValidationException.class,
                () -> service.addOrder(
                        LocalDate.now().plusDays(1),
                        order));
    }
}