package com.cirms.examples.exceptions;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

/**
 * Demonstrates various exception handling techniques in Java
 * Including try-catch, finally, try-with-resources, throw, throws, and custom exceptions
 */
public class ExceptionHandlingDemo {

    public static void main(String[] args) {
        System.out.println("Exception Handling Demo");
        System.out.println("======================");
        
        // Basic try-catch
        demonstrateBasicTryCatch();
        
        // Multiple catch blocks
        demonstrateMultipleCatch();
        
        // try-catch-finally
        demonstrateTryCatchFinally();
        
        // try-with-resources (Java 7+)
        demonstrateTryWithResources();
        
        // throw and throws
        demonstrateThrowAndThrows();
        
        // Custom exceptions
        demonstrateCustomExceptions();
    }
    
    // Basic try-catch example
    private static void demonstrateBasicTryCatch() {
        System.out.println("\n1. Basic Try-Catch:");
        System.out.println("------------------");
        
        try {
            // This will cause an ArithmeticException
            int result = 10 / 0;
            System.out.println("Result: " + result); // This line won't execute
        } catch (ArithmeticException e) {
            System.out.println("Caught an exception: " + e.getMessage());
            System.out.println("Exception type: " + e.getClass().getName());
        }
        
        System.out.println("Program continues after exception...");
    }
    
    // Multiple catch blocks example
    private static void demonstrateMultipleCatch() {
        System.out.println("\n2. Multiple Catch Blocks:");
        System.out.println("------------------------");
        
        try {
            // Choose which exception to trigger (1, 2, or other for none)
            int exceptionType = 1;
            
            if (exceptionType == 1) {
                // This will cause an ArithmeticException
                int result = 10 / 0;
            } else if (exceptionType == 2) {
                // This will cause a NullPointerException
                String str = null;
                System.out.println(str.length());
            } else {
                System.out.println("No exception triggered");
            }
        } catch (ArithmeticException e) {
            System.out.println("Caught ArithmeticException: " + e.getMessage());
        } catch (NullPointerException e) {
            System.out.println("Caught NullPointerException: " + e.getMessage());
        } catch (Exception e) {
            // This catch block will catch any other exception
            System.out.println("Caught generic Exception: " + e.getMessage());
        }
    }
    
    // try-catch-finally example
    private static void demonstrateTryCatchFinally() {
        System.out.println("\n3. Try-Catch-Finally:");
        System.out.println("---------------------");
        
        BufferedReader reader = null;
        
        try {
            // Attempt to open a file that doesn't exist
            reader = new BufferedReader(new FileReader("nonexistent_file.txt"));
            String line = reader.readLine();
            System.out.println("First line: " + line);
        } catch (FileNotFoundException e) {
            System.out.println("Caught FileNotFoundException: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Caught IOException: " + e.getMessage());
        } finally {
            // This block always executes, regardless of whether an exception occurred
            System.out.println("Executing finally block - cleaning up resources");
            
            if (reader != null) {
                try {
                    reader.close();
                    System.out.println("Reader closed successfully");
                } catch (IOException e) {
                    System.out.println("Error closing reader: " + e.getMessage());
                }
            }
        }
    }
    
    // try-with-resources example (Java 7+)
    private static void demonstrateTryWithResources() {
        System.out.println("\n4. Try-With-Resources (Java 7+):");
        System.out.println("--------------------------------");
        
        // Resources declared in the try statement are automatically closed
        // No need for finally block to close resources
        try (BufferedReader reader = new BufferedReader(new FileReader("nonexistent_file.txt"))) {
            String line = reader.readLine();
            System.out.println("First line: " + line);
        } catch (FileNotFoundException e) {
            System.out.println("Caught FileNotFoundException: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Caught IOException: " + e.getMessage());
        }
        
        // You can declare multiple resources in the try statement
        try (Scanner scanner = new Scanner(System.in);
             BufferedReader reader = new BufferedReader(new FileReader("nonexistent_file.txt"))) {
            // Both scanner and reader will be automatically closed
            System.out.println("This code won't execute due to FileNotFoundException");
        } catch (FileNotFoundException e) {
            System.out.println("Multiple resources example - Caught: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Multiple resources example - Caught: " + e.getMessage());
        }
    }
    
    // throw and throws example
    private static void demonstrateThrowAndThrows() {
        System.out.println("\n5. Throw and Throws:");
        System.out.println("--------------------");
        
        try {
            // Call a method that declares it throws exceptions
            checkAge(15);
        } catch (IllegalArgumentException e) {
            System.out.println("Caught exception from checkAge: " + e.getMessage());
        }
        
        try {
            checkAge(18);
            System.out.println("Age check passed");
            
            // This method throws a checked exception, so it must be caught or declared
            readFile("config.txt");
        } catch (IllegalArgumentException e) {
            System.out.println("Caught IllegalArgumentException: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Caught IOException: " + e.getMessage());
        }
    }
    
    // Method that throws an unchecked exception (no need to declare with throws)
    private static void checkAge(int age) {
        System.out.println("Checking age: " + age);
        if (age < 18) {
            // Throw an unchecked exception
            throw new IllegalArgumentException("Age must be 18 or older");
        }
    }
    
    // Method that throws a checked exception (must be declared with throws)
    private static void readFile(String filename) throws IOException {
        System.out.println("Attempting to read file: " + filename);
        BufferedReader reader = new BufferedReader(new FileReader(filename));
        reader.close();
    }
    
    // Custom exceptions example
    private static void demonstrateCustomExceptions() {
        System.out.println("\n6. Custom Exceptions:");
        System.out.println("---------------------");
        
        try {
            validateCriminalRecord("12345");
            System.out.println("Record validation successful");
            
            validateCriminalRecord("INVALID");
        } catch (InvalidRecordException e) {
            System.out.println("Caught custom exception: " + e.getMessage());
            
            // Get the cause of the exception (if available)
            if (e.getCause() != null) {
                System.out.println("Caused by: " + e.getCause().getMessage());
            }
        }
    }
    
    // Method that throws a custom exception
    private static void validateCriminalRecord(String recordId) throws InvalidRecordException {
        System.out.println("Validating record: " + recordId);
        
        if (recordId == null || recordId.trim().isEmpty()) {
            throw new InvalidRecordException("Record ID cannot be empty");
        }
        
        if (!recordId.matches("\\d+")) {
            throw new InvalidRecordException("Record ID must contain only digits", 
                    new IllegalArgumentException("Invalid format"));
        }
        
        // Additional validation...
    }
}

/**
 * Custom checked exception class
 */
class InvalidRecordException extends Exception {
    private static final long serialVersionUID = 1L;
    
    public InvalidRecordException(String message) {
        super(message);
    }
    
    public InvalidRecordException(String message, Throwable cause) {
        super(message, cause);
    }
} 