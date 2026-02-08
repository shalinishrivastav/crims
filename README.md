# Criminal Intelligence & Record Management System (CIRMS)

A comprehensive Java application for criminal record management and intelligence gathering. This project demonstrates core Java concepts including object-oriented programming, GUI development, exception handling, and more.

## Features

- **CRUD Operations**: Create, read, update, and delete criminal records
- **Intelligent Tagging**: Automatically assign threat levels based on crime severity
- **Search & Filter**: Advanced filtering by various criteria
- **Behavior Pattern Detection**: Flag possible repeat offenders
- **GUI Interface**: Intuitive Swing-based interface
- **File Persistence**: Save and load records from files

## Project Structure

- **Model**: Criminal, Crime - Core data models
- **DAO**: CriminalDAO, InMemoryCriminalDAO - Data Access Objects
- **UI**: CriminalRecordGUI - Swing-based user interface
- **Utils**: CriminalUtils - Utilities and helper methods
- **Exception**: RecordNotFoundException - Custom exceptions
- **Examples**: Demonstrates various Java concepts

## Java Concepts Showcased

This project demonstrates the following Java concepts:

1. **Object-Oriented Programming**
   - Classes, Objects, Methods, Constructors
   - Encapsulation, Inheritance, Polymorphism, Abstraction
   - Interfaces and Abstract Classes
   - Method Overloading and Overriding

2. **Java Language Features**
   - Data Types, Variables, Literals, Operators
   - Control Statements (if, switch, loops)
   - Exception Handling
   - Collections Framework

3. **GUI Development**
   - Swing Components
   - Layout Management
   - Event Handling

4. **File I/O and Serialization**
   - Object Serialization
   - File Reading/Writing

## How to Run

### Main Application

To run the main CIRMS application:

```
javac -d bin src/com/cirms/**/*.java
java -cp bin com.cirms.Main
```

### Demo Examples

To run the example classes demonstrating specific Java concepts:

```
# Run Java concepts demo
java -cp bin com.cirms.Main concepts

# Run inheritance demo
java -cp bin com.cirms.Main inheritance

# Run interfaces demo
java -cp bin com.cirms.Main interfaces

# Run exception handling demo
java -cp bin com.cirms.Main exceptions

# Run all demos sequentially
java -cp bin com.cirms.Main all
```

## Key Classes

- **Criminal**: Represents a criminal with profile, threat level, and crime history
- **Crime**: Represents a crime with type, severity, and location
- **CriminalDAO**: Data Access Object interface for CRUD operations
- **InMemoryCriminalDAO**: Implementation using in-memory collection
- **CriminalRecordGUI**: Main GUI application with tabbed interface

## Requirements

- Java Development Kit (JDK) 8 or higher
- No external libraries required (uses standard Java libraries)

## Project By

This project was developed as a comprehensive demonstration of Java programming concepts and a practical implementation of a criminal record management system. 