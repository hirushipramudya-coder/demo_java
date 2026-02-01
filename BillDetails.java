package Electricity_Billing_System;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.Vector;

public class BillDetails extends JFrame implements ActionListener {

    // --- Color Palette (Matching Dashboard) ---
    private static final Color PRIMARY_DARK = new Color(25, 25, 25);
    private static final Color ACCENT_GOLD = new Color(255, 193, 7);
    private static final Color SECONDARY_ACCENT = new Color(255, 255, 255);
    private static final Color TABLE_HEADER_BG = new Color(50, 50, 50);
    private static final Color TABLE_ROW_EVEN = new Color(40, 40, 40);
    private static final Color TABLE_ROW_ODD = new Color(30, 30, 30);
    private static final Color PAID_GREEN = new Color(46, 204, 113);
    private static final Color UNPAID_RED = new Color(231, 76, 60);

    // Database Constants
    private static final String DB_URL = "jdbc:mysql://localhost:3306/electricity?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    // UI Components
    private JButton btnBack;
    private JTable billTable;
    private DefaultTableModel tableModel;
    private String customerUsername;
    private String meterNo;

    public BillDetails(String username) {
        this.customerUsername = username;
        setTitle("Bill History - " + username);
        
        // Set up the main frame
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(PRIMARY_DARK);

        // --- Header Panel ---
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // --- Main Content (Table) ---
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(PRIMARY_DARK);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        
        setupTable();
        
        JScrollPane scrollPane = new JScrollPane(billTable);
        scrollPane.getViewport().setBackground(PRIMARY_DARK);
        scrollPane.setBorder(BorderFactory.createLineBorder(ACCENT_GOLD, 2));

        contentPanel.add(scrollPane, BorderLayout.CENTER);
        add(contentPanel, BorderLayout.CENTER);

        // --- Load Data and Finalize ---
        loadCustomerAndBillDetails();
        
        setVisible(true);
    }

    // =================================================================
    //                    UI CREATION & STYLING METHODS
    // =================================================================

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PRIMARY_DARK.darker());
        panel.setPreferredSize(new Dimension(1200, 70));
        panel.setBorder(BorderFactory.createMatteBorder(0, 0, 3, 0, ACCENT_GOLD));

        JLabel lblTitle = new JLabel("  Customer Bill History", JLabel.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblTitle.setForeground(ACCENT_GOLD);
        panel.add(lblTitle, BorderLayout.WEST);

        btnBack = new JButton("Back to Dashboard");
        btnBack.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnBack.setBackground(ACCENT_GOLD);
        btnBack.setForeground(PRIMARY_DARK);
        btnBack.setFocusPainted(false);
        btnBack.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnBack.addActionListener(this);
        
        JPanel buttonContainer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 15));
        buttonContainer.setBackground(PRIMARY_DARK.darker());
        buttonContainer.add(btnBack);
        
        panel.add(buttonContainer, BorderLayout.EAST);
        return panel;
    }

    private void setupTable() {
        // Define column names
        String[] columnNames = {"Bill ID", "Month", "Units Consumed", "Total Amount (LKR)", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // All cells are non-editable
            }
        };

        billTable = new JTable(tableModel);
        
        // --- Table Styling ---
        billTable.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        billTable.setBackground(PRIMARY_DARK);
        billTable.setForeground(SECONDARY_ACCENT);
        billTable.setRowHeight(30);
        billTable.setGridColor(TABLE_ROW_EVEN);
        billTable.setSelectionBackground(ACCENT_GOLD.darker());
        billTable.setSelectionForeground(SECONDARY_ACCENT);
        billTable.setShowVerticalLines(false);
        billTable.setShowHorizontalLines(true);

        // Header Styling
        billTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 18));
        billTable.getTableHeader().setBackground(TABLE_HEADER_BG);
        billTable.getTableHeader().setForeground(ACCENT_GOLD);
        billTable.getTableHeader().setReorderingAllowed(false);
        billTable.getTableHeader().setResizingAllowed(true);
        billTable.getTableHeader().setPreferredSize(new Dimension(1, 40));
        
        // Custom Cell Renderer for rows and status color
        billTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel cell = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                // Row striping
                if (!isSelected) {
                    cell.setBackground(row % 2 == 0 ? TABLE_ROW_EVEN : TABLE_ROW_ODD);
                }
                cell.setForeground(SECONDARY_ACCENT);
                
                // Status column coloring (Column 4: "Status")
                if (column == 4 && value != null) {
                    String status = value.toString();
                    if (status.equalsIgnoreCase("Paid")) {
                        cell.setForeground(PAID_GREEN);
                    } else if (status.equalsIgnoreCase("Not Paid") || status.equalsIgnoreCase("Unpaid")) {
                        cell.setForeground(UNPAID_RED);
                    }
                }
                
                // Alignment
                if (column == 2 || column == 3) { // Units and Amount (Right aligned)
                    cell.setHorizontalAlignment(SwingConstants.RIGHT);
                } else {
                    cell.setHorizontalAlignment(SwingConstants.CENTER);
                }
                
                cell.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10)); // Padding
                
                return cell;
            }
        });
        
        // Set column widths (adjust as needed)
        billTable.getColumnModel().getColumn(0).setPreferredWidth(50); // Bill ID
        billTable.getColumnModel().getColumn(1).setPreferredWidth(100); // Month
        billTable.getColumnModel().getColumn(2).setPreferredWidth(100); // Units Consumed
        billTable.getColumnModel().getColumn(3).setPreferredWidth(100); // Total Amount
        billTable.getColumnModel().getColumn(4).setPreferredWidth(80);  // Status
    }

    // =================================================================
    //                      DATABASE LOGIC
    // =================================================================

    private void loadCustomerAndBillDetails() {
        tableModel.setRowCount(0); // Clear existing table data
        meterNo = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
                
                // 1. Get Meter No
                String meterSQL = "SELECT meter_number FROM user_table WHERE username = ?";
                try (PreparedStatement psMeter = conn.prepareStatement(meterSQL)) {
                    psMeter.setString(1, customerUsername);
                    try (ResultSet rsMeter = psMeter.executeQuery()) {
                        if (rsMeter.next()) {
                            meterNo = rsMeter.getString("meter_number");
                        } else {
                            JOptionPane.showMessageDialog(this, "Meter number not found for user: " + customerUsername, "Error", JOptionPane.ERROR_MESSAGE);
                            return; 
                        }
                    }
                }

                // 2. Load ALL Bill Details for the Meter No
                if (meterNo == null) return;
                
                // Select all bill columns for the meter number, ordered by month (or bill ID)
                String billSQL = "SELECT bill_id, bill_month, units_consumed, total_amount, status FROM bill WHERE meter_no = ? ORDER BY bill_id DESC";
                try (PreparedStatement psBill = conn.prepareStatement(billSQL)) {
                    psBill.setString(1, meterNo);
                    try (ResultSet rsBill = psBill.executeQuery()) {
                        
                        while (rsBill.next()) {
                            Vector<Object> row = new Vector<>();
                            row.add(rsBill.getInt("bill_id"));
                            row.add(rsBill.getString("bill_month"));
                            row.add(rsBill.getInt("units_consumed"));
                            // Format amount to two decimal places
                            row.add(String.format("%.2f", rsBill.getDouble("total_amount"))); 
                            row.add(rsBill.getString("status"));
                            
                            tableModel.addRow(row);
                        }
                        
                        if (tableModel.getRowCount() == 0) {
                             JOptionPane.showMessageDialog(this, "No bill records found for Meter No: " + meterNo, "Info", JOptionPane.INFORMATION_MESSAGE);
                        }
                    }
                }

            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error during bill history load: " + ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =================================================================
    //                      ACTION LISTENER
    // =================================================================

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnBack) {
            dispose();
            // Re-open the customer dashboard, passing the username back
            new Customerhp(customerUsername).setVisible(true);
        }
    }

    public static void main(String[] args) {
        // Use a valid username (e.g., 'testuser123') for testing
        SwingUtilities.invokeLater(() -> new BillDetails("TEST_USER"));
    }
}