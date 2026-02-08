package com.cirms.examples;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * This class demonstrates various Java concepts including:
 * - Data types, variables, literals, operators
 * - Constants, identifiers
 * - Control statements (if, loops, switch)
 * - OOP concepts (classes, objects, methods, constructors)
 * - Access modifiers, inheritance, polymorphism
 */
public class JavaConceptsDemo {
    
    // Constants (final variables)
    public static final double PI = 3.14159;
    public static final String APP_NAME = "CIRMS";
    
    // Instance variables with different access modifiers
    private int privateVar;       // Accessible only within this class
    protected double protectedVar; // Accessible within this class and subclasses
    public String publicVar;      // Accessible from anywhere
    int defaultVar;               // Package-private (default) - accessible within the package
    
    // Static variable shared among all instances
    private static int instanceCount = 0;
    
    // Constructor
    public JavaConceptsDemo() {
        this(0, 0.0, "Default"); // Calling another constructor
    }
    
    // Constructor overloading (polymorphism)
    public JavaConceptsDemo(int privateVar, double protectedVar, String publicVar) {
        this.privateVar = privateVar;
        this.protectedVar = protectedVar;
        this.publicVar = publicVar;
        this.defaultVar = 100;
        instanceCount++; // Increment counter when object is created
    }
    
    // Method to demonstrate primitive data types
    public void demonstratePrimitiveTypes() {
        // Integer types
        byte byteVar = 127;                    // 8-bit signed integer
        short shortVar = 32767;                // 16-bit signed integer
        int intVar = 2147483647;               // 32-bit signed integer
        long longVar = 9223372036854775807L;   // 64-bit signed integer (note the 'L' suffix)
        
        // Floating-point types
        float floatVar = 3.14f;                // 32-bit floating point (note the 'f' suffix)
        double doubleVar = 3.14159265359;      // 64-bit floating point
        
        // Character type
        char charVar = 'A';                    // 16-bit Unicode character
        
        // Boolean type
        boolean booleanVar = true;             // true or false
        
        // Print variable values
        System.out.println("=== Primitive Data Types ===");
        System.out.println("byte: " + byteVar);
        System.out.println("short: " + shortVar);
        System.out.println("int: " + intVar);
        System.out.println("long: " + longVar);
        System.out.println("float: " + floatVar);
        System.out.println("double: " + doubleVar);
        System.out.println("char: " + charVar);
        System.out.println("boolean: " + booleanVar);
    }
    
    // Method to demonstrate literals
    public void demonstrateLiterals() {
        // Integer literals
        int decimal = 100;       // Decimal literal
        int octal = 0144;        // Octal literal (leading 0)
        int hex = 0x64;          // Hexadecimal literal (leading 0x)
        int binary = 0b1100100;  // Binary literal (leading 0b)
        
        // Floating-point literals
        double d1 = 123.4;       // Standard notation
        double d2 = 1.234e2;     // Scientific notation
        double d3 = 1.234E2;     // Scientific notation (uppercase E)
        
        // Character literals
        char c1 = 'A';           // Regular character
        char c2 = '\t';          // Tab escape sequence
        char c3 = '\u0041';      // Unicode escape sequence (A)
        
        // String literal
        String s1 = "Hello";     // String literal
        String s2 = "Tab\tNew line\n"; // With escape sequences
        
        // Boolean literals
        boolean b1 = true;
        boolean b2 = false;
        
        // Print literals
        System.out.println("\n=== Literals ===");
        System.out.println("Decimal: " + decimal);
        System.out.println("Octal: " + octal);
        System.out.println("Hexadecimal: " + hex);
        System.out.println("Binary: " + binary);
        System.out.println("Double (standard): " + d1);
        System.out.println("Double (scientific): " + d2);
        System.out.println("Character: " + c1);
        System.out.println("Escaped Character: " + c2);
        System.out.println("Unicode Character: " + c3);
        System.out.println("String: " + s1);
        System.out.println("String with escapes: " + s2);
        System.out.println("Boolean: " + b1 + ", " + b2);
    }
    
    // Method to demonstrate operators
    public void demonstrateOperators() {
        int a = 10;
        int b = 3;
        
        System.out.println("\n=== Operators ===");
        
        // Arithmetic operators
        System.out.println("a + b = " + (a + b));   // Addition
        System.out.println("a - b = " + (a - b));   // Subtraction
        System.out.println("a * b = " + (a * b));   // Multiplication
        System.out.println("a / b = " + (a / b));   // Division
        System.out.println("a % b = " + (a % b));   // Modulus (remainder)
        
        // Unary operators
        System.out.println("+a = " + (+a));        // Unary plus
        System.out.println("-a = " + (-a));        // Unary minus
        System.out.println("++a = " + (++a));      // Prefix increment
        System.out.println("--a = " + (--a));      // Prefix decrement
        
        // Assignment operators
        int c = a;                               // Simple assignment
        System.out.println("c = a: " + c);
        c += b;                                  // Add and assign
        System.out.println("c += b: " + c);
        c -= b;                                  // Subtract and assign
        System.out.println("c -= b: " + c);
        
        // Comparison operators
        System.out.println("a == b: " + (a == b));  // Equal to
        System.out.println("a != b: " + (a != b));  // Not equal to
        System.out.println("a > b: " + (a > b));    // Greater than
        System.out.println("a < b: " + (a < b));    // Less than
        System.out.println("a >= b: " + (a >= b));  // Greater than or equal to
        System.out.println("a <= b: " + (a <= b));  // Less than or equal to
        
        // Logical operators
        boolean x = true;
        boolean y = false;
        System.out.println("x && y: " + (x && y));  // Logical AND
        System.out.println("x || y: " + (x || y));  // Logical OR
        System.out.println("!x: " + (!x));          // Logical NOT
        
        // Bitwise operators
        System.out.println("a & b: " + (a & b));    // Bitwise AND
        System.out.println("a | b: " + (a | b));    // Bitwise OR
        System.out.println("a ^ b: " + (a ^ b));    // Bitwise XOR
        System.out.println("~a: " + (~a));          // Bitwise complement
        System.out.println("a << 1: " + (a << 1));  // Left shift
        System.out.println("a >> 1: " + (a >> 1));  // Right shift
    }
    
    // Method to demonstrate control statements
    public void demonstrateControlStatements() {
        System.out.println("\n=== Control Statements ===");
        
        // If statement
        int num = 15;
        System.out.println("Testing if statement with num = " + num);
        
        if (num > 10) {
            System.out.println("num is greater than 10");
        }
        
        // If-else statement
        if (num % 2 == 0) {
            System.out.println("num is even");
        } else {
            System.out.println("num is odd");
        }
        
        // If-else-if ladder
        if (num < 0) {
            System.out.println("num is negative");
        } else if (num == 0) {
            System.out.println("num is zero");
        } else if (num > 0 && num <= 10) {
            System.out.println("num is positive and less than or equal to 10");
        } else {
            System.out.println("num is positive and greater than 10");
        }
        
        // Nested if
        if (num > 0) {
            if (num % 2 == 0) {
                System.out.println("num is positive and even");
            } else {
                System.out.println("num is positive and odd");
            }
        }
        
        // Switch statement
        int day = 3;
        System.out.println("\nTesting switch statement with day = " + day);
        
        switch (day) {
            case 1:
                System.out.println("Monday");
                break;
            case 2:
                System.out.println("Tuesday");
                break;
            case 3:
                System.out.println("Wednesday");
                break;
            case 4:
                System.out.println("Thursday");
                break;
            case 5:
                System.out.println("Friday");
                break;
            case 6:
            case 7:
                System.out.println("Weekend");
                break;
            default:
                System.out.println("Invalid day");
        }
        
        // For loop
        System.out.println("\nFor loop counting from 1 to 5:");
        for (int i = 1; i <= 5; i++) {
            System.out.print(i + " ");
        }
        System.out.println();
        
        // Enhanced for loop
        System.out.println("\nEnhanced for loop with an array:");
        int[] numbers = {10, 20, 30, 40, 50};
        for (int value : numbers) {
            System.out.print(value + " ");
        }
        System.out.println();
        
        // While loop
        System.out.println("\nWhile loop counting down from 5 to 1:");
        int counter = 5;
        while (counter > 0) {
            System.out.print(counter + " ");
            counter--;
        }
        System.out.println();
        
        // Do-while loop
        System.out.println("\nDo-while loop counting from 1 to 5:");
        counter = 1;
        do {
            System.out.print(counter + " ");
            counter++;
        } while (counter <= 5);
        System.out.println();
        
        // Break statement
        System.out.println("\nBreak example - loop stops at 3:");
        for (int i = 1; i <= 5; i++) {
            if (i == 4) {
                break;
            }
            System.out.print(i + " ");
        }
        System.out.println();
        
        // Continue statement
        System.out.println("\nContinue example - skips printing 3:");
        for (int i = 1; i <= 5; i++) {
            if (i == 3) {
                continue;
            }
            System.out.print(i + " ");
        }
        System.out.println();
    }
    
    // Getter and setter methods (encapsulation)
    public int getPrivateVar() {
        return privateVar;
    }
    
    public void setPrivateVar(int privateVar) {
        this.privateVar = privateVar;
    }
    
    // Static method (belongs to class, not instances)
    public static int getInstanceCount() {
        return instanceCount;
    }
    
    // Method overloading (polymorphism)
    public void display() {
        System.out.println("\n=== Object State ===");
        System.out.println("privateVar: " + privateVar);
        System.out.println("protectedVar: " + protectedVar);
        System.out.println("publicVar: " + publicVar);
        System.out.println("defaultVar: " + defaultVar);
    }
    
    public void display(String prefix) {
        System.out.println("\n=== " + prefix + " ===");
        System.out.println(prefix + " privateVar: " + privateVar);
        System.out.println(prefix + " protectedVar: " + protectedVar);
        System.out.println(prefix + " publicVar: " + publicVar);
        System.out.println(prefix + " defaultVar: " + defaultVar);
    }
    
    // Main method to run the demo
    public static void main(String[] args) {
        System.out.println("Java Concepts Demonstration");
        System.out.println("==========================");
        
        // Create objects
        JavaConceptsDemo demo1 = new JavaConceptsDemo();
        JavaConceptsDemo demo2 = new JavaConceptsDemo(42, 3.14, "Custom");
        
        // Display object state
        demo1.display("Demo1");
        demo2.display("Demo2");
        
        // Demonstrate static variables
        System.out.println("\nTotal number of instances: " + getInstanceCount());
        
        // Call demonstration methods
        demo1.demonstratePrimitiveTypes();
        demo1.demonstrateLiterals();
        demo1.demonstrateOperators();
        demo1.demonstrateControlStatements();
        
        // Demonstrate user input
        System.out.println("\n=== User Input Demo ===");
        System.out.print("Enter your name: ");
        
        try (Scanner scanner = new Scanner(System.in)) {
            String name = scanner.nextLine();
            System.out.println("Hello, " + name + "!");
            
            System.out.print("Enter an integer: ");
            if (scanner.hasNextInt()) {
                int userInt = scanner.nextInt();
                System.out.println("You entered: " + userInt);
                System.out.println("Double of your number: " + (userInt * 2));
            } else {
                System.out.println("That's not an integer!");
            }
        } catch (Exception e) {
            System.out.println("Error reading input: " + e.getMessage());
        }
    }
} 