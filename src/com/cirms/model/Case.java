package com.cirms.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Represents a criminal case in the CIRMS system
 */
public class Case implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int caseId;
    private String caseNumber;
    private String title;
    private String description;
    private Date openDate;
    private Date closedDate;
    private String status; // Open, Closed, Solved, Cold
    private List<Crime> crimes;
    private List<Criminal> suspects;
    private List<Officer> assignedOfficers;
    private Detective leadDetective; // Lead detective for this case
    
    // Default constructor
    public Case() {
        this.crimes = new ArrayList<>();
        this.suspects = new ArrayList<>();
        this.assignedOfficers = new ArrayList<>();
        this.openDate = new Date();
        this.status = "Open";
    }
    
    // Parameterized constructor
    public Case(int caseId, String caseNumber, String title, String description) {
        this.caseId = caseId;
        this.caseNumber = caseNumber;
        this.title = title;
        this.description = description;
        this.openDate = new Date();
        this.status = "Open";
        this.crimes = new ArrayList<>();
        this.suspects = new ArrayList<>();
        this.assignedOfficers = new ArrayList<>();
    }
    
    // Getters and Setters
    public int getCaseId() {
        return caseId;
    }
    
    public void setCaseId(int caseId) {
        this.caseId = caseId;
    }
    
    public String getCaseNumber() {
        return caseNumber;
    }
    
    public void setCaseNumber(String caseNumber) {
        this.caseNumber = caseNumber;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Date getOpenDate() {
        return openDate;
    }
    
    public void setOpenDate(Date openDate) {
        this.openDate = openDate;
    }
    
    public Date getClosedDate() {
        return closedDate;
    }
    
    public void setClosedDate(Date closedDate) {
        this.closedDate = closedDate;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public List<Crime> getCrimes() {
        return crimes;
    }
    
    public void setCrimes(List<Crime> crimes) {
        this.crimes = crimes;
    }
    
    public List<Criminal> getSuspects() {
        return suspects;
    }
    
    public void setSuspects(List<Criminal> suspects) {
        this.suspects = suspects;
    }
    
    public List<Officer> getAssignedOfficers() {
        return assignedOfficers;
    }
    
    public void setAssignedOfficers(List<Officer> assignedOfficers) {
        this.assignedOfficers = assignedOfficers;
    }
    
    public Detective getLeadDetective() {
        return leadDetective;
    }
    
    public void setLeadDetective(Detective leadDetective) {
        this.leadDetective = leadDetective;
    }
    
    /**
     * Add a crime to this case
     * @param crime The crime to add
     * @return true if addition successful, false otherwise
     */
    public boolean addCrime(Crime crime) {
        if (!crimes.contains(crime)) {
            return crimes.add(crime);
        }
        return false;
    }
    
    /**
     * Add a suspect to this case
     * @param suspect The suspect to add
     * @return true if addition successful, false otherwise
     */
    public boolean addSuspect(Criminal suspect) {
        if (!suspects.contains(suspect)) {
            return suspects.add(suspect);
        }
        return false;
    }
    
    /**
     * Assign an officer to this case
     * @param officer The officer to assign
     * @return true if assignment successful, false otherwise
     */
    public boolean assignOfficer(Officer officer) {
        if (!assignedOfficers.contains(officer)) {
            return assignedOfficers.add(officer);
        }
        return false;
    }
    
    /**
     * Add an officer to this case (alias for assignOfficer)
     * @param officer The officer to add
     * @return true if addition successful, false otherwise
     */
    public boolean addOfficer(Officer officer) {
        return assignOfficer(officer);
    }
    
    /**
     * Remove an officer from this case
     * @param officer The officer to remove
     * @return true if removal successful, false otherwise
     */
    public boolean removeOfficer(Officer officer) {
        return assignedOfficers.remove(officer);
    }
    
    @Override
    public String toString() {
        return caseNumber + ": " + title + " (" + status + ")";
    }
} 