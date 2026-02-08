package com.cirms.examples.inheritance;

/**
 * Abstract base class for demonstrating inheritance
 * Models a generic person with common attributes and behaviors
 */
public abstract class Person {
    // Common attributes for all persons
    protected String firstName;
    protected String lastName;
    protected int age;
    
    // Constructor
    public Person(String firstName, String lastName, int age) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.age = age;
    }
    
    // Abstract method that must be implemented by subclasses
    public abstract String getRole();
    
    // Common method for all persons
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    // Another common method
    public boolean isAdult() {
        return age >= 18;
    }
    
    // Getter and setter methods
    public String getFirstName() {
        return firstName;
    }
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    public int getAge() {
        return age;
    }
    
    public void setAge(int age) {
        this.age = age;
    }
    
    // toString method which can be overridden by subclasses
    @Override
    public String toString() {
        return "Person [name=" + getFullName() + ", age=" + age + "]";
    }
} 