package Electricity_Billing_System;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
// Imports for image handling and blurring
import java.awt.image.BufferedImage;
import java.awt.image.BufferedImageOp;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import javax.imageio.ImageIO;

public class CashPayment extends JFrame implements ActionListener {

    // --- Color Palette ---
    private static final Color PRIMARY_DARK = new Color(25, 25, 25);
    private static final Color ACCENT_GOLD = new Color(255, 193, 7);
    private static final Color SECONDARY_ACCENT = new Color(255, 255, 255);
    private static final Color FIELD_BACKGROUND = new Color(60, 60, 60);
    private static final Color DISPLAY_VALUE_COLOR = new Color(255, 255, 255);
    private static final Color DISPLAY_BG_COLOR = new Color(35, 35, 35);
    private static final Color DISABLED_BG_COLOR = new Color(50, 50, 50);
    // Overlay color for the blurred background to improve readability
    private static final Color WEB_BACKGROUND_OVERLAY = new Color(0, 0, 0, 150); 

    // --- Database Constants ---
    private static final String DB_URL = "jdbc:mysql://localhost:3306/electricity?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    // --- Form Components ---
    private JTextField tfMeterNumber;
    private JComboBox<String> cbBillMonth; 
    private JTextField tfAmountReceived;   
    private JLabel lblNameValue, lblBillAmountValue, lblChangeValue; 
    private JButton btnSearch, btnPay, btnCancel, btnPrintReceipt; 
    
    // --- Data Holders ---
    private Map<String, Double> pendingBills; 
    private String currentMeterNumber = null;
    private double currentBillAmount = 0.0; 
    private String currentCustomerName = "---";
    
    // --- Image Fields ---
    private BufferedImage backgroundImage;
    private BufferedImage blurredImage;
    // UPDATED PATH ONLY:
    private static final String BACKGROUND_IMAGE_PATH = "/ICT414/src/iconn/bg1.jpg"; 

    public CashPayment() {
        setTitle("Admin Console - Cash Payment Processing");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        // --- Load and Blur Image ---
        loadAndBlurImage();
        
        // 1. Full-Screen Background Panel with Image
        JPanel backgroundPanel = createBackgroundPanel();
        backgroundPanel.setLayout(new GridBagLayout()); 
        
        // 2. Form Panel Creation
        JPanel formPanel = createFormPanel();
        
        // 3. Add formPanel to the custom backgroundPanel
        backgroundPanel.add(formPanel); 
        
        // 4. Set the custom background panel as the main content pane
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(backgroundPanel, BorderLayout.CENTER);
        
        setPaymentControlsEnabled(false);
        
        setVisible(true);
    }
    
    // ==================================================================
    // IMAGE LOADING & BLURRING HELPERS
    // ==================================================================
    
    private void loadAndBlurImage() {
         try {
            java.net.URL imgURL = getClass().getResource(BACKGROUND_IMAGE_PATH);
            if (imgURL != null) {
                backgroundImage = ImageIO.read(imgURL);
            } else {
                // Fallback for running outside IDE/without proper resource loading
                backgroundImage = ImageIO.read(new java.io.File(BACKGROUND_IMAGE_PATH));
            }
            
            if (backgroundImage != null) {
                blurredImage = applyGaussianBlur(backgroundImage, 15); // Blur radius 15
            }
        } catch (Exception e) {
            System.err.println("Error loading or blurring background image. Using solid color background. Details: " + e.getMessage());
        }
    }
    
    /**
     * Custom JPanel that draws the blurred image as its background.
     */
    private JPanel createBackgroundPanel() {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (blurredImage != null) {
                    // Scale the blurred image to fill the panel
                    g.drawImage(blurredImage, 0, 0, getWidth(), getHeight(), this);
                } else {
                    // Fallback if image not loaded
                    g.setColor(PRIMARY_DARK);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
                
                // Add a dark overlay for better form readability
                g.setColor(WEB_BACKGROUND_OVERLAY);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
    }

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
    
    // ==================================================================
    // UI LAYOUT AND STYLING 
    // ==================================================================

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new BorderLayout(0, 20));
        formPanel.setPreferredSize(new Dimension(650, 550)); 
        formPanel.setBackground(PRIMARY_DARK);
        formPanel.setBorder(
            BorderFactory.createCompoundBorder(
                new LineBorder(ACCENT_GOLD, 3, true), 
                new EmptyBorder(25, 35, 25, 35)
            )
        );

        // --- Header ---
        JLabel lblHeader = new JLabel("Process Cash Payment", JLabel.CENTER);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblHeader.setForeground(ACCENT_GOLD);
        formPanel.add(lblHeader, BorderLayout.NORTH);

        // --- Inner Form Panel (Center) ---
        JPanel innerFormPanel = new JPanel(new GridBagLayout());
        innerFormPanel.setBackground(PRIMARY_DARK);
        innerFormPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        int row = 0;

        // 1. Meter Number (Search Input)
        tfMeterNumber = createTextField(true);
        addSearchComponent(innerFormPanel, gbc, row++);

        // Add Separator
        gbc.gridx = 0; gbc.gridy = row++; gbc.gridwidth = 2;
        innerFormPanel.add(createSeparator(), gbc);
        
        // 2. Customer Name (Display)
        lblNameValue = createDisplayLabel();
        addLabelAndComponent("Customer Name:", lblNameValue, innerFormPanel, gbc, row++);

        // 3. Billing Month (Selection - ComboBox)
        cbBillMonth = createComboBox();
        cbBillMonth.addActionListener(e -> updateBillAmountDisplay());
        cbBillMonth.setEnabled(false);
        addLabelAndComponent("Select Bill Month:", cbBillMonth, innerFormPanel, gbc, row++);

        // 4. Bill Amount (Display - Highlighted)
        lblBillAmountValue = createDisplayLabel();
        lblBillAmountValue.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblBillAmountValue.setForeground(ACCENT_GOLD.brighter());
        lblBillAmountValue.setOpaque(true);
        lblBillAmountValue.setBackground(new Color(50, 50, 50)); 
        addLabelAndComponent("Amount Due (Rs.):", lblBillAmountValue, innerFormPanel, gbc, row++);
        
        // 5. Amount Received (Input)
        tfAmountReceived = createTextField(true);
        tfAmountReceived.addActionListener(e -> calculateChange()); 
        tfAmountReceived.setPreferredSize(new Dimension(250, 35));
        addLabelAndComponent("Amount Received:", tfAmountReceived, innerFormPanel, gbc, row++);
        
        // 6. Change/Balance (Display)
        lblChangeValue = createDisplayLabel();
        lblChangeValue.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblChangeValue.setForeground(new Color(102, 255, 102)); 
        lblChangeValue.setOpaque(true);
        lblChangeValue.setBackground(new Color(50, 50, 50)); 
        addLabelAndComponent("Change/Balance (Rs.):", lblChangeValue, innerFormPanel, gbc, row++);


        formPanel.add(innerFormPanel, BorderLayout.CENTER);
        
        // --- Button Panel (Footer) ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10)); 
        buttonPanel.setBackground(PRIMARY_DARK);

        btnPay = createStyledButton("Record Payment");
        btnPrintReceipt = createStyledButton("Print Receipt");
        btnCancel = createStyledButton("Cancel/Back");

        btnPay.addActionListener(this);
        btnPrintReceipt.addActionListener(this);
        btnCancel.addActionListener(this);

        buttonPanel.add(btnPay);
        buttonPanel.add(btnPrintReceipt);
        buttonPanel.add(btnCancel);

        formPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        return formPanel;
    }
    
    // Helper Method to combine Search field and button
    private void addSearchComponent(JPanel panel, GridBagConstraints gbc, int row) {
        JLabel lblMeterNumber = createStyledLabel("Meter Number:");
        
        JPanel searchContainer = new JPanel(new BorderLayout(10, 0));
        searchContainer.setBackground(PRIMARY_DARK);
        searchContainer.add(tfMeterNumber, BorderLayout.CENTER);

        btnSearch = createStyledButton("Search Bills");
        btnSearch.setPreferredSize(new Dimension(120, 35)); // Consistent height
        btnSearch.addActionListener(this);
        searchContainer.add(btnSearch, BorderLayout.EAST);
        
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.4;
        panel.add(lblMeterNumber, gbc);
        
        gbc.gridx = 1; gbc.gridy = row; gbc.weightx = 0.6;
        panel.add(searchContainer, gbc);
    }
    
    private JComboBox<String> createComboBox() {
        JComboBox<String> cb = new JComboBox<>();
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        cb.setBackground(FIELD_BACKGROUND);
        cb.setForeground(SECONDARY_ACCENT);
        cb.setBorder(new LineBorder(ACCENT_GOLD.darker(), 2, true)); 
        cb.setPreferredSize(new Dimension(250, 35));
        return cb;
    }

    private JLabel createStyledLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl.setForeground(SECONDARY_ACCENT);
        return lbl;
    }

    private JTextField createTextField(boolean isEditable) {
        JTextField tf = new JTextField(20);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        tf.setBackground(FIELD_BACKGROUND);
        tf.setForeground(SECONDARY_ACCENT);
        tf.setCaretColor(ACCENT_GOLD);
        tf.setEditable(isEditable);
        tf.setBorder(new LineBorder(ACCENT_GOLD.darker(), 2, true)); 
        tf.setPreferredSize(new Dimension(250, 30));
        return tf;
    }

    private JLabel createDisplayLabel() {
        JLabel lbl = new JLabel("---"); 
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lbl.setForeground(DISPLAY_VALUE_COLOR);
        lbl.setBackground(DISPLAY_BG_COLOR); 
        lbl.setOpaque(true); 
        lbl.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 5));
        lbl.setPreferredSize(new Dimension(250, 35)); 
        return lbl;
    }

    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14)); 
        btn.setForeground(PRIMARY_DARK); 
        btn.setBackground(ACCENT_GOLD); 
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(160, 40)); 
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (btn.isEnabled()) {
                    btn.setBackground(ACCENT_GOLD.darker()); 
                    btn.setForeground(SECONDARY_ACCENT); 
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (btn.isEnabled()) {
                    btn.setBackground(ACCENT_GOLD); 
                    btn.setForeground(PRIMARY_DARK);
                }
            }
        });
        
        return btn;
    }
    
    private JSeparator createSeparator() {
        JSeparator sep = new JSeparator(SwingConstants.HORIZONTAL);
        sep.setForeground(ACCENT_GOLD.darker());
        sep.setBackground(PRIMARY_DARK);
        return sep;
    }

    private void addLabelAndComponent(String labelText, JComponent component, JPanel panel, GridBagConstraints gbc, int row) {
        JLabel lbl = createStyledLabel(labelText);

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.4;
        gbc.anchor = GridBagConstraints.WEST; 
        panel.add(lbl, gbc);

        gbc.gridx = 1; gbc.gridy = row; gbc.weightx = 0.6;
        gbc.anchor = GridBagConstraints.CENTER;
        
        panel.add(component, gbc);
    }
    
    // ==================================================================
    // FUNCTIONAL METHODS
    // ==================================================================

    private void resetAndDisableFields() {
        lblNameValue.setText("---");
        lblBillAmountValue.setText("---");
        lblChangeValue.setText("---");
        tfAmountReceived.setText("");
        
        cbBillMonth.removeAllItems();
        cbBillMonth.setEnabled(false);
        
        setPaymentControlsEnabled(false);
        currentMeterNumber = null;
        pendingBills = null;
        currentBillAmount = 0.0;
        currentCustomerName = "---";
    }
    
    private void setPaymentControlsEnabled(boolean enabled) {
        boolean payReady = enabled && (cbBillMonth.getSelectedIndex() > 0) && currentBillAmount > 0;
        
        // Payment and Print buttons are enabled if a valid bill is selected AND sufficient cash is received
        // Note: The 'sufficient cash' check is done in calculateChange() and reflected by btnPay.setEnabled.
        btnPay.setEnabled(payReady);
        btnPrintReceipt.setEnabled(payReady); 
        
        // Input field for cash received is enabled with the payment controls
        tfAmountReceived.setEditable(enabled);
        
        // Search controls are disabled when ready to pay
        tfMeterNumber.setEditable(!enabled); 
        btnSearch.setEnabled(!enabled);
        
        // Visual updates
        tfAmountReceived.setBackground(enabled ? FIELD_BACKGROUND : DISABLED_BG_COLOR);
        tfMeterNumber.setBackground(enabled ? DISABLED_BG_COLOR : FIELD_BACKGROUND); 
    }
    
    /**
     * Updates the bill amount display and sets the currentBillAmount when a month is selected.
     */
    private void updateBillAmountDisplay() {
        String selectedMonth = (String) cbBillMonth.getSelectedItem();
        
        if (selectedMonth != null && !selectedMonth.equals("-- Select Month --") && pendingBills != null) {
            Double amount = pendingBills.get(selectedMonth);
            if (amount != null) {
                currentBillAmount = amount;
                lblBillAmountValue.setText(String.format("Rs. %.2f", currentBillAmount));
                setPaymentControlsEnabled(true);
                calculateChange(); // Recalculate change if Amount Received is already entered
                return;
            }
        }
        
        // Reset if no valid month is selected
        lblBillAmountValue.setText("---");
        currentBillAmount = 0.0;
        setPaymentControlsEnabled(false); 
        calculateChange();
    }
    
    /**
     * Calculates and displays the change due based on Amount Received and Amount Due.
     */
    private void calculateChange() {
        if (currentBillAmount <= 0) {
            lblChangeValue.setText("---");
            return;
        }
        
        double received;
        try {
            received = Double.parseDouble(tfAmountReceived.getText().trim());
        } catch (NumberFormatException ex) {
            lblChangeValue.setText("---");
            btnPay.setEnabled(false);
            return;
        }
        
        double change = received - currentBillAmount;
        lblChangeValue.setText(String.format("Rs. %.2f", change));
        
        // Update pay button state and color based on balance/change
        if (change >= 0) {
            lblChangeValue.setForeground(new Color(102, 255, 102)); // Green for change
            btnPay.setEnabled(true);
        } else {
            lblChangeValue.setForeground(new Color(255, 102, 102)); // Red for remaining balance
            btnPay.setEnabled(false); // Disable payment if change is negative (insufficient funds)
        }
        
        // Ensure buttons are enabled if selection is valid, regardless of cash received (payment is disabled if short)
        boolean payReady = (cbBillMonth.getSelectedIndex() > 0) && currentBillAmount > 0;
        btnPrintReceipt.setEnabled(payReady); 
    }
    
    /**
     * Generates a simple receipt display in a new window.
     */
    private void generateReceipt() {
        String selectedMonth = (String) cbBillMonth.getSelectedItem();
        
        if (currentBillAmount <= 0 || selectedMonth == null || selectedMonth.equals("-- Select Month --")) {
            JOptionPane.showMessageDialog(this, "No valid bill selected to print a receipt.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String receivedText = tfAmountReceived.getText().trim();
        double receivedAmount = 0.0;
        try {
            receivedAmount = Double.parseDouble(receivedText);
        } catch (NumberFormatException e) {
            // If the user hasn't entered cash, use the exact bill amount for the receipt (assuming payment logic passed)
            receivedAmount = currentBillAmount; 
        }
        
        double change = receivedAmount - currentBillAmount;
        
        String receipt = String.format(
            "=========================================\n" +
            "      ELECTRICITY BILLING SYSTEM (CASH)  \n" +
            "=========================================\n" +
            "Payment Date: %s\n" +
            "Meter No: %s\n" +
            "Customer: %s\n" +
            "-----------------------------------------\n" +
            "Bill Month: %s\n" +
            "Amount Due:   Rs. %.2f\n" +
            "Amount Paid:  Rs. %.2f\n" +
            "-----------------------------------------\n" +
            "Change Due:   Rs. %.2f\n" +
            "=========================================\n" +
            "THANK YOU FOR YOUR PAYMENT\n" +
            "=========================================",
            LocalDate.now(),
            currentMeterNumber,
            currentCustomerName,
            selectedMonth,
            currentBillAmount,
            currentBillAmount, // Record the actual amount of the bill
            change // Record the change calculated
        );

        JTextArea receiptArea = new JTextArea(receipt);
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        receiptArea.setEditable(false);
        
        JOptionPane.showMessageDialog(this, new JScrollPane(receiptArea), "Payment Receipt", JOptionPane.PLAIN_MESSAGE);
    }
    
    // ==================================================================
    // DATABASE LOGIC 
    // ==================================================================
    
    private void searchBill() {
        String meterNumber = tfMeterNumber.getText().trim();
        
        if (meterNumber.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Meter Number to search.", "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        resetAndDisableFields();
        currentMeterNumber = meterNumber;
        pendingBills = new HashMap<>();
        
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            
            // Query 1: Get Name (Using 'customer_details' table structure implied by CreditCardPayment)
            String getNameSql = "SELECT name FROM customer_details WHERE meter_no = ?";
            ps = conn.prepareStatement(getNameSql);
            ps.setString(1, meterNumber);
            rs = ps.executeQuery();
            
            if (rs.next()) {
                currentCustomerName = rs.getString("name");
                lblNameValue.setText(currentCustomerName);
            } else {
                JOptionPane.showMessageDialog(this, "Customer not found for Meter Number: " + meterNumber, "Data Error", JOptionPane.ERROR_MESSAGE);
                resetAndDisableFields();
                return;
            }
            rs.close();
            ps.close();
            
            // Query 2: Get all unpaid bills (Using 'bill_month' and 'total_amount' columns from CreditCardPayment)
            String getBillSql = "SELECT bill_month, total_amount FROM bill WHERE meter_no = ? AND status = 'Not Paid' ORDER BY bill_month ASC";
            ps = conn.prepareStatement(getBillSql);
            ps.setString(1, meterNumber);
            rs = ps.executeQuery();

            cbBillMonth.addItem("-- Select Month --");
            int billCount = 0;

            while (rs.next()) {
                String billMonth = rs.getString("bill_month");
                double totalAmount = rs.getDouble("total_amount");
                
                pendingBills.put(billMonth, totalAmount);
                cbBillMonth.addItem(billMonth);
                billCount++;
            }

            if (billCount > 0) {
                JOptionPane.showMessageDialog(this, billCount + " pending bill(s) found. Please select a month to pay.", "Bills Loaded", JOptionPane.INFORMATION_MESSAGE);
                cbBillMonth.setEnabled(true);
            } else {
                JOptionPane.showMessageDialog(this, "No unpaid bills found for Meter Number: " + meterNumber, "No Bill", JOptionPane.WARNING_MESSAGE);
                resetAndDisableFields();
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error during bill search: " + ex.getMessage(), "DB Failed", JOptionPane.ERROR_MESSAGE);
            resetAndDisableFields();
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException e) { /* ignore */ }
            try { if (ps != null) ps.close(); } catch (SQLException e) { /* ignore */ }
            try { if (conn != null) conn.close(); } catch (SQLException e) { /* ignore */ }
        }
    }
    
    private void recordCashPayment() {
        String selectedMonth = (String) cbBillMonth.getSelectedItem();
        
        if (selectedMonth == null || selectedMonth.equals("-- Select Month --") || currentBillAmount <= 0) {
            JOptionPane.showMessageDialog(this, "Please select a valid bill month and ensure the amount is correct.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        double received = 0.0;
        try {
            received = Double.parseDouble(tfAmountReceived.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid numeric amount received.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (received < currentBillAmount) {
            JOptionPane.showMessageDialog(this, "Amount received (Rs. " + received + ") is less than the amount due (Rs. " + currentBillAmount + "). Payment cannot be processed.", "Insufficient Funds", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, 
            "Confirm recording CASH payment of Rs. " + String.format("%.2f", currentBillAmount) + " for meter " + currentMeterNumber + " (" + selectedMonth + ")?", 
            "Confirm Payment", JOptionPane.YES_NO_OPTION);
            
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        
        Connection conn = null;
        PreparedStatement psUpdateBill = null;
        PreparedStatement psInsertPayment = null;
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            conn.setAutoCommit(false); 
            
            // 1. Update the bill table status
            String updateBillSql = "UPDATE bill SET status = 'Paid' WHERE meter_no = ? AND bill_month = ? AND status = 'Not Paid'";
            psUpdateBill = conn.prepareStatement(updateBillSql);
            psUpdateBill.setString(1, currentMeterNumber);
            psUpdateBill.setString(2, selectedMonth);
            
            int rowsAffected = psUpdateBill.executeUpdate();
            
            if (rowsAffected == 0) {
                 throw new SQLException("Bill status update failed or bill was already paid.");
            }
            
            // 2. Insert a record into payment_history table
            // NOTE: Using 'bill_month' for month field consistency
            String insertPaymentSql = "INSERT INTO payment_history (meter_no, bill_month, amount_paid, payment_method, payment_date) VALUES (?, ?, ?, 'Cash', ?)";
            psInsertPayment = conn.prepareStatement(insertPaymentSql);
            
            psInsertPayment.setString(1, currentMeterNumber);
            psInsertPayment.setString(2, selectedMonth);
            psInsertPayment.setDouble(3, currentBillAmount); // Record the amount of the bill paid
            psInsertPayment.setDate(4, Date.valueOf(LocalDate.now())); 
            
            psInsertPayment.executeUpdate();
            
            conn.commit(); 
            
            JOptionPane.showMessageDialog(this, "Cash payment processed and recorded successfully. Change due: " + lblChangeValue.getText(), "Success", JOptionPane.INFORMATION_MESSAGE);
            
            // Offer to print receipt immediately after success
            int printOption = JOptionPane.showConfirmDialog(this, "Payment successful. Would you like to print the receipt now?", "Print Receipt", JOptionPane.YES_NO_OPTION);
            if (printOption == JOptionPane.YES_OPTION) {
                generateReceipt();
            }
            
            tfMeterNumber.setText("");
            resetAndDisableFields();

        } catch (Exception ex) {
            try { if (conn != null) conn.rollback(); } catch (SQLException rollbackEx) { /* ignore */ }
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Payment processing failed: " + ex.getMessage() + ". Transaction rolled back.", "DB Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            try { if (psUpdateBill != null) psUpdateBill.close(); } catch (SQLException e) { /* ignore */ }
            try { if (psInsertPayment != null) psInsertPayment.close(); } catch (SQLException e) { /* ignore */ }
            try { if (conn != null) conn.close(); } catch (SQLException e) { /* ignore */ }
        }
    }

    // ==================================================================
    // ACTION HANDLING
    // ==================================================================

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnSearch) {
            searchBill();
        } else if (e.getSource() == btnPay) {
            recordCashPayment();
        } else if (e.getSource() == btnPrintReceipt) {
            generateReceipt();
        } else if (e.getSource() == btnCancel) {
            dispose();
            try {
                Class.forName("Electricity_Billing_System.Adminhp").getDeclaredConstructor().newInstance();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: Could not open Admin Home Page.", "Navigation Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
             // Fallback to default L&F
        }
        SwingUtilities.invokeLater(() -> new CashPayment());
    }
}