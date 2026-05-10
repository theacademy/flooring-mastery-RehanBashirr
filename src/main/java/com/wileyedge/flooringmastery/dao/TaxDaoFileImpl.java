package com.wileyedge.flooringmastery.dao;

import com.wileyedge.flooringmastery.dto.Tax;

import java.io.BufferedReader; // Used to read files line by line
import java.io.FileReader; // Used to open files for reading
import java.io.IOException; // Handles file reading errors
import java.math.BigDecimal; // Used for accurate decimal values (tax rates)
import java.util.ArrayList; // Used to store multiple Tax objects in a list
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * File implementation of the TaxDao interface.
 *
 * This class reads tax data from Taxes.txt
 * and stores it in a Map.
 */
public class TaxDaoFileImpl implements TaxDao {

    // Path to the taxes file
    private final String TAX_FILE =
            "src/main/resources/Data/Taxes.txt";

    // Used to split file data
    private final String DELIMITER = ",";

    // Stores taxes using state abbreviation as key
    private final Map<String, Tax> taxes = new HashMap<>();

    /*
     * Returns tax information for a specific state.
     */
    @Override
    public Tax getTax(String stateAbbreviation)
            throws FlooringPersistenceException {

        // Loads tax data from file
        loadTaxes();

        // Returns matching state tax
        return taxes.get(stateAbbreviation.toUpperCase());
    }

    /*
     * Returns all tax information as a list.
     * // Can throw an exception if tax data fails to load
     */
    @Override
    public List<Tax> getAllTaxes()
            throws FlooringPersistenceException {

        // Loads tax data from file
        loadTaxes();

        // Converts map values into a list
        return new ArrayList<>(taxes.values());
    }

    /*
     * Reads tax data from the file and stores it in memory.
     */
    private void loadTaxes()
            throws FlooringPersistenceException {

        // Clears old data before reloading
        taxes.clear();

        // Opens the tax file for reading
        try (BufferedReader br = new BufferedReader(
                new FileReader(TAX_FILE))) {

            String currentLine;

            // Skips the header row
            br.readLine();

            // Read the file line by line until there are no more lines
            while ((currentLine = br.readLine()) != null) {

                // Splits line using commas
                String[] tokens = currentLine.split(DELIMITER);

                // Creates new Tax object
                Tax tax = new Tax();

                // Set state abbreviation using first value from the file line
                // Example: "TX"
                tax.setStateAbbreviation(tokens[0]);
                // Set full state name using second value
                // Example: "Texas"
                tax.setStateName(tokens[1]);
                // Set tax rate using third value
                // Convert the text value into BigDecimal for accurate decimals
                tax.setTaxRate(new BigDecimal(tokens[2]));

                // Stores tax object in map
                taxes.put(tax.getStateAbbreviation(), tax);
            }

        } catch (IOException e) {

            // Throws custom exception if file fails to load
            throw new FlooringPersistenceException(
                    "Could not load tax data.", e);
        }
    }
}