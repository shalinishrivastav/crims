package com.cirms.examples.inheritance;

/**
 * Officer class that extends Person
 * Demonstrates inheritance, method overriding, and the 'super' keyword
 */
public class Officer extends Person {
    private String badgeNumber;
    private String rank;
    private String department;
    
    // Constructor that calls the superclass constructor
    public Officer(String firstName, String lastName, int age, 
                  String badgeNumber, String rank, String department) {
        // Call the superclass constructor
        super(firstName, lastName, age);
        
        // Initialize Officer-specific attributes
        this.badgeNumber = badgeNumber;
        this.rank = rank;
        this.department = department;
    }
    
    // Implementation of the abstract method from Person
    @Override
    public String getRole() {
        return "Police Officer";
    }
    
    // Method overriding - providing a different implementation of toString
    @Override
    public String toString() {
        // Use super to call the parent class method
        return super.toString() + " Officer [Badge=" + badgeNumber + 
               ", Rank=" + rank + ", Department=" + department + "]";
    }
    
    // Officer-specific methods
    public void patrol() {
        System.out.println(getFullName() + " is patrolling the area.");
    }
    
    public void arrestSuspect(String suspectName) {
        System.out.println(rank + " " + getLastName() + 
                          " (Badge: " + badgeNumber + ") is arresting " + suspectName);
    }
    
    // Getter and setter methods
    public String getBadgeNumber() {
        return badgeNumber;
    }
    
    public void setBadgeNumber(String badgeNumber) {
        this.badgeNumber = badgeNumber;
    }
    
    public String getRank() {
        return rank;
    }
    
    public void setRank(String rank) {
        this.rank = rank;
    }
    
    public String getDepartment() {
        return department;
    }
    
    public void setDepartment(String department) {
        this.department = department;
    }
} 