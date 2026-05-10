package com.wileyedge.flooringmastery.dao;

import com.wileyedge.flooringmastery.dto.Tax;

import java.util.List;

/*
 * DAO interface for handling tax data.
 *
 * This interface is responsible for:
 * - loading tax information
 * - finding tax rates by state
 */
public interface TaxDao {

    /*
     * Gets tax information for a specific state.
     *
     * Example:
     * "TX" -> Texas tax information
     */
    Tax getTax(String stateAbbreviation)
            throws FlooringPersistenceException;

    /*
     * Returns a list of all available taxes/states.
     */
    List<Tax> getAllTaxes()
            throws FlooringPersistenceException;
}