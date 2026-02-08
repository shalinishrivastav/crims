package com.cirms.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Represents a detective in the CIRMS system
 */
public class Detective extends Officer {
    private static final long serialVersionUID = 1L;
    
    private String specialization;
    private int yearsExperience;
    private int solvedCases;
    private List<Case> leadInvestigatorCases;
    
    // Default constructor
    public Detective() {
        super();
        this.leadInvestigatorCases = new ArrayList<>();
        this.solvedCases = 0;
    }
    
    // Parameterized constructor
    public Detective(int id, String firstName, String lastName, String badgeNumber, String rank, 
                    String specialization) {
        super(id, firstName, lastName, badgeNumber, rank);
        this.specialization = specialization;
        this.leadInvestigatorCases = new ArrayList<>();
        this.solvedCases = 0;
    }
    
    // Full constructor
    public Detective(int id, String firstName, String lastName, Date dateOfBirth, 
                    String gender, String address, String phoneNumber, String email,
                    String badgeNumber, String rank, String department, Date hireDate,
                    String specialization, int yearsExperience, int solvedCases) {
        super(id, firstName, lastName, dateOfBirth, gender, address, phoneNumber, email,
              badgeNumber, rank, department, hireDate);
        this.specialization = specialization;
        this.yearsExperience = yearsExperience;
        this.solvedCases = solvedCases;
        this.leadInvestigatorCases = new ArrayList<>();
    }
    
    // Getters and Setters
    public String getSpecialization() {
        return specialization;
    }
    
    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }
    
    public int getYearsExperience() {
        return yearsExperience;
    }
    
    public void setYearsExperience(int yearsExperience) {
        this.yearsExperience = yearsExperience;
    }
    
    public int getSolvedCases() {
        return solvedCases;
    }
    
    public void setSolvedCases(int solvedCases) {
        this.solvedCases = solvedCases;
    }
    
    public List<Case> getLeadInvestigatorCases() {
        return leadInvestigatorCases;
    }
    
    public void setLeadInvestigatorCases(List<Case> leadInvestigatorCases) {
        this.leadInvestigatorCases = leadInvestigatorCases;
    }
    
    /**
     * Assign this detective as lead investigator to a case
     * @param caseToLead The case to assign
     * @return true if successfully assigned as lead investigator, false otherwise
     */
    public boolean assignAsLeadInvestigator(Case caseToLead) {
        if (!leadInvestigatorCases.contains(caseToLead)) {
            leadInvestigatorCases.add(caseToLead);
            // First ensure the detective is assigned to the case
            if (!getAssignedCases().contains(caseToLead)) {
                assignCase(caseToLead);
            }
            // Set as lead investigator in the case object
            caseToLead.setLeadDetective(this);
            return true;
        }
        return false;
    }
    
    /**
     * Remove this detective as lead investigator from a case
     * @param caseToRemove The case to remove
     * @return true if successfully removed as lead investigator, false otherwise
     */
    public boolean removeAsLeadInvestigator(Case caseToRemove) {
        boolean removed = leadInvestigatorCases.remove(caseToRemove);
        if (removed && caseToRemove.getLeadDetective() == this) {
            caseToRemove.setLeadDetective(null);
        }
        return removed;
    }
    
    /**
     * Mark a case as solved, incrementing the solved cases counter
     * @param solvedCase The case that was solved
     * @return true if the case was successfully marked as solved
     */
    public boolean markCaseSolved(Case solvedCase) {
        if (leadInvestigatorCases.contains(solvedCase) || getAssignedCases().contains(solvedCase)) {
            solvedCases++;
            solvedCase.setStatus("Solved");
            return true;
        }
        return false;
    }
    
    @Override
    public String toString() {
        return "Detective " + super.toString() + " - " + specialization + 
               " (Solved Cases: " + solvedCases + ")";
    }
} 