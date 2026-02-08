package com.cirms.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a Criminal record in the CIRMS system
 */
public class Criminal implements Serializable {
    private static final long serialVersionUID = 1L;
    
    // Constants for threat levels
    public static final String THREAT_HIGH = "High";
    public static final String THREAT_MEDIUM = "Medium";
    public static final String THREAT_LOW = "Low";
    
    // Basic identifiers
    private int id;
    private String firstName;
    private String lastName;
    private String gender;
    private Date dateOfBirth;
    private String nationalId;
    
    // Criminal profile
    private List<Crime> crimeHistory;
    private String threatLevel;
    private boolean convicted;
    private String lastKnownLocation;
    private String notes;
    
    // Additional identification info
    private Map<String, Object> additionalData;
    
    // Risk assessment data
    private Map<String, Object> riskData;
    
    // Constructor
    public Criminal() {
        this.crimeHistory = new ArrayList<>();
        this.additionalData = new HashMap<>();
        this.riskData = new HashMap<>();
    }
    
    public Criminal(int id, String firstName, String lastName, String gender, 
                   Date dateOfBirth, String nationalId) {
        this();
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.gender = gender;
        this.dateOfBirth = dateOfBirth;
        this.nationalId = nationalId;
        this.threatLevel = THREAT_LOW; // Default threat level
    }
    
    // Method to add a crime to history
    public void addCrime(Crime crime) {
        this.crimeHistory.add(crime);
        calculateThreatLevel(); // Recalculate threat level when adding a new crime
    }
    
    // Method overloading example - adding crime details directly
    public void addCrime(String crimeType, Date crimeDate, String location, String description) {
        Crime crime = new Crime(crimeType, crimeDate, location, description);
        addCrime(crime);
    }
    
    // Calculate threat level based on crime history
    private void calculateThreatLevel() {
        if (crimeHistory.isEmpty()) {
            this.threatLevel = THREAT_LOW;
            return;
        }
        
        int violentCrimes = 0;
        int seriousCrimes = 0;
        
        for (Crime crime : crimeHistory) {
            if (crime.isViolent()) {
                violentCrimes++;
            }
            if (crime.isSeriousCrime()) {
                seriousCrimes++;
            }
        }
        
        // Logic to determine threat level
        if (violentCrimes >= 2 || crimeHistory.size() >= 5) {
            this.threatLevel = THREAT_HIGH;
        } else if (violentCrimes >= 1 || seriousCrimes >= 2 || crimeHistory.size() >= 3) {
            this.threatLevel = THREAT_MEDIUM;
        } else {
            this.threatLevel = THREAT_LOW;
        }
        
        // Also consider risk data if available
        if (riskData != null && !riskData.isEmpty()) {
            // Violent history or escape risk can increase threat level
            Boolean violentHistory = (Boolean) riskData.getOrDefault("violentHistory", Boolean.FALSE);
            Boolean escapeRisk = (Boolean) riskData.getOrDefault("escapeRisk", Boolean.FALSE);
            
            if ((violentHistory || escapeRisk) && THREAT_LOW.equals(this.threatLevel)) {
                this.threatLevel = THREAT_MEDIUM;
            } else if (violentHistory && escapeRisk && THREAT_MEDIUM.equals(this.threatLevel)) {
                this.threatLevel = THREAT_HIGH;
            }
        }
    }
    
    // Check if this is a repeat offender (3 or more crimes)
    public boolean isRepeatOffender() {
        return crimeHistory.size() >= 3;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getFirstName() {
        return firstName;
    }
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    public String getGender() {
        return gender;
    }
    
    public void setGender(String gender) {
        this.gender = gender;
    }
    
    public Date getDateOfBirth() {
        return dateOfBirth;
    }
    
    public void setDateOfBirth(Date dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }
    
    public String getNationalId() {
        return nationalId;
    }
    
    public void setNationalId(String nationalId) {
        this.nationalId = nationalId;
    }
    
    public List<Crime> getCrimeHistory() {
        return crimeHistory;
    }
    
    public void setCrimeHistory(List<Crime> crimeHistory) {
        this.crimeHistory = crimeHistory;
        calculateThreatLevel(); // Recalculate threat level when setting crime history
    }
    
    public String getThreatLevel() {
        return threatLevel;
    }
    
    public boolean isConvicted() {
        return convicted;
    }
    
    public void setConvicted(boolean convicted) {
        this.convicted = convicted;
    }
    
    public String getLastKnownLocation() {
        return lastKnownLocation;
    }
    
    public void setLastKnownLocation(String lastKnownLocation) {
        this.lastKnownLocation = lastKnownLocation;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    public Map<String, Object> getAdditionalData() {
        return additionalData;
    }
    
    public void setAdditionalData(Map<String, Object> additionalData) {
        this.additionalData = additionalData;
    }
    
    public Map<String, Object> getRiskData() {
        return riskData;
    }
    
    public void setRiskData(Map<String, Object> riskData) {
        this.riskData = riskData;
        calculateThreatLevel(); // Recalculate threat level when risk data changes
    }
    
    // Helper methods to access common additional data
    public String getFingerprintId() {
        return (String) additionalData.getOrDefault("fingerprintId", "");
    }
    
    public String getAliases() {
        return (String) additionalData.getOrDefault("aliases", "");
    }
    
    public Integer getHeight() {
        return (Integer) additionalData.get("height");
    }
    
    public Integer getWeight() {
        return (Integer) additionalData.get("weight");
    }
    
    public String getEyeColor() {
        return (String) additionalData.getOrDefault("eyeColor", "");
    }
    
    public String getHairColor() {
        return (String) additionalData.getOrDefault("hairColor", "");
    }
    
    public String getDistinctiveMarks() {
        return (String) additionalData.getOrDefault("distinctiveMarks", "");
    }
    
    // Helper methods to access common risk data
    public boolean hasViolentHistory() {
        Boolean value = (Boolean) riskData.get("violentHistory");
        return value != null && value;
    }
    
    public boolean isEscapeRisk() {
        Boolean value = (Boolean) riskData.get("escapeRisk");
        return value != null && value;
    }
    
    public String getRiskNotes() {
        return (String) riskData.getOrDefault("riskNotes", "");
    }
    
    @Override
    public String toString() {
        return "Criminal [ID=" + id + ", Name=" + getFullName() + 
               ", Threat Level=" + threatLevel + 
               ", Crimes=" + crimeHistory.size() + 
               ", Convicted=" + convicted + "]";
    }
} 