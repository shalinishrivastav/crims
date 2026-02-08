package com.cirms;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.BorderFactory;
import java.awt.GridLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Dimension;
import java.awt.BorderLayout;

import com.cirms.examples.JavaConceptsDemo;
import com.cirms.examples.exceptions.ExceptionHandlingDemo;
import com.cirms.examples.inheritance.InheritanceDemo;
import com.cirms.examples.interfaces.InterfaceDemo;
import com.cirms.ui.CriminalRecordGUI;
import com.cirms.ui.OfficerRecordGUI;

/**
 * Main class that serves as the entry point for the CIRMS application
 */
public class Main {
    
    public static void main(String[] args) {
        // Print welcome message
        System.out.println("Criminal Intelligence & Record Management System (CIRMS)");
        System.out.println("========================================================");
        System.out.println("Starting application...");
        
        // If command line arguments are provided, run specific demo
        if (args.length > 0) {
            runDemo(args[0]);
        } else {
            // No arguments provided, launch the launcher to choose which module to open
            launchApplicationChooser();
        }
    }
    
    /**
     * Launch a chooser to select which application module to open
     */
    private static void launchApplicationChooser() {
        try {
            // Force cross-platform look and feel for consistency
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            
            // Create and display the chooser on the Event Dispatch Thread
            SwingUtilities.invokeLater(() -> {
                // Create a frame instead of a dialog for better control
                JFrame chooserFrame = new JFrame("CIRMS - Choose Module");
                chooserFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                chooserFrame.setSize(400, 450);
                chooserFrame.setLocationRelativeTo(null);
                
                // Create a main panel with padding
                JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
                mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
                mainPanel.setBackground(new Color(245, 245, 250));
                
                // Add a title label
                JLabel titleLabel = new JLabel("Select a module to open:", JLabel.CENTER);
                titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
                titleLabel.setForeground(new Color(30, 50, 100));
                titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
                
                // Create buttons panel with gap between buttons
                JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 0, 15));
                buttonPanel.setOpaque(false);
                
                // Create highly visible buttons
                JButton criminalButton = createHighVisibilityButton("Criminal Records Management");
                JButton officerButton = createHighVisibilityButton("Officer Management");
                JButton bothButton = createHighVisibilityButton("Open Both Modules");
                JButton demoButton = createHighVisibilityButton("Run Demos");
                
                // Add action listeners
                criminalButton.addActionListener(e -> {
                    chooserFrame.dispose();
                    launchCriminalRecordGUI();
                });
                
                officerButton.addActionListener(e -> {
                    chooserFrame.dispose();
                    launchOfficerRecordGUI();
                });
                
                bothButton.addActionListener(e -> {
                    chooserFrame.dispose();
                    launchCriminalRecordGUI();
                    launchOfficerRecordGUI();
                });
                
                demoButton.addActionListener(e -> {
                    String[] demoOptions = {
                        "Java Concepts", "Inheritance", "Interfaces", 
                        "Exception Handling", "All Demos", "Cancel"
                    };
                    
                    int choice = JOptionPane.showOptionDialog(
                        chooserFrame,
                        "Select a demo to run:",
                        "CIRMS Demos",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        demoOptions,
                        demoOptions[0]
                    );
                    
                    switch (choice) {
                        case 0: runDemo("concepts"); break;
                        case 1: runDemo("inheritance"); break;
                        case 2: runDemo("interfaces"); break;
                        case 3: runDemo("exceptions"); break;
                        case 4: runDemo("all"); break;
                        default: // Cancel or close dialog
                    }
                });
                
                // Add buttons to panel
                buttonPanel.add(criminalButton);
                buttonPanel.add(officerButton);
                buttonPanel.add(bothButton);
                buttonPanel.add(demoButton);
                
                // Add components to main panel
                mainPanel.add(titleLabel, BorderLayout.NORTH);
                mainPanel.add(buttonPanel, BorderLayout.CENTER);
                
                // Set up and show the frame
                chooserFrame.setContentPane(mainPanel);
                chooserFrame.setVisible(true);
            });
        } catch (Exception e) {
            System.err.println("Error starting application chooser: " + e.getMessage());
            e.printStackTrace();
            
            // Fall back to launching main application
            launchCriminalRecordGUI();
        }
    }
    
    /**
     * Create a high visibility button that will display properly on all platforms
     */
    private static JButton createHighVisibilityButton(String text) {
        JButton button = new JButton(text);
        
        // Set extreme styling to ensure visibility
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setBackground(new Color(41, 128, 185)); // Bright blue
        button.setForeground(Color.WHITE);
        
        // Force opaque rendering
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setFocusPainted(false);
        
        // Add substantial border
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(25, 79, 115), 3),
            BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));
        
        // Set fixed height
        button.setPreferredSize(new Dimension(button.getPreferredSize().width, 60));
        
        return button;
    }
    
    /**
     * Launch the Criminal Record Management GUI
     */
    private static void launchCriminalRecordGUI() {
        try {
            // Set the Look and Feel to the system default
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            
            // Create and display the GUI on the Event Dispatch Thread
            SwingUtilities.invokeLater(() -> {
                CriminalRecordGUI gui = new CriminalRecordGUI();
                gui.setVisible(true);
            });
        } catch (Exception e) {
            System.err.println("Error starting Criminal Record application: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Launch the Officer Management GUI
     */
    private static void launchOfficerRecordGUI() {
        try {
            // Set the Look and Feel to the system default
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            
            // Create and display the GUI on the Event Dispatch Thread
            SwingUtilities.invokeLater(() -> {
                OfficerRecordGUI gui = new OfficerRecordGUI();
                gui.setVisible(true);
            });
        } catch (Exception e) {
            System.err.println("Error starting Officer Management application: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Run a specific demo based on the provided argument
     * @param demoName The name of the demo to run
     */
    private static void runDemo(String demoName) {
        System.out.println("Running demo: " + demoName);
        
        switch (demoName.toLowerCase()) {
            case "concepts":
                // Run the Java concepts demo
                JavaConceptsDemo.main(new String[]{});
                break;
                
            case "inheritance":
                // Run the inheritance demo
                InheritanceDemo.main(new String[]{});
                break;
                
            case "interfaces":
                // Run the interfaces demo
                InterfaceDemo.main(new String[]{});
                break;
                
            case "exceptions":
                // Run the exception handling demo
                ExceptionHandlingDemo.main(new String[]{});
                break;
                
            case "all":
                // Run all demos sequentially
                System.out.println("\n===== JAVA CONCEPTS DEMO =====\n");
                JavaConceptsDemo.main(new String[]{});
                
                System.out.println("\n===== INHERITANCE DEMO =====\n");
                InheritanceDemo.main(new String[]{});
                
                System.out.println("\n===== INTERFACES DEMO =====\n");
                InterfaceDemo.main(new String[]{});
                
                System.out.println("\n===== EXCEPTION HANDLING DEMO =====\n");
                ExceptionHandlingDemo.main(new String[]{});
                break;
                
            default:
                System.out.println("Unknown demo: " + demoName);
                System.out.println("Available demos: concepts, inheritance, interfaces, exceptions, all");
                break;
        }
    }
} 