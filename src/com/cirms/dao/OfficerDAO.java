package com.cirms.dao;

import java.util.List;
import com.cirms.model.Officer;
import com.cirms.model.Detective;
import com.cirms.model.PatrolOfficer;
import com.cirms.model.ForensicSpecialist;
import com.cirms.exception.RecordNotFoundException;

/**
 * Data Access Object Interface for Officer records
 * Defines CRUD operations for Officer management
 */
public interface OfficerDAO {
    
    /**
     * Create a new officer record
     * @param officer The officer record to create
     * @return The ID of the created officer record
     */
    int create(Officer officer);
    
    /**
     * Retrieve an officer record by ID
     * @param id The ID of the officer to retrieve
     * @return The officer record
     * @throws RecordNotFoundException if the record with the given ID is not found
     */
    Officer read(int id) throws RecordNotFoundException;
    
    /**
     * Update an existing officer record
     * @param officer The officer record with updated information
     * @return true if update was successful, false otherwise
     * @throws RecordNotFoundException if the record with the given ID is not found
     */
    boolean update(Officer officer) throws RecordNotFoundException;
    
    /**
     * Delete an officer record by ID
     * @param id The ID of the officer record to delete
     * @return true if deletion was successful, false otherwise
     * @throws RecordNotFoundException if the record with the given ID is not found
     */
    boolean delete(int id) throws RecordNotFoundException;
    
    /**
     * Get all officer records
     * @return List of all officer records
     */
    List<Officer> getAll();
    
    /**
     * Search for officers by name (first or last)
     * @param name The name to search for
     * @return List of matching officer records
     */
    List<Officer> searchByName(String name);
    
    /**
     * Filter officers by department
     * @param department The department to filter by
     * @return List of matching officer records
     */
    List<Officer> filterByDepartment(String department);
    
    /**
     * Filter officers by rank
     * @param rank The rank to filter by
     * @return List of matching officer records
     */
    List<Officer> filterByRank(String rank);
    
    /**
     * Get all detectives
     * @return List of all detective records
     */
    List<Detective> getAllDetectives();
    
    /**
     * Get all patrol officers
     * @return List of all patrol officer records
     */
    List<PatrolOfficer> getAllPatrolOfficers();
    
    /**
     * Get all forensic specialists
     * @return List of all forensic specialist records
     */
    List<ForensicSpecialist> getAllForensicSpecialists();
    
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