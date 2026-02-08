package com.cirms.model;

import java.util.Date;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a police officer in the CIRMS system
 */
public class Officer extends Person {
    private static final long serialVersionUID = 1L;
    
    private String badgeNumber;
    private String rank;
    private String department;
    private Date hireDate;
    private List<Case> assignedCases;
    
    // Default constructor
    public Officer() {
        super();
        this.assignedCases = new ArrayList<>();
    }
    
    // Parameterized constructor
    public Officer(int id, String firstName, String lastName, String badgeNumber, String rank) {
        super(id, firstName, lastName);
        this.badgeNumber = badgeNumber;
        this.rank = rank;
        this.assignedCases = new ArrayList<>();
    }
    
    // Full constructor
    public Officer(int id, String firstName, String lastName, Date dateOfBirth, 
                 String gender, String address, String phoneNumber, String email,
                 String badgeNumber, String rank, String department, Date hireDate) {
        super(id, firstName, lastName, dateOfBirth, gender, address, phoneNumber, email);
        this.badgeNumber = badgeNumber;
        this.rank = rank;
        this.department = department;
        this.hireDate = hireDate;
        this.assignedCases = new ArrayList<>();
    }
    
    // Getters and Setters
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
    
    public Date getHireDate() {
        return hireDate;
    }
    
    public void setHireDate(Date hireDate) {
        this.hireDate = hireDate;
    }
    
    public List<Case> getAssignedCases() {
        return assignedCases;
    }
    
    public void setAssignedCases(List<Case> assignedCases) {
        this.assignedCases = assignedCases;
    }
    
    /**
     * Assign a case to this officer
     * @param caseToAssign The case to assign
     * @return true if the case was successfully assigned, false if already assigned
     */
    public boolean assignCase(Case caseToAssign) {
        if (!assignedCases.contains(caseToAssign)) {
            assignedCases.add(caseToAssign);
            caseToAssign.addOfficer(this);
            return true;
        }
        return false;
    }
    
    /**
     * Remove a case from this officer's assignments
     * @param caseToRemove The case to remove
     * @return true if the case was successfully removed, false if not found
     */
    public boolean removeCase(Case caseToRemove) {
        boolean removed = assignedCases.remove(caseToRemove);
        if (removed) {
            caseToRemove.removeOfficer(this);
        }
        return removed;
    }
    
    @Override
    public String toString() {
        return rank + " " + getFullName() + " (" + badgeNumber + ")";
    }
} 