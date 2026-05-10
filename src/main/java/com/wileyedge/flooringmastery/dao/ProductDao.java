package com.wileyedge.flooringmastery.dao;
// Import the Product class (custom DTO used to represent a product like Wood, Tile, Carpet)
import com.wileyedge.flooringmastery.dto.Product;
import java.util.List;

// DAO interface for accessing product data
public interface ProductDao {

    // Get a single product using its product type
    // Example: "Wood" or "Tile"
    Product getProduct(String productType)
            throws FlooringPersistenceException;

    // Get a list of all available products
    List<Product> getAllProducts()
            throws FlooringPersistenceException;
}