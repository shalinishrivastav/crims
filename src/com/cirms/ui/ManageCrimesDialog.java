package com.cirms.ui;

import javax.swing.*; //// Swing UI components
import javax.swing.table.DefaultTableModel;
import java.awt.*;  // Layouts, colors, graphic
import java.awt.event.*; // Event listeners (used for buttons)
import java.text.ParseException;
import java.util.List;
import java.util.ArrayList;
import java.util.Date;
import com.cirms.model.Crime;
import com.cirms.utils.CriminalUtils;

public class ManageCrimesDialog extends JDialog {
    private static final long serialVersionUID = 1L;
    private List<Crime> crimeList;
    private DefaultTableModel tableModel;
    private boolean readOnly;

    public ManageCrimesDialog(JFrame parent, List<Crime> crimes, boolean modal) {
        super(parent, "Manage Crimes", modal);
        this.crimeList = crimes;
        this.readOnly = false;
        initializeUI();
    }

    private void initializeUI() {
        setSize(800, 600);
        setLocationRelativeTo(getOwner());
        setLayout(new BorderLayout(10, 10));
        
        // Create table
        String[] columnNames = {"Type", "Date", "Location", "Severity", "Solved", "Description"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return !readOnly;
            }
        };
        
        JTable crimeTable = new JTable(tableModel);
        crimeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        refreshTable();
        
        // Add table to scroll pane
        JScrollPane scrollPane = new JScrollPane(crimeTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // Create button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        if (!readOnly) {
            JButton addButton = new JButton("Add Crime");
            addButton.addActionListener(e -> addCrime());
            
            JButton removeButton = new JButton("Remove Crime");
            removeButton.addActionListener(e -> {
                int selectedRow = crimeTable.getSelectedRow();
                if (selectedRow != -1) {
                    crimeList.remove(selectedRow);
                    refreshTable();
                }
            });
            
            buttonPanel.add(addButton);
            buttonPanel.add(removeButton);
        }
        
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Crime crime : crimeList) {
            String severityText;
            switch (crime.getSeverity()) {
                case Crime.SEVERITY_HIGH:
                    severityText = "High";
                    break;
                case Crime.SEVERITY_MEDIUM:
                    severityText = "Medium";
                    break;
                default:
                    severityText = "Low";
            }
            
            Object[] row = {
                crime.getType(),
                CriminalUtils.formatDate(crime.getDate()),
                crime.getLocation(),
                severityText,
                crime.isSolved() ? "Yes" : "No",
                crime.getDescription()
            };
            tableModel.addRow(row);
        }
    }
    
    private void addCrime() {
        // Create input fields
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{
            Crime.TYPE_VIOLENT,
            Crime.TYPE_THEFT,
            Crime.TYPE_CYBER,
            Crime.TYPE_DRUG,
            Crime.TYPE_FRAUD,
            Crime.TYPE_OTHER
        });
        JTextField dateField = new JTextField(10);
        JTextField locationField = new JTextField(20);
        JComboBox<String> severityCombo = new JComboBox<>(new String[]{"Low", "Medium", "High"});
        JCheckBox solvedCheck = new JCheckBox();
        JTextArea descArea = new JTextArea(4, 20);
        
        // Create input panel
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Add components
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Type:"), gbc);
        gbc.gridx = 1;
        panel.add(typeCombo, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Date (yyyy-MM-dd):"), gbc);
        gbc.gridx = 1;
        panel.add(dateField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Location:"), gbc);
        gbc.gridx = 1;
        panel.add(locationField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Severity:"), gbc);
        gbc.gridx = 1;
        panel.add(severityCombo, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Solved:"), gbc);
        gbc.gridx = 1;
        panel.add(solvedCheck, gbc);
        
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        panel.add(new JScrollPane(descArea), gbc);
        
        // Show dialog
        int result = JOptionPane.showConfirmDialog(
            this, panel, "Add Crime",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            
        if (result == JOptionPane.OK_OPTION) {
            try {
                String type = (String) typeCombo.getSelectedItem();
                Date date = CriminalUtils.parseDate(dateField.getText().trim());
                String location = locationField.getText().trim();
                String description = descArea.getText().trim();
                
                // Convert severity string to integer constant
                int severity;
                switch ((String) severityCombo.getSelectedItem()) {
                    case "High":
                        severity = Crime.SEVERITY_HIGH;
                        break;
                    case "Medium":
                        severity = Crime.SEVERITY_MEDIUM;
                        break;
                    default:
                        severity = Crime.SEVERITY_LOW;
                }
                
                // Create new crime with all parameters
                Crime crime = new Crime(type, date, location, description, severity);
                crime.setSolved(solvedCheck.isSelected());
                
                // Add to list and refresh
                crimeList.add(crime);
                refreshTable();
                
            } catch (ParseException e) {
                JOptionPane.showMessageDialog(this,
                    "Invalid date format. Please use yyyy-MM-dd",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    public void setReadOnly(boolean readOnly) {
        this.readOnly = readOnly;
    }
} 