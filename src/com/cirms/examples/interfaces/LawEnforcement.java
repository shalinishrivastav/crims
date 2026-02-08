package com.cirms.examples.interfaces;

/**
 * Interface for law enforcement entities
 * Demonstrates how interfaces work in Java
 */
public interface LawEnforcement {
    
    // Constants in interfaces are implicitly public, static, and final
    String AUTHORITY = "Police Department";
    
    // Abstract methods - no implementation, just signatures
    // Methods in interfaces are implicitly public and abstract
    void investigateCrime(String crimeDescription);
    
    void arrestSuspect(String suspectName);
    
    boolean hasJurisdiction(String location);
    
    // Default method (Java 8+) - provides a default implementation
    default String getAgencyName() {
        return AUTHORITY;
    }
    
    // Static method (Java 8+) - belongs to the interface, not instances
    static String getLawEnforcementCode() {
        return "LE-AUTH-1";
    }
} 