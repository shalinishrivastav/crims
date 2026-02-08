package com.cirms.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.text.ParseException;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

import com.cirms.dao.OfficerDAO;
import com.cirms.dao.InMemoryOfficerDAO;
import com.cirms.exception.RecordNotFoundException;
import com.cirms.model.Officer;
import com.cirms.model.Detective;
import com.cirms.model.PatrolOfficer;
import com.cirms.model.ForensicSpecialist;
import com.cirms.model.Case;
import com.cirms.utils.CriminalUtils;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/**
 * Main GUI application for Officer Records in CIRMS
 */
public class OfficerRecordGUI extends JFrame {
    private static final long serialVersionUID = 1L;
    
    // Data access object
    private OfficerDAO officerDAO;
    
    // Main components
    private JTabbedPane tabbedPane;
    private JTable officerTable;
    private DefaultTableModel tableModel;
    
    // Search and filter components
    private JTextField searchField;
    private JComboBox<String> rankFilter;
    private JComboBox<String> departmentFilter;
    private JComboBox<String> typeFilter;
    
    // Define custom colors as class fields
    private final Color primaryColor = new Color(51, 105, 232);
    private final Color lightBackground = new Color(240, 245, 250);
    private final Color headerColor = new Color(40, 80, 180);
    
    // Add a new constant for error color with better visibility
    private final Color errorColor = new Color(255, 200, 200);
    private final Color focusColor = new Color(230, 240, 255);
    private final Color requiredLabelColor = new Color(220, 0, 0);
    
    // Currently editing officer
    private Officer currentlyEditingOfficer = null;
    
    // Constructor
    public OfficerRecordGUI() {
        // Initialize DAO
        officerDAO = new InMemoryOfficerDAO();
        
        // Set window properties
        setTitle("Officer Records Management - CIRMS");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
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
        
        JLabel titleLabel = new JLabel("Officer Records Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        logoPanel.add(titleLabel);
        
        // Add a subtitle
        JLabel subtitleLabel = new JLabel("Law Enforcement Personnel Management");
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
        
        // Create the tabbed pane with custom styling
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setBackground(lightBackground);
        tabbedPane.setForeground(new Color(50, 50, 50));
        
        // Create tabs
        createViewTab();
        createAddTab();
        createEditTab();
        createDeleteTab();
        createStatsTab();
        
        // Load any existing data
        if (!officerDAO.loadFromFile("officers.dat")) {
            // If no data file exists, initialize with sample data
            initializeSampleData();
        }
        
        // Add the tabbed pane to the main panel
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        
        // Add a status bar
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        statusBar.setBackground(new Color(220, 220, 220));
        JLabel statusLabel = new JLabel("Ready. Total Officers: " + officerDAO.getAll().size());
        statusBar.add(statusLabel, BorderLayout.WEST);
        
        // Add status bar to the main panel
        mainPanel.add(statusBar, BorderLayout.SOUTH);
        
        // Finally set the content pane to our mainPanel
        setContentPane(mainPanel);
        
        // Add window listener to save data when closing
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                officerDAO.saveToFile("officers.dat");
            }
        });
    }
    
    /**
     * Initialize sample data for demonstration purposes
     */
    private void initializeSampleData() {
        try {
            // Create sample cases
            Case homicideCase = new Case();
            homicideCase.setCaseNumber("HC-2023-001");
            homicideCase.setTitle("Downtown Homicide Investigation");
            homicideCase.setStatus("Open");
            homicideCase.setDescription("Investigation of homicide at 742 Evergreen Terrace");
            
            Case robberyCase = new Case();
            robberyCase.setCaseNumber("RC-2023-042");
            robberyCase.setTitle("Bank Robbery on Main Street");
            robberyCase.setStatus("Open");
            robberyCase.setDescription("Armed robbery at First National Bank on Main Street");
            
            Case burglaryCase = new Case();
            burglaryCase.setCaseNumber("BC-2023-117");
            burglaryCase.setTitle("Apartment Complex Break-ins");
            burglaryCase.setStatus("Open");
            burglaryCase.setDescription("Series of break-ins at Parkview Apartments");
            
            Case coldCase = new Case();
            coldCase.setCaseNumber("HC-2023-005");
            coldCase.setTitle("Cold Case Review - 1995 Morgan Murder");
            coldCase.setStatus("Under Review");
            coldCase.setDescription("Reopened investigation of the 1995 Morgan family murder");
            
            Case cyberCase = new Case();
            cyberCase.setCaseNumber("CC-2023-022");
            cyberCase.setTitle("Ransomware Attack on City Systems");
            cyberCase.setStatus("Active");
            cyberCase.setDescription("Investigation of ransomware attack targeting city infrastructure");
            
            Case fraudCase = new Case();
            fraudCase.setCaseNumber("CC-2023-028");
            fraudCase.setTitle("Online Fraud Ring Investigation");
            fraudCase.setStatus("Active");
            fraudCase.setDescription("Investigation of sophisticated online fraud operation");
            
            // COMPLETE PROFILES
            
            // 1. Senior Detective
            Detective detective1 = new Detective();
            detective1.setFirstName("James");
            detective1.setLastName("Rodriguez");
            detective1.setBadgeNumber("D-1042");
            detective1.setRank("Senior Detective");
            detective1.setDepartment("Homicide");
            detective1.setHireDate(CriminalUtils.parseDate("2010-06-15"));
            detective1.setDateOfBirth(CriminalUtils.parseDate("1980-03-22"));
            detective1.setGender("Male");
            detective1.setAddress("123 Oak Street, Central City, NY 10001");
            detective1.setPhoneNumber("555-123-4567");
            detective1.setEmail("j.rodriguez@police.gov");
            detective1.setSpecialization("Homicide Investigation");
            detective1.setYearsExperience(13);
            detective1.setSolvedCases(47);
            detective1.assignCase(homicideCase);
            detective1.assignCase(coldCase);
            officerDAO.create(detective1);
            
            // 2. Cyber Crimes Detective
            Detective detective2 = new Detective();
            detective2.setFirstName("Sarah");
            detective2.setLastName("Chen");
            detective2.setBadgeNumber("D-1184");
            detective2.setRank("Detective");
            detective2.setDepartment("Cyber Crimes");
            detective2.setHireDate(CriminalUtils.parseDate("2015-04-10"));
            detective2.setDateOfBirth(CriminalUtils.parseDate("1987-11-14"));
            detective2.setGender("Female");
            detective2.setAddress("456 Maple Ave, Central City, NY 10002");
            detective2.setPhoneNumber("555-987-6543");
            detective2.setEmail("s.chen@police.gov");
            detective2.setSpecialization("Digital Forensics");
            detective2.setYearsExperience(8);
            detective2.setSolvedCases(31);
            detective2.assignCase(cyberCase);
            detective2.assignCase(fraudCase);
            officerDAO.create(detective2);
            
            // 3. Patrol Sergeant
            PatrolOfficer patrolOfficer1 = new PatrolOfficer();
            patrolOfficer1.setFirstName("Lisa");
            patrolOfficer1.setLastName("Washington");
            patrolOfficer1.setBadgeNumber("P-2315");
            patrolOfficer1.setRank("Sergeant");
            patrolOfficer1.setDepartment("Patrol");
            patrolOfficer1.setHireDate(CriminalUtils.parseDate("2013-02-28"));
            patrolOfficer1.setDateOfBirth(CriminalUtils.parseDate("1985-06-23"));
            patrolOfficer1.setGender("Female");
            patrolOfficer1.setAddress("321 Cedar Road, Central City, NY 10003");
            patrolOfficer1.setPhoneNumber("555-789-0123");
            patrolOfficer1.setEmail("l.washington@police.gov");
            patrolOfficer1.setPatrolArea("East Side District");
            patrolOfficer1.setVehicleId("PC-078");
            patrolOfficer1.setArrestsMade(64);
            patrolOfficer1.setOnDuty(true);
            patrolOfficer1.addSpecialTraining("K-9 Handling");
            patrolOfficer1.addSpecialTraining("Drug Recognition");
            patrolOfficer1.addSpecialTraining("Crisis Intervention");
            patrolOfficer1.addSpecialTraining("Tactical Response");
            patrolOfficer1.assignCase(burglaryCase);
            officerDAO.create(patrolOfficer1);
            
            // 4. Patrol Officer
            PatrolOfficer patrolOfficer2 = new PatrolOfficer();
            patrolOfficer2.setFirstName("Michael");
            patrolOfficer2.setLastName("Johnson");
            patrolOfficer2.setBadgeNumber("P-2284");
            patrolOfficer2.setRank("Patrol Officer");
            patrolOfficer2.setDepartment("Patrol");
            patrolOfficer2.setHireDate(CriminalUtils.parseDate("2018-10-05"));
            patrolOfficer2.setDateOfBirth(CriminalUtils.parseDate("1992-08-17"));
            patrolOfficer2.setGender("Male");
            patrolOfficer2.setAddress("789 Pine Street, Central City, NY 10001");
            patrolOfficer2.setPhoneNumber("555-456-7890");
            patrolOfficer2.setEmail("m.johnson@police.gov");
            patrolOfficer2.setPatrolArea("Downtown District");
            patrolOfficer2.setVehicleId("PC-042");
            patrolOfficer2.setArrestsMade(38);
            patrolOfficer2.setOnDuty(true);
            patrolOfficer2.addSpecialTraining("Crisis Intervention");
            patrolOfficer2.addSpecialTraining("Tactical Response");
            patrolOfficer2.addSpecialTraining("Community Policing");
            patrolOfficer2.assignCase(robberyCase);
            officerDAO.create(patrolOfficer2);
            
            // 5. Senior Forensic Specialist
            ForensicSpecialist forensicSpecialist1 = new ForensicSpecialist();
            forensicSpecialist1.setFirstName("Robert");
            forensicSpecialist1.setLastName("Parker");
            forensicSpecialist1.setBadgeNumber("F-0512");
            forensicSpecialist1.setRank("Senior Forensic Specialist");
            forensicSpecialist1.setDepartment("Forensics");
            forensicSpecialist1.setHireDate(CriminalUtils.parseDate("2014-08-15"));
            forensicSpecialist1.setDateOfBirth(CriminalUtils.parseDate("1984-10-04"));
            forensicSpecialist1.setGender("Male");
            forensicSpecialist1.setAddress("567 Elm Court, Central City, NY 10004");
            forensicSpecialist1.setPhoneNumber("555-234-5678");
            forensicSpecialist1.setEmail("r.parker@police.gov");
            forensicSpecialist1.setSpecialization("DNA Analysis");
            forensicSpecialist1.setLaboratoryId("LAB-003");
            forensicSpecialist1.setCasesProcessed(127);
            forensicSpecialist1.addCertification("Certified Forensic Biologist");
            forensicSpecialist1.addCertification("Advanced DNA Analysis");
            forensicSpecialist1.addCertification("Bloodstain Pattern Analysis");
            forensicSpecialist1.addCertification("Court-Certified Expert Witness");
            forensicSpecialist1.assignCase(homicideCase);
            forensicSpecialist1.assignCase(coldCase);
            officerDAO.create(forensicSpecialist1);
            
            // 6. Forensic Specialist
            ForensicSpecialist forensicSpecialist2 = new ForensicSpecialist();
            forensicSpecialist2.setFirstName("Maria");
            forensicSpecialist2.setLastName("Gonzalez");
            forensicSpecialist2.setBadgeNumber("F-0631");
            forensicSpecialist2.setRank("Forensic Specialist");
            forensicSpecialist2.setDepartment("Forensics");
            forensicSpecialist2.setHireDate(CriminalUtils.parseDate("2016-09-20"));
            forensicSpecialist2.setDateOfBirth(CriminalUtils.parseDate("1989-05-12"));
            forensicSpecialist2.setGender("Female");
            forensicSpecialist2.setAddress("842 Willow Drive, Central City, NY 10005");
            forensicSpecialist2.setPhoneNumber("555-345-6789");
            forensicSpecialist2.setEmail("m.gonzalez@police.gov");
            forensicSpecialist2.setSpecialization("Toxicology");
            forensicSpecialist2.setLaboratoryId("LAB-007");
            forensicSpecialist2.setCasesProcessed(95);
            forensicSpecialist2.addCertification("Certified Toxicologist");
            forensicSpecialist2.addCertification("Drug Chemistry Analysis");
            forensicSpecialist2.addCertification("Forensic Chemistry");
            forensicSpecialist2.addCertification("HPLC/Mass Spectrometry");
            officerDAO.create(forensicSpecialist2);
            
            // 7. Chief of Police
            Officer chief = new Officer();
            chief.setFirstName("Jennifer");
            chief.setLastName("Lewis");
            chief.setBadgeNumber("O-4521");
            chief.setRank("Chief");
            chief.setDepartment("Administration");
            chief.setHireDate(CriminalUtils.parseDate("2005-11-10"));
            chief.setDateOfBirth(CriminalUtils.parseDate("1975-07-28"));
            chief.setGender("Female");
            chief.setAddress("890 Willow Lane, Central City, NY 10001");
            chief.setPhoneNumber("555-345-6789");
            chief.setEmail("j.lewis@police.gov");
            officerDAO.create(chief);
            
            // 8. Lieutenant
            Officer lieutenant = new Officer();
            lieutenant.setFirstName("David");
            lieutenant.setLastName("Patel");
            lieutenant.setBadgeNumber("O-3872");
            lieutenant.setRank("Lieutenant");
            lieutenant.setDepartment("Special Victims");
            lieutenant.setHireDate(CriminalUtils.parseDate("2009-03-15"));
            lieutenant.setDateOfBirth(CriminalUtils.parseDate("1982-04-05"));
            lieutenant.setGender("Male");
            lieutenant.setAddress("475 Sycamore Street, Central City, NY 10006");
            lieutenant.setPhoneNumber("555-987-1234");
            lieutenant.setEmail("d.patel@police.gov");
            officerDAO.create(lieutenant);
            
            // 9. SWAT Team Leader
            Officer swatLeader = new Officer();
            swatLeader.setFirstName("Marcus");
            swatLeader.setLastName("Reynolds");
            swatLeader.setBadgeNumber("S-0112");
            swatLeader.setRank("Sergeant");
            swatLeader.setDepartment("Special Weapons and Tactics");
            swatLeader.setHireDate(CriminalUtils.parseDate("2011-08-05"));
            swatLeader.setDateOfBirth(CriminalUtils.parseDate("1983-12-18"));
            swatLeader.setGender("Male");
            swatLeader.setAddress("223 Tactical Drive, Central City, NY 10007");
            swatLeader.setPhoneNumber("555-777-8888");
            swatLeader.setEmail("m.reynolds@police.gov");
            officerDAO.create(swatLeader);
            
            // 10. K-9 Unit Officer
            PatrolOfficer k9Officer = new PatrolOfficer();
            k9Officer.setFirstName("Olivia");
            k9Officer.setLastName("Sanchez");
            k9Officer.setBadgeNumber("K-0054");
            k9Officer.setRank("Officer");
            k9Officer.setDepartment("K-9 Unit");
            k9Officer.setHireDate(CriminalUtils.parseDate("2017-05-12"));
            k9Officer.setDateOfBirth(CriminalUtils.parseDate("1990-09-30"));
            k9Officer.setGender("Female");
            k9Officer.setAddress("762 Paw Trail, Central City, NY 10008");
            k9Officer.setPhoneNumber("555-222-3333");
            k9Officer.setEmail("o.sanchez@police.gov");
            k9Officer.setPatrolArea("City-wide");
            k9Officer.setVehicleId("K9-007");
            k9Officer.setArrestsMade(23);
            k9Officer.setOnDuty(true);
            k9Officer.addSpecialTraining("Certified K-9 Handler");
            k9Officer.addSpecialTraining("Search and Rescue Operations");
            k9Officer.addSpecialTraining("Tracking and Apprehension");
            k9Officer.addSpecialTraining("Narcotics Detection");
            officerDAO.create(k9Officer);
            
            // Save all sample data
            officerDAO.saveToFile("officers.dat");
            
            System.out.println("Sample officer data initialized with 10 comprehensive profiles");
        } catch (Exception e) {
            System.err.println("Error initializing sample data: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Create a styled button that matches the CriminalRecordGUI style
     */
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(primaryColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(41, 95, 212)); // Slightly darker on hover
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(primaryColor);
            }
        });
        
        return button;
    }
    
    /**
     * Create the view/search tab
     */
    private void createViewTab() {
        JPanel viewPanel = new JPanel(new BorderLayout(10, 10));
        viewPanel.setBackground(lightBackground);
        viewPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Create search panel
        JPanel searchPanel = new JPanel(new GridBagLayout());
        searchPanel.setBackground(lightBackground);
        searchPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(
                primaryColor, 1), "Search & Filter", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION, new Font("Segoe UI", Font.BOLD, 14)));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Search field
        gbc.gridx = 0;
        gbc.gridy = 0;
        searchPanel.add(new JLabel("Search:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        searchField = new JTextField(20);
        searchField.addActionListener(e -> refreshTable());
        searchPanel.add(searchField, gbc);
        
        // Rank filter
        gbc.gridx = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        searchPanel.add(new JLabel("Rank:"), gbc);
        
        gbc.gridx = 3;
        rankFilter = new JComboBox<>(new String[]{
            "All Ranks", "Detective", "Patrol Officer", "Forensic Specialist", "Officer", "Chief", "Sergeant", "Lieutenant"
        });
        rankFilter.addActionListener(e -> refreshTable());
        searchPanel.add(rankFilter, gbc);
        
        // Department filter
        gbc.gridx = 4;
        searchPanel.add(new JLabel("Department:"), gbc);
        
        gbc.gridx = 5;
        departmentFilter = new JComboBox<>(new String[]{
            "All Departments", "Homicide", "Narcotics", "Cyber Crimes", "Forensics", "Patrol", "Special Victims"
        });
        departmentFilter.addActionListener(e -> refreshTable());
        searchPanel.add(departmentFilter, gbc);
        
        // Officer type filter
        gbc.gridx = 6;
        searchPanel.add(new JLabel("Type:"), gbc);
        
        gbc.gridx = 7;
        typeFilter = new JComboBox<>(new String[]{
            "All Officers", "Detectives", "Patrol Officers", "Forensic Specialists"
        });
        typeFilter.addActionListener(e -> refreshTable());
        searchPanel.add(typeFilter, gbc);
        
        // Create buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        
        JButton searchButton = createStyledButton("Search");
        searchButton.addActionListener(e -> refreshTable());
        
        JButton resetButton = new JButton("Reset");
        resetButton.setFocusPainted(false);
        resetButton.addActionListener(e -> {
            searchField.setText("");
            rankFilter.setSelectedIndex(0);
            departmentFilter.setSelectedIndex(0);
            typeFilter.setSelectedIndex(0);
            refreshTable();
        });
        
        // Add demo data button for user convenience
        JButton resetDataButton = new JButton("Reset Sample Data");
        resetDataButton.setFocusPainted(false);
        resetDataButton.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(
                this,
                "This will delete all existing officer records and replace them with sample data.\nAre you sure?",
                "Confirm Reset",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );
            
            if (result == JOptionPane.YES_OPTION) {
                forceResetSampleData();
                JOptionPane.showMessageDialog(
                    this,
                    "Sample data has been reset successfully.\n10 detailed officer profiles have been added.",
                    "Data Reset Complete",
                    JOptionPane.INFORMATION_MESSAGE
                );
                refreshTable();
            }
        });
        
        buttonPanel.add(searchButton);
        buttonPanel.add(resetButton);
        buttonPanel.add(resetDataButton);
        
        JPanel searchContainer = new JPanel(new BorderLayout());
        searchContainer.setOpaque(false);
        searchContainer.add(searchPanel, BorderLayout.CENTER);
        searchContainer.add(buttonPanel, BorderLayout.SOUTH);
        
        viewPanel.add(searchContainer, BorderLayout.NORTH);
        
        // Create table
        String[] columnNames = {"ID", "Name", "Badge Number", "Rank", "Department", "Type", "Specialty"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        officerTable = new JTable(tableModel);
        officerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        officerTable.setRowHeight(25);
        officerTable.setGridColor(new Color(230, 230, 230));
        officerTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // Style header
        officerTable.getTableHeader().setBackground(headerColor);
        officerTable.getTableHeader().setForeground(Color.WHITE);
        officerTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        // Center align some columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        officerTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer); // ID
        officerTable.getColumnModel().getColumn(2).setCellRenderer(centerRenderer); // Badge
        
        // Set column widths
        officerTable.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
        officerTable.getColumnModel().getColumn(1).setPreferredWidth(200); // Name
        officerTable.getColumnModel().getColumn(2).setPreferredWidth(120); // Badge
        officerTable.getColumnModel().getColumn(3).setPreferredWidth(120); // Rank
        officerTable.getColumnModel().getColumn(4).setPreferredWidth(150); // Department
        officerTable.getColumnModel().getColumn(5).setPreferredWidth(150); // Type
        officerTable.getColumnModel().getColumn(6).setPreferredWidth(200); // Specialty
        
        // Add to scroll pane
        JScrollPane scrollPane = new JScrollPane(officerTable);
        viewPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Add action buttons
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setBackground(lightBackground);
        
        JButton viewButton = createStyledButton("View Details");
        viewButton.addActionListener(e -> viewOfficerDetails());
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFocusPainted(false);
        refreshButton.addActionListener(e -> refreshTable());
        
        actionPanel.add(viewButton);
        actionPanel.add(refreshButton);
        
        viewPanel.add(actionPanel, BorderLayout.SOUTH);
        
        // Add to tabbed pane
        tabbedPane.addTab("View/Search", viewPanel);
        
        // Initial population
        refreshTable();
    }
    
    /**
     * Force reset of sample data (deletes all existing data and reinitializes)
     */
    private void forceResetSampleData() {
        // Clear existing officers
        List<Officer> allOfficers = officerDAO.getAll();
        for (Officer officer : allOfficers) {
            try {
                officerDAO.delete(officer.getId());
            } catch (RecordNotFoundException e) {
                // Ignore
            }
        }
        
        // Initialize with sample data
        initializeSampleData();
        
        // Refresh the table
        refreshTable();
    }
    
    /**
     * Refresh the table with current filter settings
     */
    private void refreshTable() {
        // Clear table
        tableModel.setRowCount(0);
        
        // Get search parameters
        String searchText = searchField.getText().trim().toLowerCase();
        String rankText = rankFilter.getSelectedIndex() == 0 ? "" : (String) rankFilter.getSelectedItem();
        String departmentText = departmentFilter.getSelectedIndex() == 0 ? "" : (String) departmentFilter.getSelectedItem();
        int typeIndex = typeFilter.getSelectedIndex();
        
        // Get officers based on type filter
        List<Officer> officers;
        switch (typeIndex) {
            case 1: // Detectives
                officers = new ArrayList<>(officerDAO.getAllDetectives());
                break;
            case 2: // Patrol Officers
                officers = new ArrayList<>(officerDAO.getAllPatrolOfficers());
                break;
            case 3: // Forensic Specialists
                officers = new ArrayList<>(officerDAO.getAllForensicSpecialists());
                break;
            default: // All
                officers = officerDAO.getAll();
        }
        
        // Apply text search if specified
        if (!searchText.isEmpty()) {
            officers = officers.stream()
                .filter(o -> o.getFirstName().toLowerCase().contains(searchText) ||
                           o.getLastName().toLowerCase().contains(searchText) ||
                           o.getBadgeNumber().toLowerCase().contains(searchText))
                .collect(java.util.stream.Collectors.toList());
        }
        
        // Apply rank filter if specified
        if (!rankText.isEmpty()) {
            officers = officers.stream()
                .filter(o -> o.getRank().equals(rankText))
                .collect(java.util.stream.Collectors.toList());
        }
        
        // Apply department filter if specified
        if (!departmentText.isEmpty()) {
            officers = officers.stream()
                .filter(o -> o.getDepartment() != null && o.getDepartment().equals(departmentText))
                .collect(java.util.stream.Collectors.toList());
        }
        
        // Add to table
        for (Officer officer : officers) {
            String specialty = "";
            String type = "Officer"; // Default
            
            if (officer instanceof Detective) {
                Detective detective = (Detective) officer;
                specialty = detective.getSpecialization();
                type = "Detective";
            } else if (officer instanceof PatrolOfficer) {
                PatrolOfficer patrolOfficer = (PatrolOfficer) officer;
                specialty = patrolOfficer.getPatrolArea();
                type = "Patrol Officer";
            } else if (officer instanceof ForensicSpecialist) {
                ForensicSpecialist specialist = (ForensicSpecialist) officer;
                specialty = specialist.getSpecialization();
                type = "Forensic Specialist";
            }
            
            Object[] row = {
                officer.getId(),
                officer.getFullName(),
                officer.getBadgeNumber(),
                officer.getRank(),
                officer.getDepartment(),
                type,
                specialty
            };
            
            tableModel.addRow(row);
        }
    }
    
    /**
     * View details of the selected officer
     */
    private void viewOfficerDetails() {
        int selectedRow = officerTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select an officer to view.",
                "No Selection",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int id = (int) tableModel.getValueAt(selectedRow, 0);
        
        try {
            Officer officer = officerDAO.read(id);
            showOfficerDetailsDialog(officer);
        } catch (RecordNotFoundException e) {
            JOptionPane.showMessageDialog(this,
                "Officer record not found. ID: " + id,
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Display a dialog with officer details
     */
    private void showOfficerDetailsDialog(Officer officer) {
        JPanel detailsPanel = new JPanel(new BorderLayout(10, 10));
        detailsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Header with name and badge
        JLabel headerLabel = new JLabel(officer.getRank() + " " + officer.getFullName() + " (" + officer.getBadgeNumber() + ")");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        detailsPanel.add(headerLabel, BorderLayout.NORTH);
        
        // Create a panel for details
        JPanel infoPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Basic info
        int row = 0;
        addDetailRow(infoPanel, gbc, "ID:", String.valueOf(officer.getId()), row++);
        addDetailRow(infoPanel, gbc, "First Name:", officer.getFirstName(), row++);
        addDetailRow(infoPanel, gbc, "Last Name:", officer.getLastName(), row++);
        addDetailRow(infoPanel, gbc, "Badge Number:", officer.getBadgeNumber(), row++);
        addDetailRow(infoPanel, gbc, "Rank:", officer.getRank(), row++);
        addDetailRow(infoPanel, gbc, "Department:", officer.getDepartment(), row++);
        
        if (officer.getDateOfBirth() != null) {
            addDetailRow(infoPanel, gbc, "Date of Birth:", CriminalUtils.formatDate(officer.getDateOfBirth()), row++);
            addDetailRow(infoPanel, gbc, "Age:", String.valueOf(CriminalUtils.calculateAge(officer.getDateOfBirth())), row++);
        }
        
        if (officer.getHireDate() != null) {
            addDetailRow(infoPanel, gbc, "Hire Date:", CriminalUtils.formatDate(officer.getHireDate()), row++);
        }
        
        addDetailRow(infoPanel, gbc, "Gender:", officer.getGender(), row++);
        addDetailRow(infoPanel, gbc, "Address:", officer.getAddress(), row++);
        addDetailRow(infoPanel, gbc, "Phone:", officer.getPhoneNumber(), row++);
        addDetailRow(infoPanel, gbc, "Email:", officer.getEmail(), row++);
        
        // Specific information based on officer type
        if (officer instanceof Detective) {
            Detective detective = (Detective) officer;
            addDetailRow(infoPanel, gbc, "Officer Type:", "Detective", row++);
            addDetailRow(infoPanel, gbc, "Specialization:", detective.getSpecialization(), row++);
            addDetailRow(infoPanel, gbc, "Years Experience:", String.valueOf(detective.getYearsExperience()), row++);
            addDetailRow(infoPanel, gbc, "Solved Cases:", String.valueOf(detective.getSolvedCases()), row++);
            addDetailRow(infoPanel, gbc, "Lead Investigator Cases:", String.valueOf(detective.getLeadInvestigatorCases().size()), row++);
        } else if (officer instanceof PatrolOfficer) {
            PatrolOfficer patrolOfficer = (PatrolOfficer) officer;
            addDetailRow(infoPanel, gbc, "Officer Type:", "Patrol Officer", row++);
            addDetailRow(infoPanel, gbc, "Patrol Area:", patrolOfficer.getPatrolArea(), row++);
            addDetailRow(infoPanel, gbc, "Vehicle ID:", patrolOfficer.getVehicleId(), row++);
            addDetailRow(infoPanel, gbc, "Arrests Made:", String.valueOf(patrolOfficer.getArrestsMade()), row++);
            addDetailRow(infoPanel, gbc, "On Duty:", patrolOfficer.isOnDuty() ? "Yes" : "No", row++);
            
            if (patrolOfficer.getSpecialTraining().size() > 0) {
                String trainingList = String.join(", ", patrolOfficer.getSpecialTraining());
                addDetailRow(infoPanel, gbc, "Special Training:", trainingList, row++);
            }
        } else if (officer instanceof ForensicSpecialist) {
            ForensicSpecialist specialist = (ForensicSpecialist) officer;
            addDetailRow(infoPanel, gbc, "Officer Type:", "Forensic Specialist", row++);
            addDetailRow(infoPanel, gbc, "Specialization:", specialist.getSpecialization(), row++);
            addDetailRow(infoPanel, gbc, "Laboratory ID:", specialist.getLaboratoryId(), row++);
            addDetailRow(infoPanel, gbc, "Cases Processed:", String.valueOf(specialist.getCasesProcessed()), row++);
            
            if (specialist.getCertifications().size() > 0) {
                String certList = String.join(", ", specialist.getCertifications());
                addDetailRow(infoPanel, gbc, "Certifications:", certList, row++);
            }
        } else {
            addDetailRow(infoPanel, gbc, "Officer Type:", "General Officer", row++);
        }
        
        // Assigned cases
        int caseCount = officer.getAssignedCases().size();
        addDetailRow(infoPanel, gbc, "Assigned Cases:", String.valueOf(caseCount), row++);
        
        if (caseCount > 0) {
            StringBuilder caseDetails = new StringBuilder();
            for (Case c : officer.getAssignedCases()) {
                caseDetails.append("• ").append(c.getCaseNumber()).append(": ").append(c.getTitle());
                caseDetails.append(" (").append(c.getStatus()).append(")").append("\n");
            }
            
            JTextArea casesArea = new JTextArea(caseDetails.toString());
            casesArea.setEditable(false);
            casesArea.setLineWrap(true);
            casesArea.setWrapStyleWord(true);
            casesArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            casesArea.setBackground(new Color(245, 245, 245));
            casesArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
            
            JScrollPane casesScrollPane = new JScrollPane(casesArea);
            casesScrollPane.setPreferredSize(new Dimension(400, 100));
            
            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.gridwidth = 2;
            gbc.weighty = 1.0;
            infoPanel.add(casesScrollPane, gbc);
        }
        
        // Add info panel to a scroll pane
        JScrollPane scrollPane = new JScrollPane(infoPanel);
        scrollPane.setPreferredSize(new Dimension(500, 400));
        detailsPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Show dialog
        JOptionPane.showMessageDialog(
            this,
            detailsPanel,
            "Officer Details",
            JOptionPane.PLAIN_MESSAGE
        );
    }
    
    /**
     * Helper to add a row to the details panel
     */
    private void addDetailRow(JPanel panel, GridBagConstraints gbc, String label, String value, int row) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0.3;
        
        JLabel labelComponent = new JLabel(label);
        labelComponent.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(labelComponent, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        
        JLabel valueComponent = new JLabel(value != null ? value : "");
        valueComponent.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(valueComponent, gbc);
    }
    
    /**
     * Create the add record tab
     */
    private void createAddTab() {
        JPanel addPanel = createOfficerFormPanel(true);
        tabbedPane.addTab("Add Officer", addPanel);
    }
    
    /**
     * Create the edit record tab
     */
    private void createEditTab() {
        JPanel editPanel = createOfficerFormPanel(false);
        tabbedPane.addTab("Edit Officer", editPanel);
    }
    
    /**
     * Create a form panel for adding or editing officers
     * @param isAddForm true if this is an add form, false if edit
     * @return the form panel
     */
    private JPanel createOfficerFormPanel(boolean isAddForm) {
        JPanel formPanel = new JPanel(new BorderLayout(10, 10));
        formPanel.setBackground(lightBackground);
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Form components will be stored in this map for easy access
        Map<String, JComponent> formComponents = new HashMap<>();
        
        // Create tabbed form with multiple sections
        JTabbedPane formTabs = new JTabbedPane();
        formTabs.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        // Basic Info Panel
        JPanel basicInfoPanel = new JPanel(new GridBagLayout());
        basicInfoPanel.setBackground(new Color(240, 240, 245));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        int row = 0;
        
        // ID Field (hidden for add)
        JTextField idField = createTextField(5, !isAddForm);
        idField.setEnabled(false); // ID is auto-assigned or read-only
        formComponents.put("idField", idField);
        
        if (!isAddForm) {
            // For edit form, add ID field and a search button
            JPanel idPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
            idPanel.setOpaque(false);
            idPanel.add(idField);
            
            JButton searchButton = createStyledButton("Find");
            searchButton.addActionListener(e -> findOfficerToEdit(formComponents));
            
            idPanel.add(searchButton);
            
            addFormField(basicInfoPanel, gbc, "Officer ID:", idPanel, row++);
        }
        
        // Add basic fields with required indicator (*)
        JTextField firstNameField = createTextField(20, true);
        JTextField lastNameField = createTextField(20, true);
        
        addFormField(basicInfoPanel, gbc, "First Name*:", firstNameField, row++);
        formComponents.put("firstNameField", firstNameField);
        
        addFormField(basicInfoPanel, gbc, "Last Name*:", lastNameField, row++);
        formComponents.put("lastNameField", lastNameField);
        
        // Officer Type selection (affects what fields are shown/required)
        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        typePanel.setOpaque(false);
        
        String[] officerTypes = {"General Officer", "Detective", "Patrol Officer", "Forensic Specialist"};
        JComboBox<String> typeCombo = new JComboBox<>(officerTypes);
        typeCombo.setPreferredSize(new Dimension(200, 30));
        typePanel.add(typeCombo);
        formComponents.put("typeCombo", typeCombo);
        
        addFormField(basicInfoPanel, gbc, "Officer Type*:", typePanel, row++);
        
        // Badge number and rank
        JTextField badgeNumberField = createTextField(15, true);
        addFormField(basicInfoPanel, gbc, "Badge Number*:", badgeNumberField, row++);
        formComponents.put("badgeNumberField", badgeNumberField);
        
        JTextField rankField = createTextField(15, true);
        addFormField(basicInfoPanel, gbc, "Rank*:", rankField, row++);
        formComponents.put("rankField", rankField);
        
        // Department
        JTextField departmentField = createTextField(20, true);
        addFormField(basicInfoPanel, gbc, "Department:", departmentField, row++);
        formComponents.put("departmentField", departmentField);
        
        // Hire date
        JTextField hireDateField = createTextField(10, true);
        addFormField(basicInfoPanel, gbc, "Hire Date (yyyy-MM-dd):", hireDateField, row++);
        formComponents.put("hireDateField", hireDateField);
        
        // Date of birth
        JTextField dobField = createTextField(10, true);
        addFormField(basicInfoPanel, gbc, "Date of Birth (yyyy-MM-dd):", dobField, row++);
        formComponents.put("dobField", dobField);
        
        // Gender selection
        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        genderPanel.setOpaque(false);
        
        String[] genders = {"Male", "Female", "Other", "Prefer not to say"};
        JComboBox<String> genderCombo = new JComboBox<>(genders);
        genderCombo.setPreferredSize(new Dimension(200, 30));
        genderPanel.add(genderCombo);
        formComponents.put("genderCombo", genderCombo);
        
        addFormField(basicInfoPanel, gbc, "Gender:", genderPanel, row++);
        
        // Add personal info fields
        JTextField addressField = createTextField(30, true);
        JTextField phoneField = createTextField(15, true);
        JTextField emailField = createTextField(25, true);
        
        addFormField(basicInfoPanel, gbc, "Address:", addressField, row++);
        formComponents.put("addressField", addressField);
        
        addFormField(basicInfoPanel, gbc, "Phone Number:", phoneField, row++);
        formComponents.put("phoneField", phoneField);
        
        addFormField(basicInfoPanel, gbc, "Email:", emailField, row++);
        formComponents.put("emailField", emailField);
        
        // Add the basic info panel to the tabs
        formTabs.addTab("Basic Information", basicInfoPanel);
        
        // Detective panel
        JPanel detectivePanel = new JPanel(new GridBagLayout());
        detectivePanel.setBackground(new Color(240, 240, 245));
        GridBagConstraints gbcDet = new GridBagConstraints();
        gbcDet.insets = new Insets(8, 8, 8, 8);
        gbcDet.anchor = GridBagConstraints.WEST;
        gbcDet.fill = GridBagConstraints.HORIZONTAL;
        
        row = 0;
        JTextField specializationField = createTextField(25, true);
        JTextField yearsExperienceField = createTextField(5, true);
        JTextField solvedCasesField = createTextField(5, true);
        
        addFormField(detectivePanel, gbcDet, "Specialization:", specializationField, row++);
        formComponents.put("specializationField", specializationField);
        
        addFormField(detectivePanel, gbcDet, "Years of Experience:", yearsExperienceField, row++);
        formComponents.put("yearsExperienceField", yearsExperienceField);
        
        addFormField(detectivePanel, gbcDet, "Solved Cases:", solvedCasesField, row++);
        formComponents.put("solvedCasesField", solvedCasesField);
        
        formTabs.addTab("Detective Details", detectivePanel);
        
        // Patrol Officer panel
        JPanel patrolPanel = new JPanel(new GridBagLayout());
        patrolPanel.setBackground(new Color(240, 240, 245));
        GridBagConstraints gbcPat = new GridBagConstraints();
        gbcPat.insets = new Insets(8, 8, 8, 8);
        gbcPat.anchor = GridBagConstraints.WEST;
        gbcPat.fill = GridBagConstraints.HORIZONTAL;
        
        row = 0;
        JTextField patrolAreaField = createTextField(25, true);
        JTextField vehicleIdField = createTextField(15, true);
        JTextField arrestsMadeField = createTextField(5, true);
        JCheckBox onDutyCheck = new JCheckBox();
        
        addFormField(patrolPanel, gbcPat, "Patrol Area:", patrolAreaField, row++);
        formComponents.put("patrolAreaField", patrolAreaField);
        
        addFormField(patrolPanel, gbcPat, "Vehicle ID:", vehicleIdField, row++);
        formComponents.put("vehicleIdField", vehicleIdField);
        
        addFormField(patrolPanel, gbcPat, "Arrests Made:", arrestsMadeField, row++);
        formComponents.put("arrestsMadeField", arrestsMadeField);
        
        addFormField(patrolPanel, gbcPat, "On Duty:", onDutyCheck, row++);
        formComponents.put("onDutyCheck", onDutyCheck);
        
        JLabel trainingLabel = new JLabel("Special Training (comma separated):");
        gbcPat.gridx = 0;
        gbcPat.gridy = row;
        gbcPat.gridwidth = 2;
        patrolPanel.add(trainingLabel, gbcPat);
        
        row++;
        gbcPat.gridx = 0;
        gbcPat.gridy = row;
        gbcPat.gridwidth = 3;
        
        JTextArea trainingArea = new JTextArea(3, 30);
        trainingArea.setLineWrap(true);
        trainingArea.setWrapStyleWord(true);
        JScrollPane trainingScroll = new JScrollPane(trainingArea);
        patrolPanel.add(trainingScroll, gbcPat);
        formComponents.put("trainingArea", trainingArea);
        
        formTabs.addTab("Patrol Officer Details", patrolPanel);
        
        // Forensic Specialist panel
        JPanel forensicPanel = new JPanel(new GridBagLayout());
        forensicPanel.setBackground(new Color(240, 240, 245));
        GridBagConstraints gbcFor = new GridBagConstraints();
        gbcFor.insets = new Insets(8, 8, 8, 8);
        gbcFor.anchor = GridBagConstraints.WEST;
        gbcFor.fill = GridBagConstraints.HORIZONTAL;
        
        row = 0;
        JTextField forensicSpecField = createTextField(25, true);
        JTextField laboratoryIdField = createTextField(15, true);
        JTextField casesProcessedField = createTextField(5, true);
        
        addFormField(forensicPanel, gbcFor, "Specialization:", forensicSpecField, row++);
        formComponents.put("forensicSpecField", forensicSpecField);
        
        addFormField(forensicPanel, gbcFor, "Laboratory ID:", laboratoryIdField, row++);
        formComponents.put("laboratoryIdField", laboratoryIdField);
        
        addFormField(forensicPanel, gbcFor, "Cases Processed:", casesProcessedField, row++);
        formComponents.put("casesProcessedField", casesProcessedField);
        
        JLabel certLabel = new JLabel("Certifications (comma separated):");
        gbcFor.gridx = 0;
        gbcFor.gridy = row;
        gbcFor.gridwidth = 2;
        forensicPanel.add(certLabel, gbcFor);
        
        row++;
        gbcFor.gridx = 0;
        gbcFor.gridy = row;
        gbcFor.gridwidth = 3;
        
        JTextArea certArea = new JTextArea(3, 30);
        certArea.setLineWrap(true);
        certArea.setWrapStyleWord(true);
        JScrollPane certScroll = new JScrollPane(certArea);
        forensicPanel.add(certScroll, gbcFor);
        formComponents.put("certArea", certArea);
        
        formTabs.addTab("Forensic Specialist Details", forensicPanel);
        
        // Set up the type combo box to show/hide specialized tabs
        typeCombo.addActionListener(e -> {
            int selectedIndex = typeCombo.getSelectedIndex();
            
            // Enable/disable tabs based on selection
            formTabs.setEnabledAt(1, selectedIndex == 1); // Detective
            formTabs.setEnabledAt(2, selectedIndex == 2); // Patrol
            formTabs.setEnabledAt(3, selectedIndex == 3); // Forensic
            
            // Update rank field default based on selection
            switch (selectedIndex) {
                case 1:
                    rankField.setText("Detective");
                    break;
                case 2:
                    rankField.setText("Patrol Officer");
                    break;
                case 3:
                    rankField.setText("Forensic Specialist");
                    break;
                default:
                    rankField.setText("Officer");
            }
        });
        
        // Initially disable specialized tabs
        formTabs.setEnabledAt(1, false); // Detective 
        formTabs.setEnabledAt(2, false); // Patrol
        formTabs.setEnabledAt(3, false); // Forensic
        
        // Create a panel to hold the form with padding
        JPanel formContainer = new JPanel(new BorderLayout());
        formContainer.setBackground(new Color(240, 240, 245));
        formContainer.add(formTabs, BorderLayout.CENTER);
        
        // Button panel with styled buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(new Color(240, 240, 245));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        JButton actionButton = createStyledButton(isAddForm ? "Add Officer" : "Update Officer");
        
        if (isAddForm) {
            actionButton.addActionListener(e -> addOfficer(formComponents));
        } else {
            actionButton.addActionListener(e -> updateOfficer(formComponents));
        }
        
        JButton clearButton = createStyledButton("Clear Form");
        clearButton.addActionListener(e -> clearForm(formComponents, isAddForm));
        
        buttonPanel.add(actionButton);
        buttonPanel.add(clearButton);
        
        formContainer.add(buttonPanel, BorderLayout.SOUTH);
        
        // Add form container to the main panel
        formPanel.add(formContainer, BorderLayout.CENTER);
        
        return formPanel;
    }
    
    /**
     * Add a new officer record
     */
    private void addOfficer(Map<String, JComponent> formComponents) {
        // Validate required fields
        JTextField firstNameField = (JTextField) formComponents.get("firstNameField");
        JTextField lastNameField = (JTextField) formComponents.get("lastNameField");
        JTextField badgeNumberField = (JTextField) formComponents.get("badgeNumberField");
        JTextField rankField = (JTextField) formComponents.get("rankField");
        
        // Reset error highlighting
        firstNameField.setBackground(Color.WHITE);
        lastNameField.setBackground(Color.WHITE);
        badgeNumberField.setBackground(Color.WHITE);
        rankField.setBackground(Color.WHITE);
        
        // Validate required fields
        boolean isValid = true;
        
        if (firstNameField.getText().trim().isEmpty()) {
            firstNameField.setBackground(errorColor);
            isValid = false;
        }
        
        if (lastNameField.getText().trim().isEmpty()) {
            lastNameField.setBackground(errorColor);
            isValid = false;
        }
        
        if (badgeNumberField.getText().trim().isEmpty()) {
            badgeNumberField.setBackground(errorColor);
            isValid = false;
        }
        
        if (rankField.getText().trim().isEmpty()) {
            rankField.setBackground(errorColor);
            isValid = false;
        }
        
        if (!isValid) {
            JOptionPane.showMessageDialog(this,
                "Please fill in all required fields marked with an asterisk (*).",
                "Validation Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Get the officer type
        JComboBox<String> typeCombo = (JComboBox<String>) formComponents.get("typeCombo");
        int selectedType = typeCombo.getSelectedIndex();
        
        // Create appropriate officer type
        Officer officer;
        
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String badgeNumber = badgeNumberField.getText().trim();
        String rank = rankField.getText().trim();
        
        switch (selectedType) {
            case 1: // Detective
                officer = createDetectiveFromForm(formComponents, firstName, lastName, badgeNumber, rank);
                break;
            case 2: // Patrol Officer
                officer = createPatrolOfficerFromForm(formComponents, firstName, lastName, badgeNumber, rank);
                break;
            case 3: // Forensic Specialist
                officer = createForensicSpecialistFromForm(formComponents, firstName, lastName, badgeNumber, rank);
                break;
            default: // General Officer
                officer = createGeneralOfficerFromForm(formComponents, firstName, lastName, badgeNumber, rank);
        }
        
        // Add to DAO
        int id = officerDAO.create(officer);
        
        JOptionPane.showMessageDialog(this,
            "Officer added successfully with ID: " + id,
            "Success",
            JOptionPane.INFORMATION_MESSAGE);
        
        // Clear the form
        clearForm(formComponents, true);
        
        // Refresh the view table
        refreshTable();
    }
    
    /**
     * Update an existing officer record
     */
    private void updateOfficer(Map<String, JComponent> formComponents) {
        // Check if an officer is selected for editing
        if (currentlyEditingOfficer == null) {
            JOptionPane.showMessageDialog(this,
                "No officer selected for editing. Please use the Find button to select an officer.",
                "No Selection",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // Validate required fields (same as add)
        JTextField firstNameField = (JTextField) formComponents.get("firstNameField");
        JTextField lastNameField = (JTextField) formComponents.get("lastNameField");
        JTextField badgeNumberField = (JTextField) formComponents.get("badgeNumberField");
        JTextField rankField = (JTextField) formComponents.get("rankField");
        
        // Reset error highlighting
        firstNameField.setBackground(Color.WHITE);
        lastNameField.setBackground(Color.WHITE);
        badgeNumberField.setBackground(Color.WHITE);
        rankField.setBackground(Color.WHITE);
        
        // Validate required fields
        boolean isValid = true;
        
        if (firstNameField.getText().trim().isEmpty()) {
            firstNameField.setBackground(errorColor);
            isValid = false;
        }
        
        if (lastNameField.getText().trim().isEmpty()) {
            lastNameField.setBackground(errorColor);
            isValid = false;
        }
        
        if (badgeNumberField.getText().trim().isEmpty()) {
            badgeNumberField.setBackground(errorColor);
            isValid = false;
        }
        
        if (rankField.getText().trim().isEmpty()) {
            rankField.setBackground(errorColor);
            isValid = false;
        }
        
        if (!isValid) {
            JOptionPane.showMessageDialog(this,
                "Please fill in all required fields marked with an asterisk (*).",
                "Validation Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Get the officer type (use the current type, can't change type during edit)
        Officer updatedOfficer;
        
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String badgeNumber = badgeNumberField.getText().trim();
        String rank = rankField.getText().trim();
        
        // Create updated officer based on current type
        if (currentlyEditingOfficer instanceof Detective) {
            updatedOfficer = createDetectiveFromForm(formComponents, firstName, lastName, badgeNumber, rank);
        } else if (currentlyEditingOfficer instanceof PatrolOfficer) {
            updatedOfficer = createPatrolOfficerFromForm(formComponents, firstName, lastName, badgeNumber, rank);
        } else if (currentlyEditingOfficer instanceof ForensicSpecialist) {
            updatedOfficer = createForensicSpecialistFromForm(formComponents, firstName, lastName, badgeNumber, rank);
        } else {
            updatedOfficer = createGeneralOfficerFromForm(formComponents, firstName, lastName, badgeNumber, rank);
        }
        
        // Preserve ID and assigned cases
        updatedOfficer.setId(currentlyEditingOfficer.getId());
        updatedOfficer.setAssignedCases(currentlyEditingOfficer.getAssignedCases());
        
        // If detective, preserve lead cases
        if (updatedOfficer instanceof Detective && currentlyEditingOfficer instanceof Detective) {
            ((Detective) updatedOfficer).setLeadInvestigatorCases(
                    ((Detective) currentlyEditingOfficer).getLeadInvestigatorCases());
        }
        
        try {
            // Update in DAO
            officerDAO.update(updatedOfficer);
            
            JOptionPane.showMessageDialog(this,
                "Officer updated successfully. ID: " + updatedOfficer.getId(),
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
            
            // Clear the form and reset editing state
            clearForm(formComponents, false);
            currentlyEditingOfficer = null;
            
            // Refresh the view table
            refreshTable();
            
        } catch (RecordNotFoundException e) {
            JOptionPane.showMessageDialog(this,
                "Error updating officer: " + e.getMessage(),
                "Update Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Find an officer to edit
     */
    private void findOfficerToEdit(Map<String, JComponent> formComponents) {
        JTextField idField = (JTextField) formComponents.get("idField");
        String idText = idField.getText().trim();
        
        if (idText.isEmpty()) {
            // Show a dialog to select from all officers
            List<Officer> allOfficers = officerDAO.getAll();
            
            if (allOfficers.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "No officers found in the database.",
                    "No Records",
                    JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            // Create a selection dialog
            String[] options = new String[allOfficers.size()];
            for (int i = 0; i < allOfficers.size(); i++) {
                Officer officer = allOfficers.get(i);
                options[i] = officer.getId() + ": " + officer.getRank() + " " + officer.getFullName();
            }
            
            String selectedOption = (String) JOptionPane.showInputDialog(
                this,
                "Select an officer to edit:",
                "Select Officer",
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);
            
            if (selectedOption == null) {
                return; // User canceled
            }
            
            // Extract ID from selection
            int selectedId = Integer.parseInt(selectedOption.split(":")[0].trim());
            idField.setText(String.valueOf(selectedId));
        }
        
        try {
            int id = Integer.parseInt(idField.getText().trim());
            Officer officer = officerDAO.read(id);
            
            // Populate form with officer data
            populateFormWithOfficer(officer, formComponents);
            
            // Set the currently editing officer
            currentlyEditingOfficer = officer;
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Please enter a valid numeric ID.",
                "Invalid ID",
                JOptionPane.ERROR_MESSAGE);
        } catch (RecordNotFoundException e) {
            JOptionPane.showMessageDialog(this,
                "Officer not found with ID: " + idField.getText(),
                "Not Found",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Create the delete tab
     */
    private void createDeleteTab() {
        JPanel deletePanel = new JPanel(new BorderLayout(10, 10));
        deletePanel.setBackground(lightBackground);
        deletePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Instructions panel
        JPanel instructionsPanel = new JPanel(new BorderLayout());
        instructionsPanel.setBackground(new Color(240, 240, 245));
        instructionsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        
        JLabel instructionsLabel = new JLabel("<html><div style='width: 400px;'>" +
                "<h3>Delete Officer Record</h3>" +
                "<p>Enter the ID of the officer record you want to delete, or use the Find button to select from a list.</p>" +
                "<p><b>Warning:</b> This action cannot be undone. All information associated with this officer will be permanently removed.</p>" +
                "</div></html>");
        instructionsPanel.add(instructionsLabel, BorderLayout.CENTER);
        
        // Delete form panel
        JPanel formPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 30));
        formPanel.setBackground(lightBackground);
        
        JLabel idLabel = new JLabel("Officer ID:");
        idLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        JTextField idField = new JTextField(10);
        idField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JButton findButton = createStyledButton("Find");
        findButton.addActionListener(e -> {
            // Show a dialog to select from all officers
            List<Officer> allOfficers = officerDAO.getAll();
            
            if (allOfficers.isEmpty()) {
                JOptionPane.showMessageDialog(deletePanel,
                    "No officers found in the database.",
                    "No Records",
                    JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            // Create a selection dialog
            String[] options = new String[allOfficers.size()];
            for (int i = 0; i < allOfficers.size(); i++) {
                Officer officer = allOfficers.get(i);
                options[i] = officer.getId() + ": " + officer.getRank() + " " + officer.getFullName();
            }
            
            String selectedOption = (String) JOptionPane.showInputDialog(
                deletePanel,
                "Select an officer to delete:",
                "Select Officer",
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);
            
            if (selectedOption == null) {
                return; // User canceled
            }
            
            // Extract ID from selection
            int selectedId = Integer.parseInt(selectedOption.split(":")[0].trim());
            idField.setText(String.valueOf(selectedId));
        });
        
        JButton deleteButton = createStyledButton("Delete Officer");
        deleteButton.setBackground(new Color(220, 50, 50)); // Override with red for delete
        deleteButton.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                
                // Fetch the officer to show confirmation with name
                Officer officer = officerDAO.read(id);
                
                // Confirm deletion
                int confirm = JOptionPane.showConfirmDialog(
                    deletePanel,
                    "Are you sure you want to delete " + officer.getRank() + " " + officer.getFullName() + "?\n" +
                    "This action cannot be undone.",
                    "Confirm Deletion",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    // Delete the officer
                    officerDAO.delete(id);
                    
                    JOptionPane.showMessageDialog(deletePanel,
                        "Officer deleted successfully.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                    
                    // Clear the field
                    idField.setText("");
                    
                    // Refresh the table
                    refreshTable();
                }
                
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(deletePanel,
                    "Please enter a valid numeric ID.",
                    "Invalid ID",
                    JOptionPane.ERROR_MESSAGE);
            } catch (RecordNotFoundException ex) {
                JOptionPane.showMessageDialog(deletePanel,
                    "Officer not found with ID: " + idField.getText(),
                    "Not Found",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        
        formPanel.add(idLabel);
        formPanel.add(idField);
        formPanel.add(findButton);
        formPanel.add(deleteButton);
        
        // Add components to the delete panel
        deletePanel.add(instructionsPanel, BorderLayout.NORTH);
        deletePanel.add(formPanel, BorderLayout.CENTER);
        
        // Add to tabbed pane
        tabbedPane.addTab("Delete Officer", deletePanel);
    }
    
    /**
     * Create statistics tab
     */
    private void createStatsTab() {
        JPanel statsPanel = new JPanel(new BorderLayout(10, 10));
        statsPanel.setBackground(lightBackground);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Create tabs for different statistics
        JTabbedPane statsTabs = new JTabbedPane();
        statsTabs.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        // Summary panel
        JPanel summaryPanel = new JPanel(new BorderLayout());
        summaryPanel.setBackground(lightBackground);
        
        JTextArea summaryText = new JTextArea();
        summaryText.setEditable(false);
        summaryText.setFont(new Font("Monospaced", Font.PLAIN, 14));
        summaryText.setBackground(Color.WHITE);
        summaryText.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JScrollPane summaryScroll = new JScrollPane(summaryText);
        summaryPanel.add(summaryScroll, BorderLayout.CENTER);
        
        // Refresh button for summary
        JButton refreshSummaryBtn = createStyledButton("Refresh Statistics");
        refreshSummaryBtn.addActionListener(e -> {
            // Generate report and display
            if (officerDAO instanceof InMemoryOfficerDAO) {
                summaryText.setText(((InMemoryOfficerDAO) officerDAO).generateReport());
            } else {
                // Generic report if not using InMemoryOfficerDAO
                generateGenericReport(summaryText);
            }
        });
        
        JPanel summaryButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        summaryButtonPanel.setOpaque(false);
        summaryButtonPanel.add(refreshSummaryBtn);
        summaryPanel.add(summaryButtonPanel, BorderLayout.SOUTH);
        
        // Add the summary panel to the tabs
        statsTabs.addTab("Summary", summaryPanel);
        
        // Add the stats tabs to the main panel
        statsPanel.add(statsTabs, BorderLayout.CENTER);
        
        // Add to tabbed pane
        tabbedPane.addTab("Statistics", statsPanel);
        
        // Initial population of stats
        refreshSummaryBtn.doClick();
    }
    
    /**
     * Generate a generic officer statistics report
     */
    private void generateGenericReport(JTextArea textArea) {
        List<Officer> officers = officerDAO.getAll();
        
        StringBuilder report = new StringBuilder();
        report.append("CIRMS Officer Statistics Report\n");
        report.append("================================\n\n");
        
        report.append("Total officers: ").append(officers.size()).append("\n\n");
        
        // Count officer types
        long detectives = officers.stream()
                .filter(o -> o instanceof Detective)
                .count();
        
        long patrolOfficers = officers.stream()
                .filter(o -> o instanceof PatrolOfficer)
                .count();
        
        long forensicSpecialists = officers.stream()
                .filter(o -> o instanceof ForensicSpecialist)
                .count();
        
        long generalOfficers = officers.size() - detectives - patrolOfficers - forensicSpecialists;
        
        report.append("Officer Types:\n");
        report.append("Detectives: ").append(detectives).append("\n");
        report.append("Patrol Officers: ").append(patrolOfficers).append("\n");
        report.append("Forensic Specialists: ").append(forensicSpecialists).append("\n");
        report.append("General Officers: ").append(generalOfficers).append("\n\n");
        
        // Count ranks
        Map<String, Long> rankCounts = new HashMap<>();
        officers.forEach(o -> {
            String rank = o.getRank();
            rankCounts.put(rank, rankCounts.getOrDefault(rank, 0L) + 1);
        });
        
        report.append("Ranks:\n");
        rankCounts.forEach((rank, count) -> 
            report.append(rank).append(": ").append(count).append("\n"));
        
        report.append("\n");
        
        // Count departments
        Map<String, Long> deptCounts = new HashMap<>();
        officers.forEach(o -> {
            String dept = o.getDepartment();
            if (dept != null && !dept.isEmpty()) {
                deptCounts.put(dept, deptCounts.getOrDefault(dept, 0L) + 1);
            }
        });
        
        report.append("Departments:\n");
        deptCounts.forEach((dept, count) -> 
            report.append(dept).append(": ").append(count).append("\n"));
        
        textArea.setText(report.toString());
    }
    
    /**
     * Create a Detective from form data
     */
    private Detective createDetectiveFromForm(Map<String, JComponent> formComponents, 
            String firstName, String lastName, String badgeNumber, String rank) {
        
        Detective detective = new Detective();
        
        // Set basic officer properties
        setBasicOfficerProperties(detective, formComponents, firstName, lastName, badgeNumber, rank);
        
        // Set detective-specific properties
        JTextField specializationField = (JTextField) formComponents.get("specializationField");
        JTextField yearsExperienceField = (JTextField) formComponents.get("yearsExperienceField");
        JTextField solvedCasesField = (JTextField) formComponents.get("solvedCasesField");
        
        detective.setSpecialization(specializationField.getText().trim());
        
        try {
            int yearsExp = Integer.parseInt(yearsExperienceField.getText().trim());
            detective.setYearsExperience(yearsExp);
        } catch (NumberFormatException e) {
            detective.setYearsExperience(0);
        }
        
        try {
            int solvedCases = Integer.parseInt(solvedCasesField.getText().trim());
            detective.setSolvedCases(solvedCases);
        } catch (NumberFormatException e) {
            detective.setSolvedCases(0);
        }
        
        return detective;
    }
    
    /**
     * Create a Patrol Officer from form data
     */
    private PatrolOfficer createPatrolOfficerFromForm(Map<String, JComponent> formComponents, 
            String firstName, String lastName, String badgeNumber, String rank) {
        
        PatrolOfficer officer = new PatrolOfficer();
        
        // Set basic officer properties
        setBasicOfficerProperties(officer, formComponents, firstName, lastName, badgeNumber, rank);
        
        // Set patrol-specific properties
        JTextField patrolAreaField = (JTextField) formComponents.get("patrolAreaField");
        JTextField vehicleIdField = (JTextField) formComponents.get("vehicleIdField");
        JTextField arrestsMadeField = (JTextField) formComponents.get("arrestsMadeField");
        JCheckBox onDutyCheck = (JCheckBox) formComponents.get("onDutyCheck");
        JTextArea trainingArea = (JTextArea) formComponents.get("trainingArea");
        
        officer.setPatrolArea(patrolAreaField.getText().trim());
        officer.setVehicleId(vehicleIdField.getText().trim());
        
        try {
            int arrests = Integer.parseInt(arrestsMadeField.getText().trim());
            officer.setArrestsMade(arrests);
        } catch (NumberFormatException e) {
            officer.setArrestsMade(0);
        }
        
        officer.setOnDuty(onDutyCheck.isSelected());
        
        // Process training list
        String trainingText = trainingArea.getText().trim();
        if (!trainingText.isEmpty()) {
            String[] trainings = trainingText.split(",");
            for (String training : trainings) {
                String trim = training.trim();
                if (!trim.isEmpty()) {
                    officer.addSpecialTraining(trim);
                }
            }
        }
        
        return officer;
    }
    
    /**
     * Create a Forensic Specialist from form data
     */
    private ForensicSpecialist createForensicSpecialistFromForm(Map<String, JComponent> formComponents, 
            String firstName, String lastName, String badgeNumber, String rank) {
        
        ForensicSpecialist specialist = new ForensicSpecialist();
        
        // Set basic officer properties
        setBasicOfficerProperties(specialist, formComponents, firstName, lastName, badgeNumber, rank);
        
        // Set forensic-specific properties
        JTextField forensicSpecField = (JTextField) formComponents.get("forensicSpecField");
        JTextField laboratoryIdField = (JTextField) formComponents.get("laboratoryIdField");
        JTextField casesProcessedField = (JTextField) formComponents.get("casesProcessedField");
        JTextArea certArea = (JTextArea) formComponents.get("certArea");
        
        specialist.setSpecialization(forensicSpecField.getText().trim());
        specialist.setLaboratoryId(laboratoryIdField.getText().trim());
        
        try {
            int casesProcessed = Integer.parseInt(casesProcessedField.getText().trim());
            specialist.setCasesProcessed(casesProcessed);
        } catch (NumberFormatException e) {
            specialist.setCasesProcessed(0);
        }
        
        // Process certifications list
        String certText = certArea.getText().trim();
        if (!certText.isEmpty()) {
            String[] certs = certText.split(",");
            for (String cert : certs) {
                String trim = cert.trim();
                if (!trim.isEmpty()) {
                    specialist.addCertification(trim);
                }
            }
        }
        
        return specialist;
    }
    
    /**
     * Create a general Officer from form data
     */
    private Officer createGeneralOfficerFromForm(Map<String, JComponent> formComponents, 
            String firstName, String lastName, String badgeNumber, String rank) {
        
        Officer officer = new Officer();
        
        // Set basic officer properties
        setBasicOfficerProperties(officer, formComponents, firstName, lastName, badgeNumber, rank);
        
        return officer;
    }
    
    /**
     * Set common properties for all officer types
     */
    private void setBasicOfficerProperties(Officer officer, Map<String, JComponent> formComponents, 
            String firstName, String lastName, String badgeNumber, String rank) {
        
        officer.setFirstName(firstName);
        officer.setLastName(lastName);
        officer.setBadgeNumber(badgeNumber);
        officer.setRank(rank);
        
        JTextField departmentField = (JTextField) formComponents.get("departmentField");
        JTextField hireDateField = (JTextField) formComponents.get("hireDateField");
        JTextField dobField = (JTextField) formComponents.get("dobField");
        JComboBox<String> genderCombo = (JComboBox<String>) formComponents.get("genderCombo");
        JTextField addressField = (JTextField) formComponents.get("addressField");
        JTextField phoneField = (JTextField) formComponents.get("phoneField");
        JTextField emailField = (JTextField) formComponents.get("emailField");
        
        officer.setDepartment(departmentField.getText().trim());
        
        // Parse dates
        try {
            String hireDateText = hireDateField.getText().trim();
            if (!hireDateText.isEmpty()) {
                officer.setHireDate(CriminalUtils.parseDate(hireDateText));
            }
        } catch (ParseException e) {
            // Ignore invalid date
        }
        
        try {
            String dobText = dobField.getText().trim();
            if (!dobText.isEmpty()) {
                officer.setDateOfBirth(CriminalUtils.parseDate(dobText));
            }
        } catch (ParseException e) {
            // Ignore invalid date
        }
        
        // Set other fields
        officer.setGender((String) genderCombo.getSelectedItem());
        officer.setAddress(addressField.getText().trim());
        officer.setPhoneNumber(phoneField.getText().trim());
        officer.setEmail(emailField.getText().trim());
    }
    
    /**
     * Populate form with officer data
     */
    private void populateFormWithOfficer(Officer officer, Map<String, JComponent> formComponents) {
        // Set basic fields
        JTextField idField = (JTextField) formComponents.get("idField");
        JTextField firstNameField = (JTextField) formComponents.get("firstNameField");
        JTextField lastNameField = (JTextField) formComponents.get("lastNameField");
        JComboBox<String> typeCombo = (JComboBox<String>) formComponents.get("typeCombo");
        JTextField badgeNumberField = (JTextField) formComponents.get("badgeNumberField");
        JTextField rankField = (JTextField) formComponents.get("rankField");
        JTextField departmentField = (JTextField) formComponents.get("departmentField");
        JTextField hireDateField = (JTextField) formComponents.get("hireDateField");
        JTextField dobField = (JTextField) formComponents.get("dobField");
        JComboBox<String> genderCombo = (JComboBox<String>) formComponents.get("genderCombo");
        JTextField addressField = (JTextField) formComponents.get("addressField");
        JTextField phoneField = (JTextField) formComponents.get("phoneField");
        JTextField emailField = (JTextField) formComponents.get("emailField");
        
        idField.setText(String.valueOf(officer.getId()));
        firstNameField.setText(officer.getFirstName());
        lastNameField.setText(officer.getLastName());
        badgeNumberField.setText(officer.getBadgeNumber());
        rankField.setText(officer.getRank());
        departmentField.setText(officer.getDepartment());
        
        if (officer.getHireDate() != null) {
            hireDateField.setText(CriminalUtils.formatDate(officer.getHireDate()));
        } else {
            hireDateField.setText("");
        }
        
        if (officer.getDateOfBirth() != null) {
            dobField.setText(CriminalUtils.formatDate(officer.getDateOfBirth()));
        } else {
            dobField.setText("");
        }
        
        // Set gender
        String gender = officer.getGender();
        for (int i = 0; i < genderCombo.getItemCount(); i++) {
            if (genderCombo.getItemAt(i).equals(gender)) {
                genderCombo.setSelectedIndex(i);
                break;
            }
        }
        
        addressField.setText(officer.getAddress());
        phoneField.setText(officer.getPhoneNumber());
        emailField.setText(officer.getEmail());
        
        // Set officer type and specialized fields
        if (officer instanceof Detective) {
            typeCombo.setSelectedIndex(1); // Detective
            
            Detective detective = (Detective) officer;
            JTextField specializationField = (JTextField) formComponents.get("specializationField");
            JTextField yearsExperienceField = (JTextField) formComponents.get("yearsExperienceField");
            JTextField solvedCasesField = (JTextField) formComponents.get("solvedCasesField");
            
            specializationField.setText(detective.getSpecialization());
            yearsExperienceField.setText(String.valueOf(detective.getYearsExperience()));
            solvedCasesField.setText(String.valueOf(detective.getSolvedCases()));
            
        } else if (officer instanceof PatrolOfficer) {
            typeCombo.setSelectedIndex(2); // Patrol Officer
            
            PatrolOfficer patrolOfficer = (PatrolOfficer) officer;
            JTextField patrolAreaField = (JTextField) formComponents.get("patrolAreaField");
            JTextField vehicleIdField = (JTextField) formComponents.get("vehicleIdField");
            JTextField arrestsMadeField = (JTextField) formComponents.get("arrestsMadeField");
            JCheckBox onDutyCheck = (JCheckBox) formComponents.get("onDutyCheck");
            JTextArea trainingArea = (JTextArea) formComponents.get("trainingArea");
            
            patrolAreaField.setText(patrolOfficer.getPatrolArea());
            vehicleIdField.setText(patrolOfficer.getVehicleId());
            arrestsMadeField.setText(String.valueOf(patrolOfficer.getArrestsMade()));
            onDutyCheck.setSelected(patrolOfficer.isOnDuty());
            
            // Join training list with commas
            List<String> trainings = patrolOfficer.getSpecialTraining();
            if (trainings != null && !trainings.isEmpty()) {
                trainingArea.setText(String.join(", ", trainings));
            } else {
                trainingArea.setText("");
            }
            
        } else if (officer instanceof ForensicSpecialist) {
            typeCombo.setSelectedIndex(3); // Forensic Specialist
            
            ForensicSpecialist specialist = (ForensicSpecialist) officer;
            JTextField forensicSpecField = (JTextField) formComponents.get("forensicSpecField");
            JTextField laboratoryIdField = (JTextField) formComponents.get("laboratoryIdField");
            JTextField casesProcessedField = (JTextField) formComponents.get("casesProcessedField");
            JTextArea certArea = (JTextArea) formComponents.get("certArea");
            
            forensicSpecField.setText(specialist.getSpecialization());
            laboratoryIdField.setText(specialist.getLaboratoryId());
            casesProcessedField.setText(String.valueOf(specialist.getCasesProcessed()));
            
            // Join certification list with commas
            List<String> certifications = specialist.getCertifications();
            if (certifications != null && !certifications.isEmpty()) {
                certArea.setText(String.join(", ", certifications));
            } else {
                certArea.setText("");
            }
            
        } else {
            typeCombo.setSelectedIndex(0); // General Officer
        }
    }
    
    /**
     * Clear the form fields
     */
    private void clearForm(Map<String, JComponent> formComponents, boolean isAddForm) {
        // Reset all text fields
        for (JComponent component : formComponents.values()) {
            if (component instanceof JTextField) {
                ((JTextField) component).setText("");
            } else if (component instanceof JTextArea) {
                ((JTextArea) component).setText("");
            } else if (component instanceof JCheckBox) {
                ((JCheckBox) component).setSelected(false);
            }
        }
        
        // Reset combos to defaults
        JComboBox<String> typeCombo = (JComboBox<String>) formComponents.get("typeCombo");
        JComboBox<String> genderCombo = (JComboBox<String>) formComponents.get("genderCombo");
        
        typeCombo.setSelectedIndex(0);
        genderCombo.setSelectedIndex(0);
        
        // Apply default background color
        JTextField firstNameField = (JTextField) formComponents.get("firstNameField");
        JTextField lastNameField = (JTextField) formComponents.get("lastNameField");
        JTextField badgeNumberField = (JTextField) formComponents.get("badgeNumberField");
        JTextField rankField = (JTextField) formComponents.get("rankField");
        
        firstNameField.setBackground(Color.WHITE);
        lastNameField.setBackground(Color.WHITE);
        badgeNumberField.setBackground(Color.WHITE);
        rankField.setBackground(Color.WHITE);
        
        // Reset editing state
        currentlyEditingOfficer = null;
    }
    
    /**
     * Create a default icon for the application
     */
    private ImageIcon createDefaultIcon() {
        // Create a simple shield icon
        BufferedImage image = new BufferedImage(48, 48, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        
        // Enable anti-aliasing
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw shield background
        g2d.setColor(new Color(30, 70, 120));
        g2d.fillRoundRect(4, 4, 40, 40, 10, 10);
        
        // Draw shield border
        g2d.setColor(new Color(200, 200, 200));
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawRoundRect(4, 4, 40, 40, 10, 10);
        
        // Draw badge star
        g2d.setColor(new Color(220, 220, 100));
        int[] xPoints = {24, 29, 39, 31, 34, 24, 14, 17, 9, 19};
        int[] yPoints = {10, 20, 20, 28, 38, 32, 38, 28, 20, 20};
        g2d.fillPolygon(xPoints, yPoints, 10);
        
        g2d.setColor(new Color(250, 250, 150));
        g2d.setStroke(new BasicStroke(1f));
        g2d.drawPolygon(xPoints, yPoints, 10);
        
        g2d.dispose();
        
        return new ImageIcon(image);
    }
    
    /**
     * Show help dialog
     */
    private void showHelp() {
        JPanel helpPanel = new JPanel(new BorderLayout(10, 10));
        helpPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel helpTitle = new JLabel("Officer Management Help", JLabel.CENTER);
        helpTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        helpPanel.add(helpTitle, BorderLayout.NORTH);
        
        JTextArea helpText = new JTextArea();
        helpText.setEditable(false);
        helpText.setLineWrap(true);
        helpText.setWrapStyleWord(true);
        helpText.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        helpText.setText(
            "Officer Management System\n\n" +
            "This application allows you to manage officer records in the CIRMS system:\n\n" +
            "1. View Tab: Browse, search, and filter officer records\n" +
            "2. Add Tab: Create new officer records\n" +
            "3. Edit Tab: Modify existing officer records\n" +
            "4. Delete Tab: Remove officer records from the system\n" +
            "5. Statistics Tab: View reports and analytics on officer data\n\n" +
            "Required fields are marked with an asterisk (*) and must be completed.\n\n" +
            "You can create different types of officers such as general officers, " +
            "detectives, patrol officers, and forensic specialists, each with " +
            "their own specialized attributes."
        );
        
        JScrollPane scrollPane = new JScrollPane(helpText);
        helpPanel.add(scrollPane, BorderLayout.CENTER);
        
        JOptionPane.showMessageDialog(
            this,
            helpPanel,
            "Officer Management Help",
            JOptionPane.PLAIN_MESSAGE
        );
    }
    
    /**
     * Create a styled text field
     */
    private JTextField createTextField(int columns, boolean editable) {
        JTextField field = new JTextField(columns);
        field.setEditable(editable);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180)),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        
        // Add focus highlighting
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBackground(focusColor);
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(primaryColor),
                    BorderFactory.createEmptyBorder(8, 8, 8, 8)));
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
    
    /**
     * Helper method to add a form row
     */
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
    
    /**
     * Main method to launch the application
     */
    public static void main(String[] args) {
        try {
            // Set look and feel to system default
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Create and display the GUI
        SwingUtilities.invokeLater(() -> {
            OfficerRecordGUI gui = new OfficerRecordGUI();
            gui.setVisible(true);
        });
    }
} 