package com.cirms.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Represents a patrol officer in the CIRMS system
 */
public class PatrolOfficer extends Officer {
    private static final long serialVersionUID = 1L;
    
    private String patrolArea;
    private String vehicleId;
    private int arrestsMade;
    private List<String> specialTraining;
    private boolean onDuty;
    
    // Default constructor
    public PatrolOfficer() {
        super();
        setRank("Patrol Officer");
        this.patrolArea = "";
        this.vehicleId = "";
        this.arrestsMade = 0;
        this.specialTraining = new ArrayList<>();
        this.onDuty = false;
    }
    
    // Basic constructor
    public PatrolOfficer(int id, String firstName, String lastName, String badgeNumber, String patrolArea) {
        super(id, firstName, lastName, badgeNumber, "Patrol Officer");
        this.patrolArea = patrolArea;
        this.vehicleId = "";
        this.arrestsMade = 0;
        this.specialTraining = new ArrayList<>();
        this.onDuty = false;
    }
    
    // Full constructor
    public PatrolOfficer(int id, String firstName, String lastName, Date dateOfBirth, 
                      String gender, String address, String phoneNumber, String email,
                      String badgeNumber, String department, Date hireDate,
                      String patrolArea, String vehicleId, int arrestsMade, List<String> specialTraining) {
        super(id, firstName, lastName, dateOfBirth, gender, address, phoneNumber, 
              email, badgeNumber, "Patrol Officer", department, hireDate);
        this.patrolArea = patrolArea;
        this.vehicleId = vehicleId;
        this.arrestsMade = arrestsMade;
        this.specialTraining = specialTraining != null ? specialTraining : new ArrayList<>();
        this.onDuty = false;
    }
    
    // Getters and Setters
    public String getPatrolArea() {
        return patrolArea;
    }
    
    public void setPatrolArea(String patrolArea) {
        this.patrolArea = patrolArea;
    }
    
    public String getVehicleId() {
        return vehicleId;
    }
    
    public void setVehicleId(String vehicleId) {
        this.vehicleId = vehicleId;
    }
    
    public int getArrestsMade() {
        return arrestsMade;
    }
    
    public void setArrestsMade(int arrestsMade) {
        this.arrestsMade = arrestsMade;
    }
    
    public List<String> getSpecialTraining() {
        return specialTraining;
    }
    
    public void setSpecialTraining(List<String> specialTraining) {
        this.specialTraining = specialTraining;
    }
    
    public boolean isOnDuty() {
        return onDuty;
    }
    
    public void setOnDuty(boolean onDuty) {
        this.onDuty = onDuty;
    }
    
    /**
     * Add special training to the officer's profile
     * @param training The training to add
     * @return true if the training was added, false if it already exists
     */
    public boolean addSpecialTraining(String training) {
        if (!specialTraining.contains(training)) {
            return specialTraining.add(training);
        }
        return false;
    }
    
    /**
     * Record an arrest
     * @param criminal The criminal who was arrested
     * @return true if the arrest was recorded
     */
    public boolean recordArrest(Criminal criminal) {
        this.arrestsMade++;
        return true;
    }
    
    /**
     * Start duty shift
     * @return true if successfully started shift
     */
    public boolean startShift() {
        if (!onDuty) {
            onDuty = true;
            return true;
        }
        return false;
    }
    
    /**
     * End duty shift
     * @return true if successfully ended shift
     */
    public boolean endShift() {
        if (onDuty) {
            onDuty = false;
            return true;
        }
        return false;
    }
    
    /**
     * Check if officer has specific training
     * @param trainingType The training type to check
     * @return true if the officer has the specified training
     */
    public boolean hasTraining(String trainingType) {
        return specialTraining.contains(trainingType);
    }
    
    @Override
    public String toString() {
        return "Patrol Officer " + getFullName() + " (" + getBadgeNumber() + ") - " + patrolArea + 
               (onDuty ? " [On Duty]" : " [Off Duty]");
    }
} 