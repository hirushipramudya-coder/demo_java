package Electricity_Billing_System;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector; 
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ReportPage extends JFrame {

    // --- Color Palette (Consistent Theme) ---
    private static final Color PRIMARY_DARK = new Color(25, 25, 25);
    private static final Color ACCENT_GOLD = new Color(255, 193, 7);
    private static final Color SECONDARY_ACCENT = new Color(255, 255, 255);
    private static final Color FIELD_BACKGROUND = new Color(60, 60, 60);

    // Database Constants
    private static final String DB_URL = "jdbc:mysql://localhost:3306/electricity?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    private String loggedInUsername;
    private JTable billTable;
    private DefaultTableModel tableModel; // Use standard TableModel
    private JLabel lblProfileName, lblProfileMeter, lblProfileAddress;

    public ReportPage(String username) {
        this.loggedInUsername = username;
        setTitle("Customer Report - " + username);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Close this window only

        // --- Main Content Panel ---
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(20, 20));
        mainPanel.setBackground(PRIMARY_DARK);
        mainPanel.setBorder(new EmptyBorder(30, 50, 30, 50));
        
        // --- 1. Header and Profile Panel (NORTH) ---
        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 0, 15));
        headerPanel.setBackground(PRIMARY_DARK);
        
        JLabel lblTitle = new JLabel("Customer Report Overview", JLabel.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblTitle.setForeground(ACCENT_GOLD);
        headerPanel.add(lblTitle);

        JPanel profilePanel = createProfilePanel();
        headerPanel.add(profilePanel);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // --- 2. Billing History Table (CENTER) ---
        JScrollPane tableScrollPane = createBillTablePanel();
        mainPanel.add(tableScrollPane, BorderLayout.CENTER);

        // --- 3. Footer/Back Button (SOUTH) ---
        JButton btnBack = createStyledButton("Back to Dashboard");
        
        // ⭐ CORE CHANGE: Add ActionListener to show Customerhp again
        btnBack.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Instantiate and show the Customerhp frame
                new Customerhp(loggedInUsername).setVisible(true);
                // Close the current ReportPage frame
                dispose(); 
            }
        });
        
        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        southPanel.setBackground(PRIMARY_DARK);
        southPanel.add(btnBack);
        mainPanel.add(southPanel, BorderLayout.SOUTH);

        getContentPane().add(mainPanel);
        loadCustomerData(); // Load data on initialization
        setVisible(true);
    }

    // --- UI Component Builders ---

    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 20, 0));
        panel.setBackground(FIELD_BACKGROUND);
        panel.setBorder(BorderFactory.createTitledBorder(
            new LineBorder(ACCENT_GOLD, 1), 
            "Customer Profile", 
            TitledBorder.LEFT, 
            TitledBorder.TOP, 
            new Font("Segoe UI", Font.BOLD, 16), 
            ACCENT_GOLD
        ));
        
        lblProfileName = new JLabel("Name: Loading...");
        lblProfileMeter = new JLabel("Meter No: Loading...");
        lblProfileAddress = new JLabel("Address: Loading...");

        styleProfileLabel(lblProfileName);
        styleProfileLabel(lblProfileMeter);
        styleProfileLabel(lblProfileAddress);

        panel.add(lblProfileName);
        panel.add(lblProfileMeter);
        panel.add(lblProfileAddress);
        return panel;
    }

    private JScrollPane createBillTablePanel() {
        // Define column names
        String[] columnNames = {"Month", "Units Consumed", "Total Bill (Rs)", "Payment Status"};
        tableModel = new DefaultTableModel(columnNames, 0); 
        
        billTable = new JTable(tableModel);
        billTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // Style the table for the dark theme
        billTable.setBackground(FIELD_BACKGROUND);
        billTable.setForeground(SECONDARY_ACCENT);
        billTable.setGridColor(ACCENT_GOLD.darker());
        billTable.setRowHeight(25);
        billTable.setSelectionBackground(ACCENT_GOLD);
        billTable.setSelectionForeground(PRIMARY_DARK);
        
        // Disable editing in the table
        billTable.setDefaultEditor(Object.class, null); 

        // Style the table header
        billTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 16));
        billTable.getTableHeader().setBackground(ACCENT_GOLD);
        billTable.getTableHeader().setForeground(PRIMARY_DARK);

        JLabel lblTableTitle = new JLabel("Billing and Payment History", JLabel.CENTER);
        lblTableTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTableTitle.setForeground(SECONDARY_ACCENT);
        
        JPanel tableContainer = new JPanel(new BorderLayout(0, 10));
        tableContainer.setBackground(PRIMARY_DARK);
        tableContainer.add(lblTableTitle, BorderLayout.NORTH);
        
        JScrollPane scrollPane = new JScrollPane(billTable);
        scrollPane.getViewport().setBackground(FIELD_BACKGROUND); // Set scroll viewport color
        scrollPane.setBorder(new LineBorder(ACCENT_GOLD, 2));
        tableContainer.add(scrollPane, BorderLayout.CENTER);
        
        return scrollPane;
    }
    
    // Helper to style profile labels
    private void styleProfileLabel(JLabel lbl) {
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        lbl.setForeground(SECONDARY_ACCENT);
        lbl.setBorder(new EmptyBorder(10, 15, 10, 15));
    }
    
    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setForeground(PRIMARY_DARK);
        btn.setBackground(ACCENT_GOLD);
        btn.setFocusPainted(false);
        btn.setBorder(new LineBorder(ACCENT_GOLD.darker(), 2, true));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(200, 45));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(ACCENT_GOLD.darker());
                btn.setForeground(SECONDARY_ACCENT);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(ACCENT_GOLD);
                btn.setForeground(PRIMARY_DARK);
            }
        });
        return btn;
    }

    // --- Data Loading Logic ---

    private void loadCustomerData() {
        Connection conn = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);

            // 1. Get Meter Number and Profile Details
            String userSql = "SELECT ut.meter_number, cd.name, cd.address FROM user_table ut JOIN customer_details cd ON ut.meter_number = cd.meter_no WHERE ut.username = ?";
            String meterNo = null;

            try (PreparedStatement psUser = conn.prepareStatement(userSql)) {
                psUser.setString(1, loggedInUsername);
                try (ResultSet rsUser = psUser.executeQuery()) {
                    if (rsUser.next()) {
                        meterNo = rsUser.getString("meter_number");
                        // Update Profile Labels
                        lblProfileName.setText("Name: " + rsUser.getString("name"));
                        lblProfileMeter.setText("Meter No: " + meterNo);
                        lblProfileAddress.setText("Address: " + rsUser.getString("address"));
                    } else {
                        JOptionPane.showMessageDialog(this, "Customer profile not found. Meter number lookup failed.", "Data Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
            }

            // 2. Load Billing History for the Meter Number
            if (meterNo != null) {
                // Using the corrected column names: bill_month, units_consumed, total_amount, status
                String billSql = "SELECT bill_month, units_consumed, total_amount, status FROM bill WHERE meter_no = ?";
                
                try (PreparedStatement psBill = conn.prepareStatement(billSql)) {
                    psBill.setString(1, meterNo);
                    try (ResultSet rsBill = psBill.executeQuery()) {
                        // Clear existing table data
                        tableModel.setRowCount(0); 

                        // Populate the table model row by row
                        while (rsBill.next()) {
                            Vector<Object> row = new Vector<>();
                            row.add(rsBill.getString("bill_month"));
                            row.add(rsBill.getInt("units_consumed"));
                            row.add(rsBill.getDouble("total_amount")); 
                            row.add(rsBill.getString("status"));
                            tableModel.addRow(row);
                        }
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error during report load: " + e.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                     // Log or ignore
                }
            }
        }
    }

    // --- Main Method for Standalone Testing ---
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
             // Fallback
        }
        // Replace "testuser" with a valid username from your 'user_table' for testing
        SwingUtilities.invokeLater(() -> new ReportPage("testuser")); 
    }
}