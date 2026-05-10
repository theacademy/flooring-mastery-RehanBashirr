package com.wileyedge.flooringmastery.dao;

import com.wileyedge.flooringmastery.dto.Product;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;

/*
 * File implementation of the ProductDao interface.
 *
 * This class reads product data from Products.txt
 * and stores it in a Map.
 */
public class ProductDaoFileImpl implements ProductDao {

    // Path to products file
    private final String PRODUCT_FILE =
            "src/main/resources/Data/Products.txt";

    // comma-separated data
    private final String DELIMITER = ",";

    // Stores products using product type as key
    private final Map<String, Product> products = new HashMap<>();

    /*
     * Returns a product using the product type.
     */
    @Override
    public Product getProduct(String productType)
            throws FlooringPersistenceException {

        // Loads product data from file
        loadProducts();

        // Prevents null errors
        if (productType == null) {
            return null;
        }

        // Clean the input (remove spaces, make uppercase)
        // Then look up the product in the map and return it
        return products.get(productType.trim().toUpperCase(Locale.US));
    }

    /*
     * Returns all available products.
     */
    @Override
    public List<Product> getAllProducts()
            throws FlooringPersistenceException {

        // Loads product data from file
        loadProducts();

        // Converts map values into a list
        return new ArrayList<>(products.values());
    }

    /*
     * Reads product data from file and stores it in memory.
     */
    private void loadProducts()
            throws FlooringPersistenceException {

        // If already loaded, skip reload
        if (!products.isEmpty()) {
            return;
        }

        // Opens products file for reading
        try (BufferedReader br = new BufferedReader(
                new FileReader(PRODUCT_FILE))) {

            // Skips header row
            br.readLine();

            String currentLine;

            // Reads each line until end of file
            while ((currentLine = br.readLine()) != null) {

                // Splits line into tokens
                String[] tokens = currentLine.split(DELIMITER);

                // Creates Product object
                Product product = new Product();

                // Sets product fields
                product.setProductType(tokens[0]);
                product.setCostPerSquareFoot(new BigDecimal(tokens[1]));
                product.setLaborCostPerSquareFoot(new BigDecimal(tokens[2]));

                // Stores product in map
                products.put(
                        product.getProductType()
                                .trim()
                                .toUpperCase(Locale.US),
                        product);
            }

        } catch (IOException e) {

            // Throws custom exception if file fails
            throw new FlooringPersistenceException(
                    "Could not load product data.", e);
        }
    }
}