package com.cirms.ui;

import java.awt.*;
import java.awt.event.*;
import java.text.ParseException;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

import com.cirms.dao.CriminalDAO;
import com.cirms.dao.InMemoryCriminalDAO;
import com.cirms.exception.RecordNotFoundException;
import com.cirms.model.Crime;
import com.cirms.model.Criminal;
import com.cirms.utils.CriminalUtils;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.border.TitledBorder;
import javax.swing.border.Border;

import java.util.Map;
import java.util.HashMap;
import com.cirms.ui.ManageCrimesDialog;

/**
 * Main GUI application for CIRMS
 */
public class CriminalRecordGUI extends JFrame {
    private static final long serialVersionUID = 1L;
    
    // Data access object
    private CriminalDAO criminalDAO;
    
    // Main components
    private JTabbedPane tabbedPane;
    private JTable criminalTable;
    private DefaultTableModel tableModel;
    
    // Search and filter components
    private JTextField searchField;
    private JComboBox<String> threatFilter;
    private JComboBox<String> convictionFilter;
    
    // Define custom colors as class fields
    private final Color primaryColor = new Color(51, 105, 232);
    private final Color lightBackground = new Color(240, 245, 250);
    private final Color headerColor = new Color(40, 80, 180);
    
    // Add a new constant for error color with better visibility
    private final Color errorColor = new Color(255, 200, 200);
    private final Color focusColor = new Color(230, 240, 255);
    private final Color requiredLabelColor = new Color(220, 0, 0);
    
    // Temporary lists to hold crimes during add/edit operations
    private List<Crime> newCriminalCrimes = new ArrayList<>();
    private List<Crime> editingCriminalCrimes = new ArrayList<>();
    private Criminal currentlyEditingCriminal = null; // To hold the object being edited
    
    // Constructor
    public CriminalRecordGUI() {
        // Initialize DAO
        criminalDAO = new InMemoryCriminalDAO();
        
        // Set window properties
        setTitle("Criminal Records Information Management System");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setIconImage(createDefaultIcon().getImage());
        
        // Apply modern look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Create main panel with a border
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(lightBackground);
        
        // Create header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(30, 70, 120));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Create a badge/logo for the header
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        logoPanel.setOpaque(false);
        
        JLabel iconLabel = new JLabel(createDefaultIcon());
        logoPanel.add(iconLabel);
        
        JLabel titleLabel = new JLabel("Criminal Records Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        logoPanel.add(titleLabel);
        
        // Add a subtitle
        JLabel subtitleLabel = new JLabel("Intelligence & Record Management System");
        subtitleLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        subtitleLabel.setForeground(new Color(200, 200, 220));
        
        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.setOpaque(false);
        titlePanel.add(logoPanel);
        titlePanel.add(subtitleLabel);
        
        headerPanel.add(titlePanel, BorderLayout.WEST);
        
        // Add a toolbar/action panel to header
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setOpaque(false);
        
        JButton helpButton = new JButton("Help");
        helpButton.setFocusPainted(false);
        helpButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        helpButton.addActionListener(e -> showHelp());
        
        actionPanel.add(helpButton);
        headerPanel.add(actionPanel, BorderLayout.EAST);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Set modern look and feel
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // If Nimbus is not available, fall back to system look and feel
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        
        // Set colors and fonts
        Color backgroundColor = new Color(240, 240, 245);
        Color accentColor = new Color(70, 130, 180);
        Font mainFont = new Font("Segoe UI", Font.PLAIN, 14);
        
        UIManager.put("Panel.background", backgroundColor);
        UIManager.put("Button.background", accentColor);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Label.font", mainFont);
        UIManager.put("TextField.font", mainFont);
        UIManager.put("TextArea.font", mainFont);
        UIManager.put("ComboBox.font", mainFont);
        UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 14));
        
        // Add window listener to save data when closing
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                criminalDAO.saveToFile("criminals.dat");
            }
        });
        
        // Create the tabbed pane with custom styling
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setBackground(backgroundColor);
        tabbedPane.setForeground(new Color(50, 50, 50));
        
        // Create tabs
        createViewTab();
        createAddTab();
        createEditTab();
        createDeleteTab();
        createStatsTab();
        
        // Load any existing data
        criminalDAO.loadFromFile("criminals.dat");
        
        // Add the tabbed pane to the MAIN PANEL (not directly to the frame)
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        
        // Add a status bar
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        statusBar.setBackground(new Color(220, 220, 220));
        JLabel statusLabel = new JLabel("Ready. Total Records: " + criminalDAO.getAll().size());
        statusBar.add(statusLabel, BorderLayout.WEST);
        
        // Add status bar to the MAIN PANEL (not directly to the frame)
        mainPanel.add(statusBar, BorderLayout.SOUTH);
        
        // Finally set the content pane to our mainPanel
        setContentPane(mainPanel);
    }
    
    // Create the view/search tab
    private void createViewTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Search and filter panel
        JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
        
        // Search field
        JPanel searchFieldPanel = new JPanel(new BorderLayout());
        searchField = new JTextField(20);
        searchField.addActionListener(e -> refreshTable());
        searchFieldPanel.add(new JLabel("Search: "), BorderLayout.WEST);
        searchFieldPanel.add(searchField, BorderLayout.CENTER);
        
        // Create filters
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        // Threat level filter
        threatFilter = new JComboBox<>(new String[]{
                "All Threat Levels", 
                Criminal.THREAT_HIGH, 
                Criminal.THREAT_MEDIUM, 
                Criminal.THREAT_LOW
        });
        threatFilter.addActionListener(e -> refreshTable());
        
        // Conviction filter
        convictionFilter = new JComboBox<>(new String[]{
                "All Conviction Status", 
                "Convicted", 
                "Not Convicted"
        });
        convictionFilter.addActionListener(e -> refreshTable());
        
        filterPanel.add(new JLabel("Threat Level:"));
        filterPanel.add(threatFilter);
        filterPanel.add(new JLabel("Conviction Status:"));
        filterPanel.add(convictionFilter);
        
        // Add search components to search panel
        searchPanel.add(searchFieldPanel, BorderLayout.CENTER);
        searchPanel.add(filterPanel, BorderLayout.SOUTH);
        
        // Table panel
        String[] columnNames = {"ID", "Name", "Gender", "National ID", "Threat Level", "Location", "Convicted", "Notes"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            private static final long serialVersionUID = 1L;
            
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        criminalTable = new JTable(tableModel);
        criminalTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        criminalTable.getTableHeader().setReorderingAllowed(false);
        
        // Enhance table header appearance
        criminalTable.getTableHeader().setBackground(primaryColor);
        criminalTable.getTableHeader().setForeground(Color.WHITE);
        criminalTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        criminalTable.getTableHeader().setBorder(BorderFactory.createLineBorder(new Color(40, 80, 140)));
        criminalTable.getTableHeader().setPreferredSize(new Dimension(0, 35));
        
        // Set column widths
        criminalTable.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
        criminalTable.getColumnModel().getColumn(1).setPreferredWidth(180); // Name
        criminalTable.getColumnModel().getColumn(2).setPreferredWidth(80);  // Gender
        criminalTable.getColumnModel().getColumn(3).setPreferredWidth(120); // National ID
        criminalTable.getColumnModel().getColumn(4).setPreferredWidth(120); // Threat Level
        criminalTable.getColumnModel().getColumn(5).setPreferredWidth(180); // Location
        criminalTable.getColumnModel().getColumn(6).setPreferredWidth(100); // Convicted
        criminalTable.getColumnModel().getColumn(7).setPreferredWidth(250); // Notes
        
        // Double-click to view details
        criminalTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    viewCriminalDetails();
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(criminalTable);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshTable());
        
        JButton viewButton = new JButton("View Details");
        viewButton.addActionListener(e -> viewCriminalDetails());
        
        buttonPanel.add(refreshButton);
        buttonPanel.add(viewButton);
        
        // Add components to main panel
        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Add panel to tabbed pane with a proper icon
        ImageIcon viewIcon = createTabIcon(new Color(50, 120, 200), "V");
        tabbedPane.addTab("View/Search", viewIcon, panel, "View and search criminal records");
        
        // Initialize table data
        refreshTable();
    }
    
    // Create the add tab
    private void createAddTab() {
        JPanel panel = createFormPanel(true);
        ImageIcon addIcon = createTabIcon(new Color(40, 180, 40), "+");
        tabbedPane.addTab("Add", addIcon, panel, "Add a new criminal record");
    }
    
    // Create the edit tab
    private void createEditTab() {
        JPanel panel = createFormPanel(false);
        ImageIcon editIcon = createTabIcon(new Color(220, 180, 40), "E");
        tabbedPane.addTab("Edit", editIcon, panel, "Edit an existing criminal record");
    }
    
    // Create the delete tab
    private void createDeleteTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // North panel - ID input
        JPanel northPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        northPanel.add(new JLabel("Criminal ID:"));
        JTextField deleteIdField = new JTextField(10);
        northPanel.add(deleteIdField);
        
        JButton searchButton = new JButton("Search");
        northPanel.add(searchButton);
        
        // Center panel - Criminal info display
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder("Criminal Information"));
        
        JTextArea infoArea = new JTextArea(10, 40);
        infoArea.setEditable(false);
        centerPanel.add(new JScrollPane(infoArea), BorderLayout.CENTER);
        
        // South panel - Delete button
        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton deleteButton = new JButton("Delete Record");
        deleteButton.setEnabled(false);
        southPanel.add(deleteButton);
        
        // Add action listeners
        searchButton.addActionListener(e -> {
            try {
                int id = Integer.parseInt(deleteIdField.getText().trim());
                try {
                    Criminal criminal = criminalDAO.read(id);
                    infoArea.setText(getCriminalDetailsText(criminal));
                    deleteButton.setEnabled(true);
                } catch (RecordNotFoundException ex) {
                    infoArea.setText("No criminal found with ID: " + id);
                    deleteButton.setEnabled(false);
                }
            } catch (NumberFormatException ex) {
                infoArea.setText("Please enter a valid ID number");
                deleteButton.setEnabled(false);
            }
        });
        
        deleteButton.addActionListener(e -> {
            try {
                int id = Integer.parseInt(deleteIdField.getText().trim());
                int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to delete this criminal record?",
                    "Confirm Deletion",
                    JOptionPane.YES_NO_OPTION
                );
                
                if (choice == JOptionPane.YES_OPTION) {
                    try {
                        criminalDAO.delete(id);
                        infoArea.setText("Criminal record deleted successfully.");
                        deleteIdField.setText("");
                        deleteButton.setEnabled(false);
                        refreshTable();
                    } catch (RecordNotFoundException ex) {
                        infoArea.setText("Error: " + ex.getMessage());
                    }
                }
            } catch (NumberFormatException ex) {
                infoArea.setText("Please enter a valid ID number");
            }
        });
        
        // Add components to main panel
        panel.add(northPanel, BorderLayout.NORTH);
        panel.add(centerPanel, BorderLayout.CENTER);
        panel.add(southPanel, BorderLayout.SOUTH);
        
        // Add panel to tabbed pane with a proper icon
        ImageIcon deleteIcon = createTabIcon(new Color(200, 50, 50), "X");
        tabbedPane.addTab("Delete", deleteIcon, panel, "Delete a criminal record");
    }
    
    // Create the statistics tab
    private void createStatsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Statistics display area
        JTextArea statsArea = new JTextArea(20, 50);
        statsArea.setEditable(false);
        
        JButton generateButton = new JButton("Generate Statistics");
        generateButton.addActionListener(e -> {
            // Use the utility class to generate statistics
            String stats = CriminalUtils.generateStatisticsReport(criminalDAO.getAll());
            statsArea.setText(stats);
        });
        
        JButton exportButton = new JButton("Export to File");
        exportButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save Statistics Report");
            
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    java.io.FileWriter writer = new java.io.FileWriter(fileChooser.getSelectedFile());
                    writer.write(statsArea.getText());
                    writer.close();
                    JOptionPane.showMessageDialog(this, "Report exported successfully!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, 
                            "Error exporting report: " + ex.getMessage(),
                            "Export Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(generateButton);
        buttonPanel.add(exportButton);
        
        // Add components to panel
        panel.add(new JScrollPane(statsArea), BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Add panel to tabbed pane with a proper icon
        ImageIcon statsIcon = createTabIcon(new Color(100, 100, 200), "S");
        tabbedPane.addTab("Statistics", statsIcon, panel, "View crime statistics");
    }
    
    // Modify createFormPanel to return a Map of its components
    private JPanel createFormPanel(boolean isAddForm) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        panel.setBackground(new Color(240, 240, 245));
        
        // Store component references locally
        Map<String, JComponent> formComponents = new HashMap<>();
        
        // Form title
        JLabel titleLabel = new JLabel(isAddForm ? "Add New Criminal Record" : "Edit Criminal Record");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        // Create tabbed panel for multiple categories of information
        JTabbedPane formTabs = new JTabbedPane();
        formTabs.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        // BASIC INFO TAB
        JPanel basicInfoPanel = new JPanel(new GridBagLayout());
        basicInfoPanel.setBackground(new Color(240, 240, 245));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Create fields for basic info
        JTextField idField = createTextField(10, !isAddForm);
        JTextField firstNameField = createTextField(20, true);
        JTextField lastNameField = createTextField(20, true);
        JComboBox<String> genderCombo = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        JTextField dobField = createTextField(10, true);
        JTextField nationalIdField = createTextField(15, true);
        JTextField locationField = createTextField(30, true);
        JCheckBox convictedCheckbox = new JCheckBox();
        
        // Add fields to the basic info panel
        int row = 0;
        
        if (!isAddForm) {
            addFormField(basicInfoPanel, gbc, "ID:", idField, row++);
        }
        
        addFormField(basicInfoPanel, gbc, "First Name*:", firstNameField, row++);
        addFormField(basicInfoPanel, gbc, "Last Name*:", lastNameField, row++);
        addFormField(basicInfoPanel, gbc, "Gender:", genderCombo, row++);
        addFormField(basicInfoPanel, gbc, "Date of Birth* (yyyy-MM-dd):", dobField, row++);
        addFormField(basicInfoPanel, gbc, "National ID:", nationalIdField, row++);
        addFormField(basicInfoPanel, gbc, "Last Known Location:", locationField, row++);
        addFormField(basicInfoPanel, gbc, "Convicted:", convictedCheckbox, row++);
        
        // Add note about threat level calculation
        JLabel threatLevelNote = new JLabel("Note: Threat level is automatically calculated based on crime history");
        threatLevelNote.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        threatLevelNote.setForeground(new Color(100, 100, 100));
        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        basicInfoPanel.add(threatLevelNote, gbc);
        
        // ADDITIONAL INFO TAB
        JPanel additionalInfoPanel = new JPanel(new GridBagLayout());
        additionalInfoPanel.setBackground(new Color(240, 240, 245));
        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.insets = new Insets(8, 8, 8, 8);
        gbc2.anchor = GridBagConstraints.WEST;
        gbc2.fill = GridBagConstraints.HORIZONTAL;
        
        // Create fields for additional info
        JTextField fingerprintIdField = createTextField(20, true);
        JTextField aliasesField = createTextField(30, true);
        JTextField heightField = createTextField(10, true);
        JTextField weightField = createTextField(10, true);
        JTextField eyeColorField = createTextField(15, true);
        JTextField hairColorField = createTextField(15, true);
        JTextField distinctiveMarksField = createTextField(30, true);
        JTextArea notesArea = new JTextArea(5, 30);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        
        // Add fields to the additional info panel
        row = 0;
        addFormField(additionalInfoPanel, gbc2, "Fingerprint ID:", fingerprintIdField, row++);
        addFormField(additionalInfoPanel, gbc2, "Aliases/Known As:", aliasesField, row++);
        addFormField(additionalInfoPanel, gbc2, "Height (cm):", heightField, row++);
        addFormField(additionalInfoPanel, gbc2, "Weight (kg):", weightField, row++);
        addFormField(additionalInfoPanel, gbc2, "Eye Color:", eyeColorField, row++);
        addFormField(additionalInfoPanel, gbc2, "Hair Color:", hairColorField, row++);
        addFormField(additionalInfoPanel, gbc2, "Distinctive Marks:", distinctiveMarksField, row++);
        
        // Notes field with scroll pane
        gbc2.gridx = 0;
        gbc2.gridy = row;
        gbc2.gridwidth = 1;
        additionalInfoPanel.add(new JLabel("Notes:"), gbc2);
        
        gbc2.gridx = 1;
        gbc2.gridwidth = 2;
        JScrollPane notesScrollPane = new JScrollPane(notesArea);
        additionalInfoPanel.add(notesScrollPane, gbc2);
        
        // RISK ASSESSMENT TAB
        JPanel riskPanel = new JPanel(new GridBagLayout());
        riskPanel.setBackground(new Color(240, 240, 245));
        GridBagConstraints gbc3 = new GridBagConstraints();
        gbc3.insets = new Insets(8, 8, 8, 8);
        gbc3.anchor = GridBagConstraints.WEST;
        gbc3.fill = GridBagConstraints.HORIZONTAL;
        
        // Create fields for risk assessment
        JCheckBox violentHistoryCheck = new JCheckBox();
        JCheckBox escapeRiskCheck = new JCheckBox();
        JCheckBox repeatOffenderCheck = new JCheckBox();
        JCheckBox mentalIllnessCheck = new JCheckBox();
        JComboBox<String> riskFactorsCombo = new JComboBox<>(new String[]{
            "None", "Drug Abuse", "Gang Affiliation", "Weapon Access", "Multiple"
        });
        JTextArea riskNotesArea = new JTextArea(4, 30);
        riskNotesArea.setLineWrap(true);
        riskNotesArea.setWrapStyleWord(true);
        
        // Add fields to the risk panel
        row = 0;
        addFormField(riskPanel, gbc3, "Violent History:", violentHistoryCheck, row++);
        addFormField(riskPanel, gbc3, "Escape Risk:", escapeRiskCheck, row++);
        addFormField(riskPanel, gbc3, "Repeat Offender:", repeatOffenderCheck, row++);
        addFormField(riskPanel, gbc3, "Mental Illness History:", mentalIllnessCheck, row++);
        addFormField(riskPanel, gbc3, "Risk Factors:", riskFactorsCombo, row++);
        
        // Risk notes field with scroll pane
        gbc3.gridx = 0;
        gbc3.gridy = row;
        gbc3.gridwidth = 1;
        riskPanel.add(new JLabel("Risk Notes:"), gbc3);
        
        gbc3.gridx = 1;
        gbc3.gridwidth = 2;
        JScrollPane riskNotesScrollPane = new JScrollPane(riskNotesArea);
        riskPanel.add(riskNotesScrollPane, gbc3);
        
        // CRIMES MANAGEMENT
        JPanel crimesPanel = new JPanel(new BorderLayout(10, 10));
        crimesPanel.setBackground(new Color(240, 240, 245));
        
        JButton manageCrimesButton = new JButton("Manage Criminal's Crimes");
        manageCrimesButton.setEnabled(!isAddForm || currentlyEditingCriminal != null);
        manageCrimesButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        manageCrimesButton.setBackground(primaryColor);
        manageCrimesButton.setForeground(Color.WHITE);
        manageCrimesButton.setFocusPainted(false);
        
        JPanel crimesButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        crimesButtonPanel.setBackground(new Color(240, 240, 245));
        crimesButtonPanel.add(manageCrimesButton);
        
        // Description label
        JLabel crimesDescription = new JLabel("<html>Add, edit, or remove crimes associated with this criminal record.<br>Threat level is automatically calculated based on crime history.</html>");
        crimesDescription.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        crimesDescription.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        crimesPanel.add(crimesDescription, BorderLayout.NORTH);
        crimesPanel.add(crimesButtonPanel, BorderLayout.CENTER);
        
        // Add tabs to the tabbed pane
        formTabs.addTab("Basic Info", basicInfoPanel);
        formTabs.addTab("Additional Info", additionalInfoPanel);
        formTabs.addTab("Risk Assessment", riskPanel);
        formTabs.addTab("Crimes", crimesPanel);
        
        // Store components in the map
        formComponents.put("idField", idField);
        formComponents.put("firstNameField", firstNameField);
        formComponents.put("lastNameField", lastNameField);
        formComponents.put("genderCombo", genderCombo);
        formComponents.put("dobField", dobField);
        formComponents.put("nationalIdField", nationalIdField);
        formComponents.put("locationField", locationField);
        formComponents.put("convictedCheckbox", convictedCheckbox);
        formComponents.put("notesArea", notesArea);
        
        // Store additional info components
        formComponents.put("fingerprintIdField", fingerprintIdField);
        formComponents.put("aliasesField", aliasesField);
        formComponents.put("heightField", heightField);
        formComponents.put("weightField", weightField);
        formComponents.put("eyeColorField", eyeColorField);
        formComponents.put("hairColorField", hairColorField);
        formComponents.put("distinctiveMarksField", distinctiveMarksField);
        
        // Store risk assessment components
        formComponents.put("violentHistoryCheck", violentHistoryCheck);
        formComponents.put("escapeRiskCheck", escapeRiskCheck);
        formComponents.put("repeatOffenderCheck", repeatOffenderCheck);
        formComponents.put("mentalIllnessCheck", mentalIllnessCheck);
        formComponents.put("riskFactorsCombo", riskFactorsCombo);
        formComponents.put("riskNotesArea", riskNotesArea);
        
        // Store manage crimes button
        formComponents.put("manageCrimesButton", manageCrimesButton);
        
        // Add focus listeners for validation
        addFocusListeners(formComponents);
        
        // Add action listener for manage crimes button
        manageCrimesButton.addActionListener(e -> {
            if (isAddForm) {
                ManageCrimesDialog dialog = new ManageCrimesDialog(this, newCriminalCrimes, true);
                dialog.setVisible(true);
            } else if (currentlyEditingCriminal != null) {
                ManageCrimesDialog dialog = new ManageCrimesDialog(this, editingCriminalCrimes, true);
                dialog.setVisible(true);
            }
        });
        
        // Create a panel to hold the form with some padding
        JPanel formContainer = new JPanel(new BorderLayout());
        formContainer.setBackground(new Color(240, 240, 245));
        formContainer.add(formTabs, BorderLayout.CENTER);
        
        // Button panel with styled buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(new Color(240, 240, 245));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        if (isAddForm) {
            JButton clearButton = createStyledButton("Clear");
            clearButton.addActionListener(e -> clearForm(formComponents));
            
            JButton addButton = createStyledButton("Add Criminal");
            addButton.addActionListener(e -> addCriminal(formComponents));
            
            buttonPanel.add(clearButton);
            buttonPanel.add(Box.createHorizontalStrut(10));
            buttonPanel.add(addButton);
        } else {
            JButton loadButton = createStyledButton("Load Criminal");
            loadButton.addActionListener(e -> {
                try {
                    int id = Integer.parseInt(idField.getText().trim());
                    // Load criminal and enable manage crimes button
                    loadCriminalForEdit(id, formComponents);
                    manageCrimesButton.setEnabled(currentlyEditingCriminal != null); // Enable if load successful
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, 
                            "Please enter a valid ID number",
                            "Input Error",
                            JOptionPane.ERROR_MESSAGE);
                    manageCrimesButton.setEnabled(false);
                }
            });
            
            JButton updateButton = createStyledButton("Update Criminal");
            updateButton.addActionListener(e -> updateCriminal(formComponents));
            
            buttonPanel.add(loadButton);
            buttonPanel.add(Box.createHorizontalStrut(10));
            buttonPanel.add(updateButton);
        }
        
        // Add components to main panel
        panel.add(formContainer, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    // Helper method to create styled text fields
    private JTextField createTextField(int columns, boolean editable) {
        JTextField field = new JTextField(columns);
        field.setEditable(editable);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180)),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        
        // Add focus highlighting with enhanced visual feedback
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBackground(focusColor);
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(primaryColor, 2),
                    BorderFactory.createEmptyBorder(7, 7, 7, 7)));
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                field.setBackground(Color.WHITE);
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(180, 180, 180)),
                    BorderFactory.createEmptyBorder(8, 8, 8, 8)));
            }
        });
        
        return field;
    }
    
    // Helper method to add a form row
    private void addFormField(JPanel panel, GridBagConstraints gbc, String labelText, JComponent component, int row) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        // Highlight required field labels
        if (labelText.contains("*")) {
            label.setForeground(requiredLabelColor);
        }
        panel.add(label, gbc);
        
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        panel.add(component, gbc);
    }
    
    // Helper method for styled buttons
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(40, 80, 140)),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)));
        button.setBackground(new Color(50, 100, 170));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(70, 120, 190));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(50, 100, 170));
            }
        });
        
        return button;
    }
    
    // Refresh the table with filtered data
    private void refreshTable() {
        // Clear existing data
        tableModel.setRowCount(0);
        
        // Get all criminals
        List<Criminal> criminals = criminalDAO.getAll();
        
        // Apply search filter if present
        String searchText = searchField.getText().trim();
        if (!searchText.isEmpty()) {
            criminals = CriminalUtils.searchCriminals(criminals, searchText);
        }
        
        // Apply threat level filter if selected
        String selectedThreat = (String) threatFilter.getSelectedItem();
        if (!"All Threat Levels".equals(selectedThreat)) {
            criminals = CriminalUtils.filterCriminals(criminals, 
                    c -> selectedThreat.equals(c.getThreatLevel()));
        }
        
        // Apply conviction filter if selected
        String convictionStatus = (String) convictionFilter.getSelectedItem();
        if (!"All Conviction Status".equals(convictionStatus)) {
            boolean convicted = "Convicted".equals(convictionStatus);
            criminals = CriminalUtils.filterCriminals(criminals, 
                    c -> c.isConvicted() == convicted);
        }
        
        // Add filtered criminals to table
        for (Criminal criminal : criminals) {
            Object[] row = {
                criminal.getId(),
                criminal.getFullName(),
                criminal.getGender(),
                criminal.getNationalId(),
                CriminalUtils.formatThreatLevel(criminal.getThreatLevel()),
                criminal.getLastKnownLocation(),
                criminal.isConvicted() ? "Yes" : "No",
                criminal.getNotes()
            };
            tableModel.addRow(row);
        }
    }
    
    // View details of a selected criminal
    private void viewCriminalDetails() {
        int selectedRow = criminalTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                    "Please select a criminal record to view",
                    "Selection Required",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int id = (int) criminalTable.getValueAt(selectedRow, 0);
        
        try {
            Criminal criminal = criminalDAO.read(id);
            JTextArea detailsArea = new JTextArea(20, 50);
            detailsArea.setText(getCriminalDetailsText(criminal));
            detailsArea.setEditable(false);
            
            JScrollPane scrollPane = new JScrollPane(detailsArea);
            
            JOptionPane.showMessageDialog(this,
                    scrollPane,
                    "Criminal Details - " + criminal.getFullName(),
                    JOptionPane.INFORMATION_MESSAGE);
            
        } catch (RecordNotFoundException e) {
            JOptionPane.showMessageDialog(this,
                    "Error: " + e.getMessage(),
                    "Record Not Found",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Get details text for a criminal
    private String getCriminalDetailsText(Criminal criminal) {
        StringBuilder details = new StringBuilder();
        
        // Basic information section
        details.append("=== BASIC INFORMATION ===\n");
        details.append("ID: ").append(criminal.getId()).append("\n");
        details.append("Name: ").append(criminal.getFullName()).append("\n");
        details.append("Gender: ").append(criminal.getGender()).append("\n");
        details.append("Date of Birth: ").append(
                criminal.getDateOfBirth() != null ? 
                CriminalUtils.formatDate(criminal.getDateOfBirth()) : "Unknown"
        ).append("\n");
        details.append("National ID: ").append(criminal.getNationalId()).append("\n");
        details.append("Threat Level: ").append(criminal.getThreatLevel()).append("\n");
        details.append("Convicted: ").append(criminal.isConvicted() ? "Yes" : "No").append("\n");
        details.append("Last Known Location: ").append(criminal.getLastKnownLocation()).append("\n");
        details.append("Notes: ").append(criminal.getNotes()).append("\n\n");
        
        // Physical description section
        details.append("=== PHYSICAL DESCRIPTION ===\n");
        
        if (criminal.getAdditionalData() != null && !criminal.getAdditionalData().isEmpty()) {
            Map<String, Object> additionalData = criminal.getAdditionalData();
            
            details.append("Fingerprint ID: ").append(criminal.getFingerprintId()).append("\n");
            details.append("Aliases: ").append(criminal.getAliases()).append("\n");
            
            if (criminal.getHeight() != null) {
                details.append("Height: ").append(criminal.getHeight()).append(" cm\n");
            } else {
                details.append("Height: Unknown\n");
            }
            
            if (criminal.getWeight() != null) {
                details.append("Weight: ").append(criminal.getWeight()).append(" kg\n");
            } else {
                details.append("Weight: Unknown\n");
            }
            
            details.append("Eye Color: ").append(criminal.getEyeColor()).append("\n");
            details.append("Hair Color: ").append(criminal.getHairColor()).append("\n");
            details.append("Distinctive Marks: ").append(criminal.getDistinctiveMarks()).append("\n\n");
        } else {
            details.append("No detailed physical description available.\n\n");
        }
        
        // Risk assessment section
        details.append("=== RISK ASSESSMENT ===\n");
        
        if (criminal.getRiskData() != null && !criminal.getRiskData().isEmpty()) {
            Map<String, Object> riskData = criminal.getRiskData();
            
            details.append("Violent History: ").append(criminal.hasViolentHistory() ? "Yes" : "No").append("\n");
            details.append("Escape Risk: ").append(criminal.isEscapeRisk() ? "Yes" : "No").append("\n");
            
            Boolean repeatOffender = (Boolean) riskData.get("repeatOffender");
            details.append("Repeat Offender: ").append(repeatOffender != null && repeatOffender ? "Yes" : "No").append("\n");
            
            Boolean mentalIllness = (Boolean) riskData.get("mentalIllness");
            details.append("Mental Illness History: ").append(mentalIllness != null && mentalIllness ? "Yes" : "No").append("\n");
            
            String riskFactors = (String) riskData.get("riskFactors");
            details.append("Risk Factors: ").append(riskFactors != null ? riskFactors : "None").append("\n");
            
            details.append("Risk Notes: ").append(criminal.getRiskNotes()).append("\n\n");
        } else {
            details.append("No risk assessment data available.\n\n");
        }
        
        // Crime history section
        details.append("=== CRIME HISTORY ===\n");
        if (criminal.getCrimeHistory().isEmpty()) {
            details.append("No crimes recorded.");
        } else {
            details.append("Total Crimes: ").append(criminal.getCrimeHistory().size()).append("\n\n");
            for (Crime crime : criminal.getCrimeHistory()) {
                details.append("- Type: ").append(crime.getType()).append("\n");
                details.append("  Date: ").append(CriminalUtils.formatDate(crime.getDate())).append("\n");
                details.append("  Location: ").append(crime.getLocation()).append("\n");
                details.append("  Severity: ");
                
                switch (crime.getSeverity()) {
                    case Crime.SEVERITY_HIGH:
                        details.append("High");
                        break;
                    case Crime.SEVERITY_MEDIUM:
                        details.append("Medium");
                        break;
                    default:
                        details.append("Low");
                }
                details.append("\n");
                
                details.append("  Solved: ").append(crime.isSolved() ? "Yes" : "No").append("\n");
                details.append("  Description: ").append(crime.getDescription()).append("\n\n");
            }
        }
        
        return details.toString();
    }
    
    // Clear the form - takes the component map as input
    private void clearForm(Map<String, JComponent> formComponents) {
        // Clear basic info fields
        JTextField idField = (JTextField) formComponents.get("idField");
        JTextField firstNameField = (JTextField) formComponents.get("firstNameField");
        JTextField lastNameField = (JTextField) formComponents.get("lastNameField");
        JComboBox<String> genderCombo = (JComboBox<String>) formComponents.get("genderCombo");
        JTextField dobField = (JTextField) formComponents.get("dobField");
        JTextField nationalIdField = (JTextField) formComponents.get("nationalIdField");
        JTextField locationField = (JTextField) formComponents.get("locationField");
        JCheckBox convictedCheckbox = (JCheckBox) formComponents.get("convictedCheckbox");
        JTextArea notesArea = (JTextArea) formComponents.get("notesArea");
        
        // Clear additional info fields
        JTextField fingerprintIdField = (JTextField) formComponents.get("fingerprintIdField");
        JTextField aliasesField = (JTextField) formComponents.get("aliasesField");
        JTextField heightField = (JTextField) formComponents.get("heightField");
        JTextField weightField = (JTextField) formComponents.get("weightField");
        JTextField eyeColorField = (JTextField) formComponents.get("eyeColorField");
        JTextField hairColorField = (JTextField) formComponents.get("hairColorField");
        JTextField distinctiveMarksField = (JTextField) formComponents.get("distinctiveMarksField");
        
        // Clear risk assessment fields
        JCheckBox violentHistoryCheck = (JCheckBox) formComponents.get("violentHistoryCheck");
        JCheckBox escapeRiskCheck = (JCheckBox) formComponents.get("escapeRiskCheck");
        JCheckBox repeatOffenderCheck = (JCheckBox) formComponents.get("repeatOffenderCheck");
        JCheckBox mentalIllnessCheck = (JCheckBox) formComponents.get("mentalIllnessCheck");
        JComboBox<String> riskFactorsCombo = (JComboBox<String>) formComponents.get("riskFactorsCombo");
        JTextArea riskNotesArea = (JTextArea) formComponents.get("riskNotesArea");

        // Reset basic fields
        idField.setText("");
        firstNameField.setText("");
        lastNameField.setText("");
        genderCombo.setSelectedIndex(0);
        dobField.setText("yyyy-MM-dd"); // Reset placeholder
        dobField.setForeground(Color.GRAY); // Reset placeholder color
        nationalIdField.setText("");
        locationField.setText("");
        convictedCheckbox.setSelected(false);
        notesArea.setText("");
        
        // Reset additional info fields
        fingerprintIdField.setText("");
        aliasesField.setText("");
        heightField.setText("");
        weightField.setText("");
        eyeColorField.setText("");
        hairColorField.setText("");
        distinctiveMarksField.setText("");
        
        // Reset risk assessment fields
        violentHistoryCheck.setSelected(false);
        escapeRiskCheck.setSelected(false);
        repeatOffenderCheck.setSelected(false);
        mentalIllnessCheck.setSelected(false);
        riskFactorsCombo.setSelectedIndex(0);
        riskNotesArea.setText("");
        
        // Reset any error highlighting backgrounds
        idField.setBackground(Color.WHITE);
        firstNameField.setBackground(Color.WHITE);
        lastNameField.setBackground(Color.WHITE);
        dobField.setBackground(Color.WHITE);
        nationalIdField.setBackground(Color.WHITE);
        locationField.setBackground(Color.WHITE);
        heightField.setBackground(Color.WHITE);
        weightField.setBackground(Color.WHITE);
        
        // Also reset borders to default
        Border defaultBorder = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180)),
            BorderFactory.createEmptyBorder(8, 8, 8, 8));
        idField.setBorder(defaultBorder);
        firstNameField.setBorder(defaultBorder);
        lastNameField.setBorder(defaultBorder);
        dobField.setBorder(defaultBorder);
        nationalIdField.setBorder(defaultBorder);
        locationField.setBorder(defaultBorder);
        heightField.setBorder(defaultBorder);
        weightField.setBorder(defaultBorder);

        // Clear temporary crime lists and editing state
        newCriminalCrimes.clear();
        editingCriminalCrimes.clear();
        currentlyEditingCriminal = null;
        
        // Reset manage crimes button if it exists in the map
        if(formComponents.containsKey("manageCrimesButton")) {
            ((JButton)formComponents.get("manageCrimesButton")).setEnabled(false);
        }
    }
    
    // Add a new criminal record - takes the component map as input
    private void addCriminal(Map<String, JComponent> formComponents) {
        // Get basic fields
        JTextField firstNameField = (JTextField) formComponents.get("firstNameField");
        JTextField lastNameField = (JTextField) formComponents.get("lastNameField");
        JTextField dobField = (JTextField) formComponents.get("dobField");
        JComboBox<String> genderCombo = (JComboBox<String>) formComponents.get("genderCombo");
        JTextField nationalIdField = (JTextField) formComponents.get("nationalIdField");
        JTextField locationField = (JTextField) formComponents.get("locationField");
        JCheckBox convictedCheckbox = (JCheckBox) formComponents.get("convictedCheckbox");
        JTextArea notesArea = (JTextArea) formComponents.get("notesArea");
        
        // Get additional info fields
        JTextField fingerprintIdField = (JTextField) formComponents.get("fingerprintIdField");
        JTextField aliasesField = (JTextField) formComponents.get("aliasesField");
        JTextField heightField = (JTextField) formComponents.get("heightField");
        JTextField weightField = (JTextField) formComponents.get("weightField");
        JTextField eyeColorField = (JTextField) formComponents.get("eyeColorField");
        JTextField hairColorField = (JTextField) formComponents.get("hairColorField");
        JTextField distinctiveMarksField = (JTextField) formComponents.get("distinctiveMarksField");
        
        // Get risk assessment fields
        JCheckBox violentHistoryCheck = (JCheckBox) formComponents.get("violentHistoryCheck");
        JCheckBox escapeRiskCheck = (JCheckBox) formComponents.get("escapeRiskCheck");
        JCheckBox repeatOffenderCheck = (JCheckBox) formComponents.get("repeatOffenderCheck");
        JCheckBox mentalIllnessCheck = (JCheckBox) formComponents.get("mentalIllnessCheck");
        JComboBox<String> riskFactorsCombo = (JComboBox<String>) formComponents.get("riskFactorsCombo");
        JTextArea riskNotesArea = (JTextArea) formComponents.get("riskNotesArea");

        // Reset any error highlighting first
        firstNameField.setBackground(Color.WHITE);
        lastNameField.setBackground(Color.WHITE);
        dobField.setBackground(Color.WHITE);
        
        // Reset borders
        Border defaultBorder = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180)),
            BorderFactory.createEmptyBorder(7, 7, 7, 7));
        firstNameField.setBorder(defaultBorder);
        lastNameField.setBorder(defaultBorder);
        dobField.setBorder(defaultBorder);

        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String dobText = dobField.getText().trim();
        
        boolean isValid = true;
        StringBuilder errorMessage = new StringBuilder("Please correct the following issues:\n");
        Border errorBorder = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.RED, 2),
            BorderFactory.createEmptyBorder(7, 7, 7, 7));

        // Validate required fields
        if (firstName.isEmpty()) {
            isValid = false;
            errorMessage.append("- First Name is required\n");
            firstNameField.setBackground(errorColor);
            firstNameField.setBorder(errorBorder);
        }
        
        if (lastName.isEmpty()) {
            isValid = false;
            errorMessage.append("- Last Name is required\n");
            lastNameField.setBackground(errorColor);
            lastNameField.setBorder(errorBorder);
        }
        
        if (dobText.isEmpty() || "yyyy-MM-dd".equals(dobText)) {
            isValid = false;
            errorMessage.append("- Date of Birth is required\n");
            dobField.setBackground(errorColor);
            dobField.setBorder(errorBorder);
        } else {
            try {
                CriminalUtils.parseDate(dobText);
            } catch (ParseException e) {
                isValid = false;
                errorMessage.append("- Invalid Date of Birth format. Please use yyyy-MM-dd\n");
                dobField.setBackground(errorColor);
                dobField.setBorder(errorBorder);
            }
        }
        
        // Validate height and weight as numbers if provided
        if (!heightField.getText().trim().isEmpty()) {
            try {
                Integer.parseInt(heightField.getText().trim());
            } catch (NumberFormatException e) {
                isValid = false;
                errorMessage.append("- Height must be a number\n");
                heightField.setBackground(errorColor);
                heightField.setBorder(errorBorder);
            }
        }
        
        if (!weightField.getText().trim().isEmpty()) {
            try {
                Integer.parseInt(weightField.getText().trim());
            } catch (NumberFormatException e) {
                isValid = false;
                errorMessage.append("- Weight must be a number\n");
                weightField.setBackground(errorColor);
                weightField.setBorder(errorBorder);
            }
        }
        
        if (!isValid) {
            JOptionPane.showMessageDialog(this, 
                errorMessage.toString(), 
                "Validation Error", 
                JOptionPane.ERROR_MESSAGE);
            
            // Set focus to the first field with error
            if (firstName.isEmpty()) {
                firstNameField.requestFocusInWindow();
            } else if (lastName.isEmpty()) {
                lastNameField.requestFocusInWindow();
            } else {
                dobField.requestFocusInWindow();
            }
            
            return;
        }
        
        try {
            // Create a new Criminal object
            Criminal criminal = new Criminal();
            
            // Set basic info
            criminal.setFirstName(firstName);
            criminal.setLastName(lastName);
            criminal.setGender((String) genderCombo.getSelectedItem());
            criminal.setNationalId(nationalIdField.getText().trim());
            criminal.setLastKnownLocation(locationField.getText().trim());
            criminal.setNotes(notesArea.getText().trim());
            criminal.setConvicted(convictedCheckbox.isSelected());
            
            // Set crime history from the temporary list
            criminal.setCrimeHistory(new ArrayList<>(newCriminalCrimes));

            // Parse date
            Date dob = CriminalUtils.parseDate(dobText);
            criminal.setDateOfBirth(dob);
            
            // Set additional info using data properties
            Map<String, Object> additionalInfo = new HashMap<>();
            additionalInfo.put("fingerprintId", fingerprintIdField.getText().trim());
            additionalInfo.put("aliases", aliasesField.getText().trim());
            
            if (!heightField.getText().trim().isEmpty()) {
                additionalInfo.put("height", Integer.parseInt(heightField.getText().trim()));
            }
            
            if (!weightField.getText().trim().isEmpty()) {
                additionalInfo.put("weight", Integer.parseInt(weightField.getText().trim()));
            }
            
            additionalInfo.put("eyeColor", eyeColorField.getText().trim());
            additionalInfo.put("hairColor", hairColorField.getText().trim());
            additionalInfo.put("distinctiveMarks", distinctiveMarksField.getText().trim());
            
            // Set risk assessment info
            Map<String, Object> riskInfo = new HashMap<>();
            riskInfo.put("violentHistory", violentHistoryCheck.isSelected());
            riskInfo.put("escapeRisk", escapeRiskCheck.isSelected());
            riskInfo.put("repeatOffender", repeatOffenderCheck.isSelected());
            riskInfo.put("mentalIllness", mentalIllnessCheck.isSelected());
            riskInfo.put("riskFactors", riskFactorsCombo.getSelectedItem());
            riskInfo.put("riskNotes", riskNotesArea.getText().trim());
            
            // Store additional data in the criminal object
            criminal.setAdditionalData(additionalInfo);
            criminal.setRiskData(riskInfo);
            
            // Save the criminal record
            int id = criminalDAO.create(criminal);
            
            JOptionPane.showMessageDialog(this,
                    "Criminal record added successfully. ID: " + id,
                    "Record Added",
                    JOptionPane.INFORMATION_MESSAGE);
            
            // Clear the form and refresh the table
            clearForm(formComponents);
            newCriminalCrimes.clear();
            refreshTable();
            
        } catch (Exception e) {
            System.err.println("Error during record addition: " + e.getMessage());
            JOptionPane.showMessageDialog(this,
                    "Error adding criminal record: " + e.getMessage(),
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Load a criminal record for editing - takes the component map as input
    private void loadCriminalForEdit(int id, Map<String, JComponent> formComponents) {
        // Get basic info fields
        JTextField idField = (JTextField) formComponents.get("idField");
        JTextField firstNameField = (JTextField) formComponents.get("firstNameField");
        JTextField lastNameField = (JTextField) formComponents.get("lastNameField");
        JComboBox<String> genderCombo = (JComboBox<String>) formComponents.get("genderCombo");
        JTextField dobField = (JTextField) formComponents.get("dobField");
        JTextField nationalIdField = (JTextField) formComponents.get("nationalIdField");
        JTextField locationField = (JTextField) formComponents.get("locationField");
        JCheckBox convictedCheckbox = (JCheckBox) formComponents.get("convictedCheckbox");
        JTextArea notesArea = (JTextArea) formComponents.get("notesArea");
        
        // Get additional info fields
        JTextField fingerprintIdField = (JTextField) formComponents.get("fingerprintIdField");
        JTextField aliasesField = (JTextField) formComponents.get("aliasesField");
        JTextField heightField = (JTextField) formComponents.get("heightField");
        JTextField weightField = (JTextField) formComponents.get("weightField");
        JTextField eyeColorField = (JTextField) formComponents.get("eyeColorField");
        JTextField hairColorField = (JTextField) formComponents.get("hairColorField");
        JTextField distinctiveMarksField = (JTextField) formComponents.get("distinctiveMarksField");
        
        // Get risk assessment fields
        JCheckBox violentHistoryCheck = (JCheckBox) formComponents.get("violentHistoryCheck");
        JCheckBox escapeRiskCheck = (JCheckBox) formComponents.get("escapeRiskCheck");
        JCheckBox repeatOffenderCheck = (JCheckBox) formComponents.get("repeatOffenderCheck");
        JCheckBox mentalIllnessCheck = (JCheckBox) formComponents.get("mentalIllnessCheck");
        JComboBox<String> riskFactorsCombo = (JComboBox<String>) formComponents.get("riskFactorsCombo");
        JTextArea riskNotesArea = (JTextArea) formComponents.get("riskNotesArea");

        try {
            Criminal criminal = criminalDAO.read(id);
            currentlyEditingCriminal = criminal; // Store the loaded criminal
            
            // Populate basic info fields
            idField.setText(String.valueOf(criminal.getId()));
            firstNameField.setText(criminal.getFirstName());
            lastNameField.setText(criminal.getLastName());
            nationalIdField.setText(criminal.getNationalId());
            
            if (criminal.getDateOfBirth() != null) {
                dobField.setText(CriminalUtils.formatDate(criminal.getDateOfBirth()));
                dobField.setForeground(Color.BLACK); // Ensure text color is correct
            } else {
                dobField.setText("yyyy-MM-dd"); // Use placeholder if no DOB
                dobField.setForeground(Color.GRAY);
            }
            
            // Set gender
            genderCombo.setSelectedItem(criminal.getGender());
            // Fallback if gender not found (optional)
            if (genderCombo.getSelectedItem() == null && genderCombo.getItemCount() > 0) {
                 genderCombo.setSelectedIndex(0);
            }
            
            locationField.setText(criminal.getLastKnownLocation());
            notesArea.setText(criminal.getNotes());
            convictedCheckbox.setSelected(criminal.isConvicted());
            
            // Populate additional info fields
            if (criminal.getAdditionalData() != null) {
                fingerprintIdField.setText(criminal.getFingerprintId());
                aliasesField.setText(criminal.getAliases());
                
                if (criminal.getHeight() != null) {
                    heightField.setText(criminal.getHeight().toString());
                }
                
                if (criminal.getWeight() != null) {
                    weightField.setText(criminal.getWeight().toString());
                }
                
                eyeColorField.setText(criminal.getEyeColor());
                hairColorField.setText(criminal.getHairColor());
                distinctiveMarksField.setText(criminal.getDistinctiveMarks());
            }
            
            // Populate risk assessment fields
            if (criminal.getRiskData() != null) {
                Map<String, Object> riskData = criminal.getRiskData();
                
                Boolean violentHistory = (Boolean) riskData.get("violentHistory");
                if (violentHistory != null) {
                    violentHistoryCheck.setSelected(violentHistory);
                }
                
                Boolean escapeRisk = (Boolean) riskData.get("escapeRisk");
                if (escapeRisk != null) {
                    escapeRiskCheck.setSelected(escapeRisk);
                }
                
                Boolean repeatOffender = (Boolean) riskData.get("repeatOffender");
                if (repeatOffender != null) {
                    repeatOffenderCheck.setSelected(repeatOffender);
                }
                
                Boolean mentalIllness = (Boolean) riskData.get("mentalIllness");
                if (mentalIllness != null) {
                    mentalIllnessCheck.setSelected(mentalIllness);
                }
                
                String riskFactors = (String) riskData.get("riskFactors");
                if (riskFactors != null) {
                    riskFactorsCombo.setSelectedItem(riskFactors);
                }
                
                String riskNotes = (String) riskData.get("riskNotes");
                if (riskNotes != null) {
                    riskNotesArea.setText(riskNotes);
                }
            }

            // Reset validation states (borders/backgrounds)
            Border defaultBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180)),
                BorderFactory.createEmptyBorder(8, 8, 8, 8));
            idField.setBackground(Color.WHITE); idField.setBorder(defaultBorder);
            firstNameField.setBackground(Color.WHITE); firstNameField.setBorder(defaultBorder);
            lastNameField.setBackground(Color.WHITE); lastNameField.setBorder(defaultBorder);
            dobField.setBackground(Color.WHITE); dobField.setBorder(defaultBorder);
            nationalIdField.setBackground(Color.WHITE); nationalIdField.setBorder(defaultBorder);
            locationField.setBackground(Color.WHITE); locationField.setBorder(defaultBorder);
            heightField.setBackground(Color.WHITE); heightField.setBorder(defaultBorder);
            weightField.setBackground(Color.WHITE); weightField.setBorder(defaultBorder);

            // Initialize the editing crime list with a copy from the loaded criminal
            editingCriminalCrimes = new ArrayList<>(criminal.getCrimeHistory());

        } catch (RecordNotFoundException e) {
            currentlyEditingCriminal = null; // Clear if not found
            editingCriminalCrimes.clear(); // Clear list if not found
            JOptionPane.showMessageDialog(this,
                    "Error: " + e.getMessage(),
                    "Record Not Found",
                    JOptionPane.ERROR_MESSAGE);
             clearForm(formComponents);
        }
    }
    
    // Update a criminal record - takes the component map as input
    private void updateCriminal(Map<String, JComponent> formComponents) {
        // Get basic info fields
        JTextField idField = (JTextField) formComponents.get("idField");
        JTextField firstNameField = (JTextField) formComponents.get("firstNameField");
        JTextField lastNameField = (JTextField) formComponents.get("lastNameField");
        JComboBox<String> genderCombo = (JComboBox<String>) formComponents.get("genderCombo");
        JTextField dobField = (JTextField) formComponents.get("dobField");
        JTextField nationalIdField = (JTextField) formComponents.get("nationalIdField");
        JTextField locationField = (JTextField) formComponents.get("locationField");
        JCheckBox convictedCheckbox = (JCheckBox) formComponents.get("convictedCheckbox");
        JTextArea notesArea = (JTextArea) formComponents.get("notesArea");
        
        // Get additional info fields
        JTextField fingerprintIdField = (JTextField) formComponents.get("fingerprintIdField");
        JTextField aliasesField = (JTextField) formComponents.get("aliasesField");
        JTextField heightField = (JTextField) formComponents.get("heightField");
        JTextField weightField = (JTextField) formComponents.get("weightField");
        JTextField eyeColorField = (JTextField) formComponents.get("eyeColorField");
        JTextField hairColorField = (JTextField) formComponents.get("hairColorField");
        JTextField distinctiveMarksField = (JTextField) formComponents.get("distinctiveMarksField");
        
        // Get risk assessment fields
        JCheckBox violentHistoryCheck = (JCheckBox) formComponents.get("violentHistoryCheck");
        JCheckBox escapeRiskCheck = (JCheckBox) formComponents.get("escapeRiskCheck");
        JCheckBox repeatOffenderCheck = (JCheckBox) formComponents.get("repeatOffenderCheck");
        JCheckBox mentalIllnessCheck = (JCheckBox) formComponents.get("mentalIllnessCheck");
        JComboBox<String> riskFactorsCombo = (JComboBox<String>) formComponents.get("riskFactorsCombo");
        JTextArea riskNotesArea = (JTextArea) formComponents.get("riskNotesArea");

        // Reset any error highlighting first
        idField.setBackground(Color.WHITE);
        firstNameField.setBackground(Color.WHITE);
        lastNameField.setBackground(Color.WHITE);
        dobField.setBackground(Color.WHITE);
        heightField.setBackground(Color.WHITE);
        weightField.setBackground(Color.WHITE);
        
        Border defaultBorder = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180)),
            BorderFactory.createEmptyBorder(8, 8, 8, 8));
        idField.setBorder(defaultBorder);
        firstNameField.setBorder(defaultBorder);
        lastNameField.setBorder(defaultBorder);
        dobField.setBorder(defaultBorder);
        heightField.setBorder(defaultBorder);
        weightField.setBorder(defaultBorder);
        
        String idText = idField.getText().trim();
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        
        boolean isValid = true;
        StringBuilder errorMessage = new StringBuilder("Please correct the following issues:\n");
        Border errorBorder = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.RED, 2),
            BorderFactory.createEmptyBorder(7, 7, 7, 7));
        
        // Validate required fields with better error handling
        int criminalId = -1;
        if (idText.isEmpty()) {
            idField.setBackground(errorColor);
            idField.setBorder(errorBorder);
            errorMessage.append("- ID is required\n");
            isValid = false;
        } else {
            try {
                 criminalId = Integer.parseInt(idText);
             } catch (NumberFormatException e) {
                 idField.setBackground(errorColor);
                 idField.setBorder(errorBorder);
                 errorMessage.append("- ID must be a valid number\n");
                 isValid = false;
             }
        }
        
        if (firstName.isEmpty()) {
            firstNameField.setBackground(errorColor);
            firstNameField.setBorder(errorBorder);
            errorMessage.append("- First Name is required\n");
            isValid = false;
        }
        
        if (lastName.isEmpty()) {
            lastNameField.setBackground(errorColor);
            lastNameField.setBorder(errorBorder);
            errorMessage.append("- Last Name is required\n");
            isValid = false;
        }
        
        // Validate date format if entered
        String dobText = dobField.getText().trim();
        if (!dobText.isEmpty() && !dobText.equals("yyyy-MM-dd")) {
            try {
                CriminalUtils.parseDate(dobText);
            } catch (ParseException e) {
                dobField.setBackground(errorColor);
                dobField.setBorder(errorBorder);
                errorMessage.append("- Date of Birth must be in format yyyy-MM-dd\n");
                isValid = false;
            }
        }
        
        // Validate height and weight as numbers if provided
        if (!heightField.getText().trim().isEmpty()) {
            try {
                Integer.parseInt(heightField.getText().trim());
            } catch (NumberFormatException e) {
                heightField.setBackground(errorColor);
                heightField.setBorder(errorBorder);
                errorMessage.append("- Height must be a number\n");
                isValid = false;
            }
        }
        
        if (!weightField.getText().trim().isEmpty()) {
            try {
                Integer.parseInt(weightField.getText().trim());
            } catch (NumberFormatException e) {
                weightField.setBackground(errorColor);
                weightField.setBorder(errorBorder);
                errorMessage.append("- Weight must be a number\n");
                isValid = false;
            }
        }
        
        if (!isValid) {
            JOptionPane.showMessageDialog(this, 
                errorMessage.toString(), 
                "Validation Error", 
                JOptionPane.ERROR_MESSAGE);
            
            // Set focus to the first field with error
            if (idText.isEmpty() || (criminalId == -1 && !idText.isEmpty())) {
                idField.requestFocusInWindow();
            } else if (firstName.isEmpty()) {
                firstNameField.requestFocusInWindow();
            } else if (lastName.isEmpty()) {
                lastNameField.requestFocusInWindow();
            } else { // DOB error
                 dobField.requestFocusInWindow();
            }
            
            return;
        }
        
        try {
            // Retrieve the existing criminal using the validated ID
            Criminal criminal = criminalDAO.read(criminalId);
            
            // Update basic info
            criminal.setFirstName(firstName);
            criminal.setLastName(lastName);
            criminal.setGender((String) genderCombo.getSelectedItem());
            criminal.setNationalId(nationalIdField.getText().trim());
            criminal.setLastKnownLocation(locationField.getText().trim());
            criminal.setNotes(notesArea.getText().trim());
            criminal.setConvicted(convictedCheckbox.isSelected());
            
            // Update crime history from the temporary list
            criminal.setCrimeHistory(new ArrayList<>(editingCriminalCrimes)); // Use a copy
            
            // Parse date if provided
            if (!dobText.isEmpty() && !dobText.equals("yyyy-MM-dd")) {
                try {
                    Date dob = CriminalUtils.parseDate(dobText);
                    criminal.setDateOfBirth(dob);
                } catch (ParseException e) {
                    // This shouldn't happen since we validated above
                }
            }
            
            // Update additional info
            Map<String, Object> additionalInfo = new HashMap<>();
            additionalInfo.put("fingerprintId", fingerprintIdField.getText().trim());
            additionalInfo.put("aliases", aliasesField.getText().trim());
            
            if (!heightField.getText().trim().isEmpty()) {
                additionalInfo.put("height", Integer.parseInt(heightField.getText().trim()));
            }
            
            if (!weightField.getText().trim().isEmpty()) {
                additionalInfo.put("weight", Integer.parseInt(weightField.getText().trim()));
            }
            
            additionalInfo.put("eyeColor", eyeColorField.getText().trim());
            additionalInfo.put("hairColor", hairColorField.getText().trim());
            additionalInfo.put("distinctiveMarks", distinctiveMarksField.getText().trim());
            criminal.setAdditionalData(additionalInfo);
            
            // Update risk assessment info
            Map<String, Object> riskInfo = new HashMap<>();
            riskInfo.put("violentHistory", violentHistoryCheck.isSelected());
            riskInfo.put("escapeRisk", escapeRiskCheck.isSelected());
            riskInfo.put("repeatOffender", repeatOffenderCheck.isSelected());
            riskInfo.put("mentalIllness", mentalIllnessCheck.isSelected());
            riskInfo.put("riskFactors", riskFactorsCombo.getSelectedItem());
            riskInfo.put("riskNotes", riskNotesArea.getText().trim());
            criminal.setRiskData(riskInfo);
            
            // Update the criminal record
            criminalDAO.update(criminal);
            
            JOptionPane.showMessageDialog(this,
                    "Criminal record updated successfully",
                    "Record Updated",
                    JOptionPane.INFORMATION_MESSAGE);
            
            // Clear the form and refresh the table
            clearForm(formComponents); 
            currentlyEditingCriminal = null;
            editingCriminalCrimes.clear();
            ((JButton)formComponents.get("manageCrimesButton")).setEnabled(false);
            refreshTable();
            
        } catch (RecordNotFoundException e) {
            JOptionPane.showMessageDialog(this,
                    "Error: " + e.getMessage(),
                    "Record Not Found",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Add new helper method to create icons
    private ImageIcon createDefaultIcon() {
        // Create a simple icon programmatically
        BufferedImage image = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw a shield
        g2d.setColor(new Color(70, 130, 180));
        g2d.fillRoundRect(2, 2, 28, 28, 8, 8);
        g2d.setColor(new Color(200, 200, 200));
        g2d.drawRoundRect(2, 2, 28, 28, 8, 8);
        
        // Draw "C" for CIRMS
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 18));
        g2d.drawString("C", 11, 22);
        
        g2d.dispose();
        return new ImageIcon(image);
    }
    
    // Add helper method to create tab icons
    private ImageIcon createTabIcon(Color color, String text) {
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw rounded rectangle background
        g2d.setColor(color);
        g2d.fillRoundRect(0, 0, 15, 15, 4, 4);
        
        // Draw text
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 10));
        FontMetrics fm = g2d.getFontMetrics();
        int x = (16 - fm.stringWidth(text)) / 2;
        int y = ((16 - fm.getHeight()) / 2) + fm.getAscent();
        g2d.drawString(text, x, y);
        
        g2d.dispose();
        return new ImageIcon(image);
    }
    
    // Add a help method
    private void showHelp() {
        JPanel helpPanel = new JPanel(new BorderLayout(10, 10));
        helpPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel helpTitle = new JLabel("CIRMS Help", JLabel.CENTER);
        helpTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        helpPanel.add(helpTitle, BorderLayout.NORTH);
        
        JTextArea helpText = new JTextArea();
        helpText.setEditable(false);
        helpText.setLineWrap(true);
        helpText.setWrapStyleWord(true);
        helpText.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        helpText.setText(
            "Criminal Intelligence & Record Management System (CIRMS)\n\n" +
            "This application allows you to manage criminal records in the system:\n\n" +
            "1. View Tab: Browse, search, and filter criminal records\n" +
            "2. Add Tab: Create new criminal records\n" +
            "3. Edit Tab: Modify existing criminal records\n" +
            "4. Delete Tab: Remove criminal records from the system\n" +
            "5. Statistics Tab: View reports and analytics on criminal data\n\n" +
            "Required fields are marked with an asterisk (*) and must be completed."
        );
        
        JScrollPane scrollPane = new JScrollPane(helpText);
        helpPanel.add(scrollPane, BorderLayout.CENTER);
        
        JOptionPane.showMessageDialog(
            this,
            helpPanel,
            "CIRMS Help",
            JOptionPane.PLAIN_MESSAGE
        );
    }
    
    // Main method
    public static void main(String[] args) {
        try {
            // Set look and feel to system default
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Create and display the GUI
        SwingUtilities.invokeLater(() -> {
            CriminalRecordGUI gui = new CriminalRecordGUI();
            gui.setVisible(true);
        });
    }
    
    private void addFocusListeners(Map<String, JComponent> formComponents) {
        JTextField firstNameField = (JTextField) formComponents.get("firstNameField");
        JTextField lastNameField = (JTextField) formComponents.get("lastNameField");
        JTextField dobField = (JTextField) formComponents.get("dobField");
        
        // First Name field focus listener
        firstNameField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                firstNameField.setBackground(Color.WHITE);
                firstNameField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(primaryColor, 2),
                    BorderFactory.createEmptyBorder(7, 7, 7, 7)));
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                if (firstNameField.getText().trim().isEmpty()) {
                    firstNameField.setBackground(errorColor);
                    firstNameField.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Color.RED, 2),
                        BorderFactory.createEmptyBorder(7, 7, 7, 7)));
                } else {
                    firstNameField.setBackground(Color.WHITE);
                    firstNameField.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(180, 180, 180)),
                        BorderFactory.createEmptyBorder(7, 7, 7, 7)));
                }
            }
        });
        
        // Last Name field focus listener
        lastNameField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                lastNameField.setBackground(Color.WHITE);
                lastNameField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(primaryColor, 2),
                    BorderFactory.createEmptyBorder(7, 7, 7, 7)));
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                if (lastNameField.getText().trim().isEmpty()) {
                    lastNameField.setBackground(errorColor);
                    lastNameField.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Color.RED, 2),
                        BorderFactory.createEmptyBorder(7, 7, 7, 7)));
                } else {
                    lastNameField.setBackground(Color.WHITE);
                    lastNameField.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(180, 180, 180)),
                        BorderFactory.createEmptyBorder(7, 7, 7, 7)));
                }
            }
        });
        
        // Date of Birth field focus listener
        dobField.setText("yyyy-MM-dd");
        dobField.setForeground(Color.GRAY);
        dobField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if ("yyyy-MM-dd".equals(dobField.getText())) {
                    dobField.setText("");
                    dobField.setForeground(Color.BLACK);
                }
                dobField.setBackground(Color.WHITE);
                dobField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(primaryColor, 2),
                    BorderFactory.createEmptyBorder(7, 7, 7, 7)));
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                String dobText = dobField.getText().trim();
                if (dobText.isEmpty()) {
                    dobField.setText("yyyy-MM-dd");
                    dobField.setForeground(Color.GRAY);
                    dobField.setBackground(errorColor);
                    dobField.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Color.RED, 2),
                        BorderFactory.createEmptyBorder(7, 7, 7, 7)));
                } else {
                    try {
                        CriminalUtils.parseDate(dobText);
                        dobField.setBackground(Color.WHITE);
                        dobField.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(new Color(180, 180, 180)),
                            BorderFactory.createEmptyBorder(7, 7, 7, 7)));
                    } catch (ParseException ex) {
                        dobField.setBackground(errorColor);
                        dobField.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(Color.RED, 2),
                            BorderFactory.createEmptyBorder(7, 7, 7, 7)));
                    }
                }
            }
        });
    }
} 