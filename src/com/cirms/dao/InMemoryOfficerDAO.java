package com.cirms.dao;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

import com.cirms.exception.RecordNotFoundException;
import com.cirms.model.Officer;
import com.cirms.model.Detective;
import com.cirms.model.PatrolOfficer;
import com.cirms.model.ForensicSpecialist;

/**
 * Implementation of OfficerDAO that stores data in memory
 * using a HashMap, with serialization for persistence
 */
public class InMemoryOfficerDAO implements OfficerDAO {
    private Map<Integer, Officer> officers;
    private int nextId;
    
    public InMemoryOfficerDAO() {
        this.officers = new HashMap<>();
        this.nextId = 1;
    }
    
    @Override
    public int create(Officer officer) {
        // Assign ID if not already set
        if (officer.getId() <= 0) {
            officer.setId(nextId++);
        }
        
        officers.put(officer.getId(), officer);
        return officer.getId();
    }
    
    @Override
    public Officer read(int id) throws RecordNotFoundException {
        Officer officer = officers.get(id);
        if (officer == null) {
            throw new RecordNotFoundException(id);
        }
        return officer;
    }
    
    @Override
    public boolean update(Officer officer) throws RecordNotFoundException {
        if (!officers.containsKey(officer.getId())) {
            throw new RecordNotFoundException(officer.getId());
        }
        
        officers.put(officer.getId(), officer);
        return true;
    }
    
    @Override
    public boolean delete(int id) throws RecordNotFoundException {
        if (!officers.containsKey(id)) {
            throw new RecordNotFoundException(id);
        }
        
        officers.remove(id);
        return true;
    }
    
    @Override
    public List<Officer> getAll() {
        return new ArrayList<>(officers.values());
    }
    
    @Override
    public List<Officer> searchByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        String searchName = name.toLowerCase().trim();
        
        return officers.values().stream()
                .filter(o -> o.getFirstName().toLowerCase().contains(searchName) || 
                            o.getLastName().toLowerCase().contains(searchName))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Officer> filterByDepartment(String department) {
        if (department == null || department.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        String searchDept = department.toLowerCase().trim();
        
        return officers.values().stream()
                .filter(o -> o.getDepartment() != null && 
                           o.getDepartment().toLowerCase().contains(searchDept))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Officer> filterByRank(String rank) {
        if (rank == null || rank.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        String searchRank = rank.toLowerCase().trim();
        
        return officers.values().stream()
                .filter(o -> o.getRank() != null && 
                           o.getRank().toLowerCase().contains(searchRank))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Detective> getAllDetectives() {
        return officers.values().stream()
                .filter(o -> o instanceof Detective)
                .map(o -> (Detective) o)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<PatrolOfficer> getAllPatrolOfficers() {
        return officers.values().stream()
                .filter(o -> o instanceof PatrolOfficer)
                .map(o -> (PatrolOfficer) o)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<ForensicSpecialist> getAllForensicSpecialists() {
        return officers.values().stream()
                .filter(o -> o instanceof ForensicSpecialist)
                .map(o -> (ForensicSpecialist) o)
                .collect(Collectors.toList());
    }
    
    @Override
    public boolean saveToFile(String filename) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(filename))) {
            // Save the nextId counter
            oos.writeInt(nextId);
            
            // Save the number of officers
            oos.writeInt(officers.size());
            
            // Save each officer
            for (Officer officer : officers.values()) {
                oos.writeObject(officer);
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
            officers.clear();
            
            // Read the nextId counter
            nextId = ois.readInt();
            
            // Read the number of officers
            int count = ois.readInt();
            
            // Read each officer
            for (int i = 0; i < count; i++) {
                Officer officer = (Officer) ois.readObject();
                officers.put(officer.getId(), officer);
            }
            
            return true;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading from file: " + e.getMessage());
            return false;
        }
    }
    
    // Additional helper methods
    
    /**
     * Get statistics about officer ranks
     * @return Map of ranks to their counts
     */
    public Map<String, Integer> getRankStatistics() {
        Map<String, Integer> stats = new HashMap<>();
        
        officers.values().forEach(officer -> {
            String rank = officer.getRank();
            stats.put(rank, stats.getOrDefault(rank, 0) + 1);
        });
        
        return stats;
    }
    
    /**
     * Get statistics about officer departments
     * @return Map of departments to their counts
     */
    public Map<String, Integer> getDepartmentStatistics() {
        Map<String, Integer> stats = new HashMap<>();
        
        officers.values().forEach(officer -> {
            String department = officer.getDepartment();
            if (department != null && !department.isEmpty()) {
                stats.put(department, stats.getOrDefault(department, 0) + 1);
            }
        });
        
        return stats;
    }
    
    /**
     * Generate a simple report of officer statistics
     * @return The report as a String
     */
    public String generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("CIRMS Officer Statistics Report\n");
        report.append("================================\n\n");
        
        report.append("Total officers: ").append(officers.size()).append("\n");
        
        // Count by rank
        Map<String, Long> rankCounts = officers.values().stream()
                .collect(Collectors.groupingBy(Officer::getRank, Collectors.counting()));
        
        report.append("\nRank Distribution:\n");
        for (Map.Entry<String, Long> entry : rankCounts.entrySet()) {
            report.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }
        
        // Count by department
        Map<String, Long> deptCounts = officers.values().stream()
                .filter(o -> o.getDepartment() != null && !o.getDepartment().isEmpty())
                .collect(Collectors.groupingBy(Officer::getDepartment, Collectors.counting()));
        
        report.append("\nDepartment Distribution:\n");
        for (Map.Entry<String, Long> entry : deptCounts.entrySet()) {
            report.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }
        
        // Officer type statistics
        long detectiveCount = officers.values().stream()
                .filter(o -> o instanceof Detective).count();
        long patrolCount = officers.values().stream()
                .filter(o -> o instanceof PatrolOfficer).count();
        long forensicCount = officers.values().stream()
                .filter(o -> o instanceof ForensicSpecialist).count();
        long otherCount = officers.size() - detectiveCount - patrolCount - forensicCount;
        
        report.append("\nOfficer Type Distribution:\n");
        report.append("Detectives: ").append(detectiveCount).append("\n");
        report.append("Patrol Officers: ").append(patrolCount).append("\n");
        report.append("Forensic Specialists: ").append(forensicCount).append("\n");
        if (otherCount > 0) {
            report.append("Other Officers: ").append(otherCount).append("\n");
        }
        
        return report.toString();
    }
} 