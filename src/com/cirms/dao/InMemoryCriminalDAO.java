package com.cirms.dao;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

import com.cirms.exception.RecordNotFoundException;
import com.cirms.model.Criminal;

/**
 * Implementation of CriminalDAO that stores data in memory
 * using a HashMap, with serialization for persistence
 */
public class InMemoryCriminalDAO implements CriminalDAO {
    private Map<Integer, Criminal> criminals;
    private int nextId;
    
    public InMemoryCriminalDAO() {
        this.criminals = new HashMap<>();
        this.nextId = 1;
    }
    
    @Override
    public int create(Criminal criminal) {
        // Assign ID if not already set
        if (criminal.getId() <= 0) {
            criminal.setId(nextId++);
        }
        
        criminals.put(criminal.getId(), criminal);
        return criminal.getId();
    }
    
    @Override
    public Criminal read(int id) throws RecordNotFoundException {
        Criminal criminal = criminals.get(id);
        if (criminal == null) {
            throw new RecordNotFoundException(id);
        }
        return criminal;
    }
    
    @Override
    public boolean update(Criminal criminal) throws RecordNotFoundException {
        if (!criminals.containsKey(criminal.getId())) {
            throw new RecordNotFoundException(criminal.getId());
        }
        
        criminals.put(criminal.getId(), criminal);
        return true;
    }
    
    @Override
    public boolean delete(int id) throws RecordNotFoundException {
        if (!criminals.containsKey(id)) {
            throw new RecordNotFoundException(id);
        }
        
        criminals.remove(id);
        return true;
    }
    
    @Override
    public List<Criminal> getAll() {
        return new ArrayList<>(criminals.values());
    }
    
    @Override
    public List<Criminal> searchByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        String searchName = name.toLowerCase().trim();
        
        return criminals.values().stream()
                .filter(c -> c.getFirstName().toLowerCase().contains(searchName) || 
                            c.getLastName().toLowerCase().contains(searchName))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Criminal> filterByThreatLevel(String threatLevel) {
        if (threatLevel == null) {
            return new ArrayList<>();
        }
        
        return criminals.values().stream()
                .filter(c -> threatLevel.equals(c.getThreatLevel()))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Criminal> filterByConvictionStatus(boolean convicted) {
        return criminals.values().stream()
                .filter(c -> c.isConvicted() == convicted)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Criminal> filterByLocation(String location) {
        if (location == null || location.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        String searchLocation = location.toLowerCase().trim();
        
        return criminals.values().stream()
                .filter(c -> c.getLastKnownLocation() != null && 
                           c.getLastKnownLocation().toLowerCase().contains(searchLocation))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Criminal> findRepeatOffenders() {
        return criminals.values().stream()
                .filter(Criminal::isRepeatOffender)
                .collect(Collectors.toList());
    }
    
    @Override
    public boolean saveToFile(String filename) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(filename))) {
            // Save the nextId counter
            oos.writeInt(nextId);
            
            // Save the number of criminals
            oos.writeInt(criminals.size());
            
            // Save each criminal
            for (Criminal criminal : criminals.values()) {
                oos.writeObject(criminal);
            }
            
            return true;
        } catch (IOException e) {
            System.err.println("Error saving to file: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean loadFromFile(String filename) {
        File file = new File(filename);
        if (!file.exists() || !file.isFile()) {
            return false;
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(filename))) {
            // Clear current data
            criminals.clear();
            
            // Read the nextId counter
            nextId = ois.readInt();
            
            // Read the number of criminals
            int count = ois.readInt();
            
            // Read each criminal
            for (int i = 0; i < count; i++) {
                Criminal criminal = (Criminal) ois.readObject();
                criminals.put(criminal.getId(), criminal);
            }
            
            return true;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading from file: " + e.getMessage());
            return false;
        }
    }
    
    // Additional helper methods
    
    /**
     * Get crime statistics
     * @return Map of crime types to their counts
     */
    public Map<String, Integer> getCrimeStatistics() {
        Map<String, Integer> stats = new HashMap<>();
        
        criminals.values().forEach(criminal -> {
            criminal.getCrimeHistory().forEach(crime -> {
                String type = crime.getType();
                stats.put(type, stats.getOrDefault(type, 0) + 1);
            });
        });
        
        return stats;
    }
    
    /**
     * Generate a simple report of criminal statistics
     * @return The report as a String
     */
    public String generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("CIRMS Criminal Statistics Report\n");
        report.append("================================\n\n");
        
        report.append("Total criminals: ").append(criminals.size()).append("\n");
        
        // Count by threat level
        Map<String, Long> threatCounts = criminals.values().stream()
                .collect(Collectors.groupingBy(Criminal::getThreatLevel, Collectors.counting()));
        
        report.append("\nThreat Level Distribution:\n");
        for (Map.Entry<String, Long> entry : threatCounts.entrySet()) {
            report.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }
        
        // Conviction statistics
        long convictedCount = criminals.values().stream().filter(Criminal::isConvicted).count();
        report.append("\nConviction Status:\n");
        report.append("Convicted: ").append(convictedCount).append("\n");
        report.append("Not Convicted: ").append(criminals.size() - convictedCount).append("\n");
        
        // Repeat offenders
        long repeatOffenders = criminals.values().stream().filter(Criminal::isRepeatOffender).count();
        report.append("\nRepeat Offenders: ").append(repeatOffenders).append("\n");
        
        return report.toString();
    }
} 