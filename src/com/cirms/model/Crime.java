package com.cirms.model;

import java.io.Serializable;
import java.util.Date;

/**
 * Represents a Crime committed by a Criminal
 */
public class Crime implements Serializable {
    private static final long serialVersionUID = 1L;
    
    // Crime types constants
    public static final String TYPE_VIOLENT = "Violent";
    public static final String TYPE_THEFT = "Theft";
    public static final String TYPE_CYBER = "Cyber";
    public static final String TYPE_DRUG = "Drug";
    public static final String TYPE_FRAUD = "Fraud";
    public static final String TYPE_OTHER = "Other";
    
    // Crime severity constants
    public static final int SEVERITY_LOW = 1;
    public static final int SEVERITY_MEDIUM = 2;
    public static final int SEVERITY_HIGH = 3;
    
    private String type;
    private Date date;
    private String location;
    private String description;
    private int severity;
    private boolean solved;
    
    // Constructor
    public Crime(String type, Date date, String location, String description) {
        this.type = type;
        this.date = date;
        this.location = location;
        this.description = description;
        this.severity = determineSeverity(type);
        this.solved = false;
    }
    
    // Constructor overloading with severity
    public Crime(String type, Date date, String location, String description, int severity) {
        this(type, date, location, description);
        this.severity = severity;
    }
    
    // Determine if this is a violent crime
    public boolean isViolent() {
        return TYPE_VIOLENT.equals(this.type);
    }
    
    // Determine if this is a serious crime (medium or high severity)
    public boolean isSeriousCrime() {
        return this.severity >= SEVERITY_MEDIUM;
    }
    
    // Automatically determine severity based on type
    private int determineSeverity(String type) {
        if (TYPE_VIOLENT.equals(type)) {
            return SEVERITY_HIGH;
        } else if (TYPE_THEFT.equals(type) || TYPE_DRUG.equals(type)) {
            return SEVERITY_MEDIUM;
        } else {
            return SEVERITY_LOW;
        }
    }
    
    // Getters and Setters
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
        // Update severity if type changes
        this.severity = determineSeverity(type);
    }
    
    public Date getDate() {
        return date;
    }
    
    public void setDate(Date date) {
        this.date = date;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public int getSeverity() {
        return severity;
    }
    
    public void setSeverity(int severity) {
        this.severity = severity;
    }
    
    public boolean isSolved() {
        return solved;
    }
    
    public void setSolved(boolean solved) {
        this.solved = solved;
    }
    
    @Override
    public String toString() {
        return "Crime [Type=" + type + 
               ", Date=" + date + 
               ", Location=" + location + 
               ", Severity=" + severity + 
               ", Solved=" + solved + "]";
    }
} 