package Electricity_Billing_System;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.Vector;

public class LateFeeApplication extends JFrame implements ActionListener {

    // --- Database Constants ---
    private static final String DB_URL = "jdbc:mysql://localhost:3306/electricity?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    // --- Color Palette ---
    private static final Color PRIMARY_DARK = new Color(25, 25, 25);
    private static final Color ACCENT_GOLD = new Color(255, 193, 7);
    private static final Color SECONDARY_ACCENT = Color.WHITE;
    private static final Color CARD_BACKGROUND = new Color(40, 40, 40);
    private static final Color ACCENT_RED = new Color(220, 50, 50);

    private String customerUsername;
    private String meterNo;

    private JTable billTable;
    private DefaultTableModel tableModel;
    private JTextArea reasonArea;
    private JButton submitButton, backButton;

    public LateFeeApplication(String username) {
        this.customerUsername = username;
        
        // 1. Fetch Meter Number (Required for DB Query)
        fetchMeterNumber();

        if (this.meterNo == null) {
            JOptionPane.showMessageDialog(this, "Could not retrieve meter number. Cannot proceed.", "Error", JOptionPane.ERROR_MESSAGE);
            // Optionally, return to dashboard instead of just disposing
            dispose();
            new Customerhp(username).setVisible(true);
            return;
        }

        setTitle("Late Fee Application & Unpaid Bills");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(PRIMARY_DARK);

        // --- Header ---
        JLabel header = new JLabel("🚨 Application for Late Fee Waiver / PTP", JLabel.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 32));
        header.setForeground(ACCENT_RED);
        header.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
        add(header, BorderLayout.NORTH);

        // --- Main Content Panel (Bills + Form) ---
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(PRIMARY_DARK);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 50, 20, 50));
        
        // --- A. Unpaid Bills Table ---
        mainPanel.add(createBillTablePanel());
        mainPanel.add(Box.createVerticalStrut(20));

        // --- B. Application Form ---
        mainPanel.add(createApplicationFormPanel());
        mainPanel.add(Box.createVerticalStrut(20));

        // --- C. Buttons ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        buttonPanel.setBackground(PRIMARY_DARK);
        
        submitButton = createStyledButton("Submit Application", ACCENT_GOLD);
        backButton = createStyledButton("◄ Back to Dashboard", ACCENT_RED);
        
        buttonPanel.add(submitButton);
        buttonPanel.add(backButton);
        
        mainPanel.add(buttonPanel);
        mainPanel.add(Box.createVerticalGlue()); // Push content up

        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        setVisible(true);
        
        // Load bills after UI setup
        loadUnpaidBills();
    }
    
    // =================================================================
    //                   UI Component Creation
    // =================================================================

    private JPanel createBillTablePanel() {
        // Table Model Setup
        String[] columnNames = {"Bill ID", "Month", "Units Consumed (KWH)", "Total Amount (Rs.)"};
        tableModel = new DefaultTableModel(null, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Users cannot edit table data
            }
        };
        billTable = new JTable(tableModel);
        
        // Table Styling
        billTable.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        billTable.setForeground(SECONDARY_ACCENT);
        billTable.setBackground(CARD_BACKGROUND);
        billTable.setRowHeight(30);
        billTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 16));
        billTable.getTableHeader().setBackground(ACCENT_GOLD.darker());
        billTable.getTableHeader().setForeground(PRIMARY_DARK);
        billTable.setSelectionBackground(ACCENT_GOLD.brighter());
        billTable.setSelectionForeground(PRIMARY_DARK);
        billTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Scroll Pane
        JScrollPane scrollPane = new JScrollPane(billTable);
        scrollPane.setPreferredSize(new Dimension(800, 300));
        scrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(ACCENT_GOLD, 2),
            " UNPAID BILLS ",
            0, 0, new Font("Segoe UI", Font.BOLD, 18), ACCENT_GOLD
        ));

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panel.setBackground(PRIMARY_DARK);
        panel.add(scrollPane);
        return panel;
    }
    
    private JPanel createApplicationFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(CARD_BACKGROUND);
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(ACCENT_RED, 2),
            " LATE FEE WAIVER/PTP REQUEST ",
            0, 0, new Font("Segoe UI", Font.BOLD, 18), ACCENT_RED
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Label 1: Instructions
        JLabel instructionLabel = new JLabel("1. Select a bill from the table above.");
        instructionLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        instructionLabel.setForeground(SECONDARY_ACCENT);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        formPanel.add(instructionLabel, gbc);

        // Label 2: Reason Field Label
        JLabel reasonLabel = new JLabel("2. State the reason for late payment:");
        reasonLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        reasonLabel.setForeground(SECONDARY_ACCENT);
        gbc.gridy = 1; 
        formPanel.add(reasonLabel, gbc);

        // Text Area for Reason
        reasonArea = new JTextArea(5, 40);
        reasonArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        reasonArea.setLineWrap(true);
        reasonArea.setWrapStyleWord(true);
        reasonArea.setBackground(PRIMARY_DARK.brighter());
        reasonArea.setForeground(SECONDARY_ACCENT);
        JScrollPane reasonScrollPane = new JScrollPane(reasonArea);
        reasonScrollPane.setBorder(BorderFactory.createLineBorder(ACCENT_GOLD, 1));
        
        gbc.gridy = 2; gbc.ipady = 50; // Increased padding for textarea
        formPanel.add(reasonScrollPane, gbc);
        
        return formPanel;
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setBackground(color);
        button.setForeground(PRIMARY_DARK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.darker(), 2),
            BorderFactory.createEmptyBorder(10, 30, 10, 30)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(this);
        return button;
    }

    // =================================================================
    //                   Data and Logic Methods
    // =================================================================

    private void fetchMeterNumber() {
        // Query remains the same since 'user_table' is used here
        String sql = "SELECT meter_number FROM user_table WHERE username = ?";
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                
                ps.setString(1, customerUsername);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    this.meterNo = rs.getString("meter_number");
                }
            }
        } catch (Exception e) {
            System.err.println("DB Error: Could not fetch meter number: " + e.getMessage());
        }
    }

    private void loadUnpaidBills() {
        if (this.meterNo == null) return;
        
        tableModel.setRowCount(0); // Clear existing data
        
        // *** CORRECTED SQL: Using table name 'bill' ***
        String sql = "SELECT bill_id, bill_month, units_consumed, total_amount " +
                     "FROM bill WHERE meter_no = ? AND status = 'Not Paid' ORDER BY bill_month ASC";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                
                ps.setString(1, this.meterNo);
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add(rs.getString("bill_id"));
                    row.add(rs.getString("bill_month"));
                    row.add(rs.getInt("units_consumed"));
                    row.add(String.format("%,.2f", rs.getDouble("total_amount")));
                    tableModel.addRow(row);
                }
                
                if (tableModel.getRowCount() == 0) {
                     JOptionPane.showMessageDialog(this, 
                        "No unpaid bills found. All clear!", 
                        "Information", JOptionPane.INFORMATION_MESSAGE);
                }

            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error fetching unpaid bills: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void submitApplication() {
        int selectedRow = billTable.getSelectedRow();
        String reason = reasonArea.getText().trim();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select one unpaid bill from the table.", "Missing Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (reason.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please state your reason for the late fee application.", "Missing Reason", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String billId = (String) tableModel.getValueAt(selectedRow, 0);
        String billMonth = (String) tableModel.getValueAt(selectedRow, 1);
        
        // --- Placeholder for storing application data ---
        // In a real system, you would save this application to a separate table (e.g., late_fee_applications)
        // for administrative review.
        
        String applicationMessage = String.format(
            "Application Submitted Successfully!\n\n" +
            "Meter No: %s\n" +
            "Selected Bill: Bill ID %s (Month: %s)\n" +
            "Reason: %s\n\n" +
            "Your request is now pending review by the Administration Department. You will be notified of the decision.",
            this.meterNo, billId, billMonth, reason
        );
        
        JOptionPane.showMessageDialog(this, applicationMessage, "Submission Confirmation", JOptionPane.INFORMATION_MESSAGE);

        // Optionally clear the form after submission
        tableModel.removeRow(selectedRow); // Remove the applied bill from the list (since it's now under review)
        reasonArea.setText("");
        
        if (tableModel.getRowCount() == 0) {
            // Re-open the main dashboard if all bills are dealt with
            dispose();
            new Customerhp(customerUsername).setVisible(true);
        }
    }


    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == submitButton) {
            submitApplication();
        } else if (ae.getSource() == backButton) {
            dispose();
            new Customerhp(customerUsername).setVisible(true);
        }
    }
}