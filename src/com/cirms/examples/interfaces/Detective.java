package com.cirms.examples.interfaces;

/**
 * Detective class implementing the LawEnforcement interface
 * Demonstrates how classes implement interfaces in Java
 */
public class Detective implements LawEnforcement {
    private String name;
    private String badgeNumber;
    private String[] jurisdictionAreas;
    
    // Constructor
    public Detective(String name, String badgeNumber, String[] jurisdictionAreas) {
        this.name = name;
        this.badgeNumber = badgeNumber;
        this.jurisdictionAreas = jurisdictionAreas;
    }
    
    // Implementation of interface methods
    @Override
    public void investigateCrime(String crimeDescription) {
        System.out.println("Detective " + name + " (Badge #" + badgeNumber + 
                          ") is investigating: " + crimeDescription);
    }
    
    @Override
    public void arrestSuspect(String suspectName) {
        System.out.println("Detective " + name + " is arresting suspect: " + suspectName);
    }
    
    @Override
    public boolean hasJurisdiction(String location) {
        if (location == null || location.trim().isEmpty()) {
            return false;
        }
        
        for (String area : jurisdictionAreas) {
            if (location.toLowerCase().contains(area.toLowerCase())) {
                return true;
            }
        }
        
        return false;
    }
    
    // Override default method from interface
    @Override
    public String getAgencyName() {
        return "Homicide Division - " + LawEnforcement.AUTHORITY;
    }
    
    // Detective-specific methods
    public void reviewEvidence(String evidence) {
        System.out.println("Detective " + name + " is reviewing evidence: " + evidence);
    }
    
    public void interrogateSuspect(String suspectName) {
        System.out.println("Detective " + name + " is interrogating " + suspectName);
    }
    
    // Getter methods
    public String getName() {
        return name;
    }
    
    public String getBadgeNumber() {
        return badgeNumber;
    }
    
    public String[] getJurisdictionAreas() {
        return jurisdictionAreas.clone(); // Return a copy to prevent modification
    }
    
    @Override
    public String toString() {
        return "Detective [name=" + name + ", badge=" + badgeNumber + "]";
    }
} 