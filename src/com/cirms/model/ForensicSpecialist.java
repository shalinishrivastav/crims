package com.cirms.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Represents a forensic specialist in the CIRMS system
 */
public class ForensicSpecialist extends Officer {
    private static final long serialVersionUID = 1L;
    
    private String specialization; // e.g., "DNA Analysis", "Ballistics", "Fingerprints"
    private List<String> certifications;
    private int casesProcessed;
    private String laboratoryId;
    
    // Default constructor
    public ForensicSpecialist() {
        super();
        setRank("Forensic Specialist");
        this.specialization = "";
        this.certifications = new ArrayList<>();
        this.casesProcessed = 0;
        this.laboratoryId = "";
    }
    
    // Basic constructor
    public ForensicSpecialist(int id, String firstName, String lastName, String badgeNumber, String specialization) {
        super(id, firstName, lastName, badgeNumber, "Forensic Specialist");
        this.specialization = specialization;
        this.certifications = new ArrayList<>();
        this.casesProcessed = 0;
        this.laboratoryId = "";
    }
    
    // Full constructor
    public ForensicSpecialist(int id, String firstName, String lastName, Date dateOfBirth, 
                          String gender, String address, String phoneNumber, String email,
                          String badgeNumber, String department, Date hireDate,
                          String specialization, List<String> certifications, int casesProcessed, String laboratoryId) {
        super(id, firstName, lastName, dateOfBirth, gender, address, phoneNumber, 
              email, badgeNumber, "Forensic Specialist", department, hireDate);
        this.specialization = specialization;
        this.certifications = certifications != null ? certifications : new ArrayList<>();
        this.casesProcessed = casesProcessed;
        this.laboratoryId = laboratoryId;
    }
    
    // Getters and Setters
    public String getSpecialization() {
        return specialization;
    }
    
    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }
    
    public List<String> getCertifications() {
        return certifications;
    }
    
    public void setCertifications(List<String> certifications) {
        this.certifications = certifications;
    }
    
    public int getCasesProcessed() {
        return casesProcessed;
    }
    
    public void setCasesProcessed(int casesProcessed) {
        this.casesProcessed = casesProcessed;
    }
    
    public String getLaboratoryId() {
        return laboratoryId;
    }
    
    public void setLaboratoryId(String laboratoryId) {
        this.laboratoryId = laboratoryId;
    }
    
    /**
     * Add a certification to the specialist's profile
     * @param certification The certification to add
     * @return true if the certification was added, false if it already exists
     */
    public boolean addCertification(String certification) {
        if (!certifications.contains(certification)) {
            return certifications.add(certification);
        }
        return false;
    }
    
    /**
     * Remove a certification from the specialist's profile
     * @param certification The certification to remove
     * @return true if the certification was removed, false if it wasn't found
     */
    public boolean removeCertification(String certification) {
        return certifications.remove(certification);
    }
    
    /**
     * Process a case and increment the cases processed counter
     * @param caseToProcess The case that was processed
     * @return true if the case was successfully processed
     */
    public boolean processCase(Case caseToProcess) {
        if (getAssignedCases().contains(caseToProcess)) {
            casesProcessed++;
            return true;
        }
        return false;
    }
    
    /**
     * Check if the specialist is certified in a specific area
     * @param certificationName The certification to check for
     * @return true if the specialist has the certification
     */
    public boolean hasCertification(String certificationName) {
        return certifications.contains(certificationName);
    }
    
    @Override
    public String toString() {
        return "Forensic Specialist " + getFullName() + " (" + getBadgeNumber() + ") - " + specialization;
    }
} 