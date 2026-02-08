package com.cirms.dao;

import java.util.List;
import com.cirms.model.Criminal;
import com.cirms.exception.RecordNotFoundException;

/**
 * Data Access Object Interface for Criminal records
 * Defines CRUD operations for Criminal management
 */
public interface CriminalDAO {
    
    /**
     * Create a new criminal record
     * @param criminal The criminal record to create
     * @return The ID of the created criminal record
     */
    int create(Criminal criminal);
    
    /**
     * Retrieve a criminal record by ID
     * @param id The ID of the criminal to retrieve
     * @return The criminal record
     * @throws RecordNotFoundException if the record with the given ID is not found
     */
    Criminal read(int id) throws RecordNotFoundException;
    
    /**
     * Update an existing criminal record
     * @param criminal The criminal record with updated information
     * @return true if update was successful, false otherwise
     * @throws RecordNotFoundException if the record with the given ID is not found
     */
    boolean update(Criminal criminal) throws RecordNotFoundException;
    
    /**
     * Delete a criminal record by ID
     * @param id The ID of the criminal record to delete
     * @return true if deletion was successful, false otherwise
     * @throws RecordNotFoundException if the record with the given ID is not found
     */
    boolean delete(int id) throws RecordNotFoundException;
    
    /**
     * Get all criminal records
     * @return List of all criminal records
     */
    List<Criminal> getAll();
    
    /**
     * Search for criminals by name (first or last)
     * @param name The name to search for
     * @return List of matching criminal records
     */
    List<Criminal> searchByName(String name);
    
    /**
     * Filter criminals by threat level
     * @param threatLevel The threat level to filter by
     * @return List of matching criminal records
     */
    List<Criminal> filterByThreatLevel(String threatLevel);
    
    /**
     * Filter criminals by conviction status
     * @param convicted The conviction status to filter by
     * @return List of matching criminal records
     */
    List<Criminal> filterByConvictionStatus(boolean convicted);
    
    /**
     * Filter criminals by location
     * @param location The location to filter by
     * @return List of matching criminal records
     */
    List<Criminal> filterByLocation(String location);
    
    /**
     * Find repeat offenders (with 3 or more crimes)
     * @return List of repeat offenders
     */
    List<Criminal> findRepeatOffenders();
    
    /**
     * Save all records to file
     * @param filename The filename to save to
     * @return true if save was successful, false otherwise
     */
    boolean saveToFile(String filename);
    
    /**
     * Load records from file
     * @param filename The filename to load from
     * @return true if load was successful, false otherwise
     */
    boolean loadFromFile(String filename);
} 