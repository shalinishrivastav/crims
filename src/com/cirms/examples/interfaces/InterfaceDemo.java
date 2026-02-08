package com.cirms.examples.interfaces;

/**
 * Demo class to showcase interfaces in Java
 * Demonstrates implementing interfaces, multiple interface implementation,
 * default methods, and static methods
 */
public class InterfaceDemo {

    public static void main(String[] args) {
        System.out.println("Interface Demo");
        System.out.println("==============");
        
        // Create a Detective (implements LawEnforcement)
        Detective detective = new Detective(
            "Sarah Johnson", 
            "D-789", 
            new String[]{"Downtown", "West Side", "Harbor District"}
        );
        
        // Call interface methods
        System.out.println("\nLawEnforcement Interface Methods:");
        System.out.println("-----------------------------------");
        detective.investigateCrime("Robbery at First National Bank");
        detective.arrestSuspect("John Doe");
        
        // Check jurisdiction
        System.out.println("\nJurisdiction checks:");
        checkJurisdiction(detective, "Downtown Mall");
        checkJurisdiction(detective, "East Side Apartments");
        
        // Call default method
        System.out.println("\nDefault method from interface:");
        System.out.println("Agency Name: " + detective.getAgencyName());
        
        // Call static method from interface
        System.out.println("\nStatic method from interface:");
        System.out.println("Law Enforcement Code: " + LawEnforcement.getLawEnforcementCode());
        
        // Demonstrate multiple interface implementation
        System.out.println("\nMultiple Interface Implementation:");
        System.out.println("-----------------------------------");
        
        SpecialAgent agent = new SpecialAgent(
            "Alex Williams", 
            "SA-456", 
            new String[]{"National", "International"}
        );
        
        // Call methods from both interfaces
        agent.investigateCrime("International drug trafficking");
        agent.arrestSuspect("James Smith");
        agent.analyzeCriminalProfile("High-profile drug lord");
        
        // Using the object through different interface references
        System.out.println("\nUsing object through interface references:");
        
        LawEnforcement lawEnforcement = agent;  // Reference as LawEnforcement
        lawEnforcement.investigateCrime("Money laundering");
        
        Profiler profiler = agent;  // Reference as Profiler
        profiler.analyzeCriminalProfile("Serial offender pattern");
    }
    
    // Helper method to check jurisdiction
    private static void checkJurisdiction(LawEnforcement officer, String location) {
        if (officer.hasJurisdiction(location)) {
            System.out.println("Officer has jurisdiction in " + location);
        } else {
            System.out.println("Officer does NOT have jurisdiction in " + location);
        }
    }
}

/**
 * Another interface to demonstrate multiple interface implementation
 */
interface Profiler {
    void analyzeCriminalProfile(String profile);
    
    default String getSpecialty() {
        return "Criminal Profiling";
    }
}

/**
 * Class implementing multiple interfaces
 */
class SpecialAgent implements LawEnforcement, Profiler {
    private String name;
    private String badgeNumber;
    private String[] jurisdictionAreas;
    
    public SpecialAgent(String name, String badgeNumber, String[] jurisdictionAreas) {
        this.name = name;
        this.badgeNumber = badgeNumber;
        this.jurisdictionAreas = jurisdictionAreas;
    }
    
    @Override
    public void investigateCrime(String crimeDescription) {
        System.out.println("Special Agent " + name + " is investigating: " + crimeDescription);
    }
    
    @Override
    public void arrestSuspect(String suspectName) {
        System.out.println("Special Agent " + name + " is arresting: " + suspectName);
    }
    
    @Override
    public boolean hasJurisdiction(String location) {
        // Special agents have jurisdiction everywhere
        return true;
    }
    
    @Override
    public void analyzeCriminalProfile(String profile) {
        System.out.println("Special Agent " + name + " is analyzing profile: " + profile);
    }
    
    @Override
    public String getAgencyName() {
        return "Federal Bureau of Investigation";
    }
    
    @Override
    public String toString() {
        return "SpecialAgent [name=" + name + ", badge=" + badgeNumber + "]";
    }
} 