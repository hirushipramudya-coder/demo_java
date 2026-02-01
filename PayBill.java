package Electricity_Billing_System;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.awt.image.BufferedImageOp;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import javax.imageio.ImageIO;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class PayBill extends JFrame implements ActionListener {

    // --- Color Palette (Matching CalculateBill & Dashboard) ---
    private static final Color PRIMARY_DARK = new Color(25, 25, 25);
    private static final Color ACCENT_GOLD = new Color(255, 193, 7);
    private static final Color SECONDARY_ACCENT = new Color(255, 255, 255);
    private static final Color FIELD_BACKGROUND = new Color(60, 60, 60);
    private static final Color PAID_GREEN = new Color(46, 204, 113);
    private static final Color UNPAID_RED = new Color(231, 76, 60);
    private static final Color WEB_BACKGROUND_OVERLAY = new Color(0, 0, 0, 150);
    private static final Color HOVER_COLOR = ACCENT_GOLD.darker();

    // --- Background Image Setup ---
    private BufferedImage backgroundImage;
    private BufferedImage blurredImage;
    private static final String BACKGROUND_IMAGE_PATH = "/iconn/Electricity-Lines-Generic.jpg";

    // --- Constants for Centered Panel Size ---
    private static final int PANEL_WIDTH = 700;
    private static final int PANEL_HEIGHT = 500;
    
    // Database Constants
    private static final String DB_URL = "jdbc:mysql://localhost:3306/electricity?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    // UI Components
    private JLabel lblMeterValue, lblNameValue, lblUnitsValue, lblAmountValue, lblStatusValue;
    private JComboBox<String> cbBillMonth;
    private JButton btnPay, btnCancel;

    // Customer Data
    private String username;
    private String meterNo;

    // Map to store bill details: Month -> BillData (Units, Amount, Status, Bill ID)
    private Map<String, BillData> billMap = new HashMap<>();

    // Internal class to hold individual bill data
    private static class BillData {
        int units;
        double amount;
        String status;
        int billId;

        public BillData(int billId, int units, double amount, String status) {
            this.billId = billId;
            this.units = units;
            this.amount = amount;
            this.status = status;
        }
    }


    public PayBill(String username) {
        this.username = username;
        setTitle("Bill Payment Portal - " + username);
        
        // Set to full screen/maximized
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        getContentPane().setLayout(new BorderLayout());

        // --- Load and Blur Image ---
        loadAndBlurImage();


        // 1. Full-Screen Background Panel with Image
        JPanel backgroundPanel = createBackgroundPanel();
        backgroundPanel.setLayout(new GridBagLayout()); // Use GridBagLayout to center the form panel


        // --- Centered Form Panel (The "Web Form Box") ---
        JPanel mainPanel = createMainFormPanel();
        
        // Add the centered form panel to the background panel
        backgroundPanel.add(mainPanel); 
        
        // Add the centered background panel to the frame's content pane
        getContentPane().add(backgroundPanel, BorderLayout.CENTER);

        // --- Initial Data Load ---
        loadCustomerAndBillDetails();
        
        setVisible(true);
    }
    
    // =================================================================
    //                    UI CREATION & STYLING METHODS
    // =================================================================

    private void loadAndBlurImage() {
        try {
            // Use getResourceAsStream for robust JAR deployment
            java.io.InputStream imgStream = getClass().getResourceAsStream(BACKGROUND_IMAGE_PATH);
            
            if (imgStream != null) {
                backgroundImage = ImageIO.read(imgStream);
                
                if (backgroundImage != null) {
                    blurredImage = applyGaussianBlur(backgroundImage, 15); // Blur radius 15
                }
            } else {
                System.err.println("Background image not found on classpath: " + BACKGROUND_IMAGE_PATH + ". Using solid color fallback.");
            }
        } catch (Exception e) {
            System.err.println("Error loading or blurring background image: " + e.getMessage());
        }
    }
    
    private JPanel createBackgroundPanel() {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (blurredImage != null) {
                    g.drawImage(blurredImage, 0, 0, getWidth(), getHeight(), this);
                } else {
                    g.setColor(PRIMARY_DARK);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
                
                // Add a dark overlay for better text readability
                g.setColor(WEB_BACKGROUND_OVERLAY);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
    }

    private JPanel createMainFormPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        mainPanel.setBackground(PRIMARY_DARK);
        mainPanel.setBorder(
            BorderFactory.createCompoundBorder(
                new LineBorder(ACCENT_GOLD, 3, true), 
                BorderFactory.createRaisedBevelBorder()
            )
        );

        // --- Header ---
        JLabel lblHeader = new JLabel("Pay Electricity Bill", JLabel.CENTER);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblHeader.setForeground(ACCENT_GOLD);
        lblHeader.setBorder(new EmptyBorder(20, 0, 20, 0));
        mainPanel.add(lblHeader, BorderLayout.NORTH);

        // --- GridBagLayout Setup (Center) ---
        JPanel formPanel = createFormGridPanel();
        mainPanel.add(formPanel, BorderLayout.CENTER);

        // --- Button Panel (Footer) ---
        JPanel buttonPanel = createButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        return mainPanel;
    }
    
    private JPanel createFormGridPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(PRIMARY_DARK);
        formPanel.setBorder(new EmptyBorder(10, 50, 10, 50));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        // 1. Meter Number (Auto-filled)
        lblMeterValue = createValueLabel("Loading...");
        addLabelAndComponent("Meter Number:", lblMeterValue, formPanel, gbc, row++);

        // 2. Customer Name (Auto-filled)
        lblNameValue = createValueLabel("Loading...");
        addLabelAndComponent("Customer Name:", lblNameValue, formPanel, gbc, row++);

        // 3. Bill Month (Drop-down)
        cbBillMonth = createComboBox();
        addLabelAndComponent("Select Bill Month:", cbBillMonth, formPanel, gbc, row++);
        cbBillMonth.addActionListener(this);

        // 4. Units Consumed (Auto-show)
        lblUnitsValue = createValueLabel("-");
        addLabelAndComponent("Units Consumed:", lblUnitsValue, formPanel, gbc, row++);

        // 5. Total Amount (Auto-show)
        lblAmountValue = createValueLabel("-");
        addLabelAndComponent("Total Amount (LKR):", lblAmountValue, formPanel, gbc, row++);

        // 6. Payment Status (Auto-show)
        lblStatusValue = createValueLabel("-");
        addLabelAndComponent("Bill Status:", lblStatusValue, formPanel, gbc, row++);
        
        return formPanel;
    }
    
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 20));
        buttonPanel.setBackground(PRIMARY_DARK);

        btnPay = createStyledButton("PAY NOW");
        btnCancel = createStyledButton("CANCEL");

        btnPay.addActionListener(this);
        btnCancel.addActionListener(this);
        
        buttonPanel.add(btnPay);
        buttonPanel.add(btnCancel);
        
        return buttonPanel;
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lbl.setForeground(SECONDARY_ACCENT);
        return lbl;
    }

    private JLabel createValueLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        lbl.setForeground(ACCENT_GOLD); 
        return lbl;
    }

    private JComboBox<String> createComboBox() {
        JComboBox<String> cb = new JComboBox<>();
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        cb.setBackground(FIELD_BACKGROUND);
        cb.setForeground(SECONDARY_ACCENT);
        cb.setBorder(new LineBorder(ACCENT_GOLD.darker(), 1, true));
        cb.setRenderer(new DefaultListCellRenderer() {
             @Override
             public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                 Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                 c.setBackground(isSelected ? HOVER_COLOR : FIELD_BACKGROUND);
                 c.setForeground(SECONDARY_ACCENT);
                 return c;
             }
        });
        return cb;
    }

    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setBackground(ACCENT_GOLD);
        btn.setForeground(PRIMARY_DARK);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(150, 40));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        // Add hover effect for consistency
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(HOVER_COLOR); 
                btn.setForeground(SECONDARY_ACCENT); 
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(ACCENT_GOLD); 
                btn.setForeground(PRIMARY_DARK);
            }
        });
        
        return btn;
    }
    
    private void addLabelAndComponent(String labelText, JComponent component, JPanel panel, GridBagConstraints gbc, int row) {
        JLabel lbl = createLabel(labelText);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.3;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.weightx = 0.7;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(component, gbc);
    }
    
    // --- Gaussian Blur Method ---
    private BufferedImage applyGaussianBlur(BufferedImage sourceImage, int radius) {
        if (sourceImage == null || radius <= 0) {
            return sourceImage;
        }

        int size = radius * 2 + 1;
        float[] data = new float[size];
        for (int i = 0; i < size; i++) {
            data[i] = 1.0f / size;
        }

        Kernel kernel = new Kernel(size, 1, data);
        BufferedImageOp op = new ConvolveOp(kernel, ConvolveOp.EDGE_NO_OP, null);
        BufferedImage blurredHorizontally = op.filter(sourceImage, null);

        kernel = new Kernel(1, size, data);
        op = new ConvolveOp(kernel, ConvolveOp.EDGE_NO_OP, null);
        return op.filter(blurredHorizontally, null);
    }


    // =================================================================
    //                      DATABASE LOGIC
    // =================================================================

    private void loadCustomerAndBillDetails() {
        meterNo = null; // Reset meter number
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
                
                // 1. Get Meter No and Name
                String detailSQL = "SELECT T1.meter_number, T2.name FROM user_table T1 JOIN customer_details T2 ON T1.meter_number = T2.meter_no WHERE T1.username = ?";
                try (PreparedStatement ps = conn.prepareStatement(detailSQL)) {
                    ps.setString(1, username);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            meterNo = rs.getString("meter_number");
                            String name = rs.getString("name");
                            lblMeterValue.setText(meterNo);
                            lblNameValue.setText(name);
                        } else {
                            lblMeterValue.setText("N/A");
                            lblNameValue.setText("N/A");
                            JOptionPane.showMessageDialog(this, "Customer details not found for user: " + username, "Error", JOptionPane.ERROR_MESSAGE);
                            return; 
                        }
                    }
                }

                // 2. Load Bill Details for the Meter No (Only UNPAID bills)
                if (meterNo == null) return; // Stop if meter number is missing
                
                // Ensure 'Not Paid' is exactly what's in your DB for unpaid status
                String billSQL = "SELECT bill_id, bill_month, units_consumed, total_amount, status FROM bill WHERE meter_no = ? AND status = 'Not Paid' ORDER BY bill_id DESC";
                try (PreparedStatement psBill = conn.prepareStatement(billSQL)) {
                    psBill.setString(1, meterNo);
                    try (ResultSet rsBill = psBill.executeQuery()) {
                        
                        cbBillMonth.removeAllItems();
                        billMap.clear();
                        
                        boolean hasUnpaidBills = false;

                        while (rsBill.next()) {
                            hasUnpaidBills = true;
                            
                            int billId = rsBill.getInt("bill_id");
                            String month = rsBill.getString("bill_month");
                            int units = rsBill.getInt("units_consumed");
                            double amount = rsBill.getDouble("total_amount");
                            String status = rsBill.getString("status");
                            
                            // Check for null or empty month name
                            if (month != null && !month.trim().isEmpty()) {
                                billMap.put(month, new BillData(billId, units, amount, status));
                                cbBillMonth.addItem(month);
                            } else {
                                System.err.println("Warning: Bill found with missing month name for bill_id: " + billId);
                            }
                        }
                        
                        if (!hasUnpaidBills) {
                            cbBillMonth.addItem("No Unpaid Bills");
                        }
                    }
                }
                
                // Set the default selection and update the detail panel
                if (cbBillMonth.getItemCount() > 0) {
                    cbBillMonth.setSelectedIndex(0);
                }
                updateBillDetailsPanel(); 

            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error during data load: " + ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
            // On severe error, ensure UI reflects failure
            lblUnitsValue.setText("Error");
            lblAmountValue.setText("Error");
            lblStatusValue.setText("Error");
            btnPay.setEnabled(false);
        }
    }
    
    private void processPayment() {
        String selectedMonth = (String) cbBillMonth.getSelectedItem();
        if (selectedMonth == null || selectedMonth.equals("No Unpaid Bills")) {
            JOptionPane.showMessageDialog(this, "No outstanding bill selected.", "Payment Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        BillData data = billMap.get(selectedMonth);

        int confirmation = JOptionPane.showConfirmDialog(this, 
            "Confirm payment of LKR " + String.format("%.2f", data.amount) + " for the " + selectedMonth + " bill?", 
            "Confirm Payment", JOptionPane.YES_NO_OPTION);

        if (confirmation == JOptionPane.YES_OPTION) {
            
            String updateSQL = "UPDATE bill SET status = 'Paid' WHERE bill_id = ?";

            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                     PreparedStatement ps = conn.prepareStatement(updateSQL)) {

                    ps.setInt(1, data.billId);
                    int rowsAffected = ps.executeUpdate();

                    if (rowsAffected > 0) {
                        JOptionPane.showMessageDialog(this, "Payment successful! The " + selectedMonth + " bill is now Paid.", "Success", JOptionPane.INFORMATION_MESSAGE);
                        
                        // Reload data to update the UI
                        loadCustomerAndBillDetails();
                    } else {
                        JOptionPane.showMessageDialog(this, "Payment failed: Could not update database.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database Error during payment: " + ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // =================================================================
    //                      UI UPDATE LOGIC
    // =================================================================

    private void updateBillDetailsPanel() {
        String selectedMonth = (String) cbBillMonth.getSelectedItem();

        if (selectedMonth == null || selectedMonth.equals("No Unpaid Bills")) {
            lblUnitsValue.setText("-");
            lblAmountValue.setText("-");
            lblStatusValue.setText("No Outstanding Bills");
            lblStatusValue.setForeground(PAID_GREEN);
            btnPay.setEnabled(false);
            return;
        }

        BillData data = billMap.get(selectedMonth);

        if (data != null) {
            lblUnitsValue.setText(String.valueOf(data.units));
            lblAmountValue.setText(String.format("%.2f", data.amount));
            lblStatusValue.setText(data.status);
            
            if (data.status.equalsIgnoreCase("Not Paid") || data.status.equalsIgnoreCase("Unpaid")) {
                lblStatusValue.setForeground(UNPAID_RED);
                btnPay.setEnabled(true);
            } else {
                lblStatusValue.setText("Paid"); 
                lblStatusValue.setForeground(PAID_GREEN);
                btnPay.setEnabled(false);
            }
        } else {
            lblUnitsValue.setText("N/A");
            lblAmountValue.setText("N/A");
            lblStatusValue.setText("Error Loading Data");
            lblStatusValue.setForeground(SECONDARY_ACCENT);
            btnPay.setEnabled(false);
        }
    }

    // =================================================================
    //                      ACTION LISTENER
    // =================================================================

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnCancel) {
            dispose();
            new Customerhp(this.username).setVisible(true);
            // You should typically create a new Customerhp(this.username) here 
            // to return to the dashboard, if that class exists.
            
        } else if (e.getSource() == cbBillMonth) {
            // Update details when a new month is selected
            updateBillDetailsPanel();
            
        } else if (e.getSource() == btnPay) {
            processPayment();
        }
    }

    public static void main(String[] args) {
        // Use a valid username (e.g., 'testuser123') that has unpaid bills for testing
        SwingUtilities.invokeLater(() -> new PayBill("TEST_USER"));
    }
}