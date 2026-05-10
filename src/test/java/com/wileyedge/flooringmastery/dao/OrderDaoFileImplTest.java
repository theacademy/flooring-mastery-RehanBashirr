package com.wileyedge.flooringmastery.dao;

import com.wileyedge.flooringmastery.dto.Order;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Unit tests for OrderDaoFileImpl.
 *
 * These tests check that:
 * - orders can be added and retrieved
 * - orders can be removed
 * - DAO correctly reads/writes order data
 */
public class OrderDaoFileImplTest {

    // DAO object being tested
    private OrderDao testDao;

    // Future test date used for creating temporary order files
    private final LocalDate TEST_DATE = LocalDate.now().plusDays(30);

    @BeforeEach
    public void setUp() {

        // Runs before each test
        // Creates fresh DAO object for testing
        testDao = new OrderDaoFileImpl();
    }

    @AfterEach
    public void tearDown() {

        // Runs after each test
        // Deletes temporary test file to keep tests clean
        String fileName = "src/main/resources/Orders/Orders_"
                + TEST_DATE.format(
                java.time.format.DateTimeFormatter
                        .ofPattern("MMddyyyy"))
                + ".txt";

        new File(fileName).delete();
    }

    /*
     * Helper method:
     * creates a sample Order object for testing
     */
    private Order buildOrder(int orderNumber) {

        Order order = new Order();

        // Set test order data
        order.setOrderNumber(orderNumber);
        order.setCustomerName("Test Customer");
        order.setState("TX");
        order.setTaxRate(new BigDecimal("4.45"));
        order.setProductType("Tile");
        order.setArea(new BigDecimal("200.00"));
        order.setCostPerSquareFoot(new BigDecimal("3.50"));
        order.setLaborCostPerSquareFoot(new BigDecimal("4.15"));
        order.setMaterialCost(new BigDecimal("700.00"));
        order.setLaborCost(new BigDecimal("830.00"));
        order.setTax(new BigDecimal("68.09"));
        order.setTotal(new BigDecimal("1598.09"));

        return order;
    }

    @Test
    public void testAddGetOrder() throws Exception {

        // Create sample test order
        Order order = buildOrder(1);

        // Add order to DAO
        testDao.addOrder(TEST_DATE, order);

        // Retrieve order from DAO
        Order fromDao = testDao.getOrder(TEST_DATE, 1);

        // Verify order exists
        assertNotNull(fromDao);

        // Verify all values were saved correctly
        assertEquals("Test Customer", fromDao.getCustomerName());
        assertEquals("TX", fromDao.getState());
        assertEquals(new BigDecimal("4.45"), fromDao.getTaxRate());
        assertEquals("Tile", fromDao.getProductType());
        assertEquals(new BigDecimal("200.00"), fromDao.getArea());
        assertEquals(new BigDecimal("3.50"), fromDao.getCostPerSquareFoot());
        assertEquals(new BigDecimal("4.15"), fromDao.getLaborCostPerSquareFoot());
        assertEquals(new BigDecimal("700.00"), fromDao.getMaterialCost());
        assertEquals(new BigDecimal("830.00"), fromDao.getLaborCost());
        assertEquals(new BigDecimal("68.09"), fromDao.getTax());
        assertEquals(new BigDecimal("1598.09"), fromDao.getTotal());
    }

    @Test
    public void testRemoveOrder() throws Exception {

        // Create sample order
        Order order = buildOrder(1);

        // Add order first
        testDao.addOrder(TEST_DATE, order);

        // Remove order from DAO
        Order removed = testDao.removeOrder(TEST_DATE, 1);

        // Verify removed order was returned
        assertNotNull(removed);

        // Try retrieving deleted order
        Order shouldBeNull = testDao.getOrder(TEST_DATE, 1);

        // Verify order no longer exists
        assertNull(shouldBeNull);
    }
}