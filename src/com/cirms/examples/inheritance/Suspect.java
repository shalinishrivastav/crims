package com.cirms.examples.inheritance;

import java.util.ArrayList;
import java.util.List;

/**
 * Suspect class that extends Person
 * Demonstrates inheritance and polymorphism
 */
public class Suspect extends Person {
    private List<String> aliases;
    private List<String> knownCrimes;
    private boolean isWanted;
    private int dangerLevel; // 1-10 scale
    
    // Constructor
    public Suspect(String firstName, String lastName, int age) {
        super(firstName, lastName, age);
        this.aliases = new ArrayList<>();
        this.knownCrimes = new ArrayList<>();
        this.isWanted = false;
        this.dangerLevel = 1; // Default danger level
    }
    
    // Constructor overloading
    public Suspect(String firstName, String lastName, int age, boolean isWanted, int dangerLevel) {
        this(firstName, lastName, age);
        this.isWanted = isWanted;
        this.dangerLevel = dangerLevel;
    }
    
    // Implementation of the abstract method from Person
    @Override
    public String getRole() {
        return "Criminal Suspect";
    }
    
    // Override toString method
    @Override
    public String toString() {
        return "Suspect [name=" + getFullName() + ", age=" + age + 
               ", wanted=" + isWanted + ", danger level=" + dangerLevel + 
               ", known crimes=" + knownCrimes.size() + "]";
    }
    
    // Add an alias
    public void addAlias(String alias) {
        aliases.add(alias);
    }
    
    // Add a crime
    public void addCrime(String crime) {
        knownCrimes.add(crime);
        
        // Recalculate danger level based on number of crimes
        updateDangerLevel();
    }
    
    // Update danger level based on number of crimes
    private void updateDangerLevel() {
        int crimeCount = knownCrimes.size();
        
        // Simple logic: more crimes = higher danger
        if (crimeCount > 5) {
            dangerLevel = 10; // Max danger
        } else if (crimeCount > 0) {
            dangerLevel = 1 + crimeCount; // 2-6 danger level
        } else {
            dangerLevel = 1; // Min danger
        }
    }
    
    // Suspect-specific methods
    public boolean matchesAlias(String name) {
        // Check if the name matches the real name or any aliases
        if (getFullName().equalsIgnoreCase(name)) {
            return true;
        }
        
        for (String alias : aliases) {
            if (alias.equalsIgnoreCase(name)) {
                return true;
            }
        }
        
        return false;
    }
    
    public String getDangerDescription() {
        if (dangerLevel >= 8) {
            return "Extremely Dangerous";
        } else if (dangerLevel >= 5) {
            return "Dangerous";
        } else if (dangerLevel >= 3) {
            return "Moderate Risk";
        } else {
            return "Low Risk";
        }
    }
    
    // Getter and setter methods
    public List<String> getAliases() {
        return new ArrayList<>(aliases); // Return a copy to prevent modification
    }
    
    public List<String> getKnownCrimes() {
        return new ArrayList<>(knownCrimes); // Return a copy to prevent modification
    }
    
    public boolean isWanted() {
        return isWanted;
    }
    
    public void setWanted(boolean wanted) {
        this.isWanted = wanted;
    }
    
    public int getDangerLevel() {
        return dangerLevel;
    }
    
    public void setDangerLevel(int dangerLevel) {
        if (dangerLevel < 1) {
            this.dangerLevel = 1;
        } else if (dangerLevel > 10) {
            this.dangerLevel = 10;
        } else {
            this.dangerLevel = dangerLevel;
        }
    }
} 