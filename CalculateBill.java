package Electricity_Billing_System;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.image.BufferedImage;
import java.awt.image.BufferedImageOp;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import javax.imageio.ImageIO;
import java.sql.*;
import java.util.Vector;

public class CalculateBill extends JFrame implements ActionListener {

    // --- Color Palette (Consistent Theme) ---
    private static final Color PRIMARY_DARK = new Color(25, 25, 25);
    private static final Color ACCENT_GOLD = new Color(255, 193, 7);
    private static final Color SECONDARY_ACCENT = new Color(255, 255, 255);
    private static final Color FIELD_BACKGROUND = new Color(60, 60, 60);

    // --- New Colors for Web-Look Background ---
    private static final Color WEB_BACKGROUND_OVERLAY = new Color(0, 0, 0, 150); // Dark overlay for readability
    private static final Color HOVER_COLOR = ACCENT_GOLD.darker();

    // --- Constants for Centered Panel Size ---
    private static final int PANEL_WIDTH = 650;
    private static final int PANEL_HEIGHT = 550;

    // --- Image for Background ---
    private BufferedImage backgroundImage;
    private BufferedImage blurredImage;
    private static final String BACKGROUND_IMAGE_PATH = "/ICT414/src/iconn/bulb.jpg"; // <--- Ensure this image exists!


    // --- Database Constants ---
    private static final String DB_URL = "jdbc:mysql://localhost:3306/electricity?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    // *** MODIFIED: JComboBox replaced by JTextField ***
    private JTextField tfMeterNo;
    private JComboBox<String> cbMonth;
    private JTextField tfUnitConsumed;
    private JLabel lblNameValue, lblAddressValue;
    private JButton btnSubmit, btnCancel;

    private static final String[] MONTHS = {
        "Select Month", "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    };

    public CalculateBill() {
        setTitle("Calculate Customer Bill");
        // Set to full screen/maximized
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Use BorderLayout for the main content pane
        getContentPane().setLayout(new BorderLayout());

        // --- Load and Blur Image ---
        try {
            java.net.URL imgURL = getClass().getResource(BACKGROUND_IMAGE_PATH);
            
            // NOTE: Fallback to file system is kept, but generally resource loading should use getClass().getResourceAsStream()
            if (imgURL != null) {
                backgroundImage = ImageIO.read(imgURL);
            } else {
                 // Fallback to file system if resource fails (useful during testing)
                 backgroundImage = ImageIO.read(new java.io.File(BACKGROUND_IMAGE_PATH)); 
            }

            if (backgroundImage != null) {
                blurredImage = applyGaussianBlur(backgroundImage, 15); // Blur radius 15
            }
        } catch (Exception e) {
            System.err.println("Error loading or blurring background image: " + e.getMessage());
        }

        // 1. Full-Screen Background Panel with Image
        JPanel backgroundPanel = new JPanel() {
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

                // Add a dark overlay for better text readability
                g.setColor(WEB_BACKGROUND_OVERLAY);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        backgroundPanel.setLayout(new GridBagLayout()); // Use GridBagLayout to center the form panel

        // 2. Centered Main Panel (The "Web Form Box")
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        mainPanel.setBackground(PRIMARY_DARK); // Dark background for the form box
        mainPanel.setBorder(
            BorderFactory.createCompoundBorder(
                new LineBorder(ACCENT_GOLD, 3, true), // Gold border
                new EmptyBorder(10, 10, 10, 10) // Padding
            )
        );


        // --- Header (Inside Main Panel) ---
        JLabel lblHeader = new JLabel("Calculate Electricity Bill", JLabel.CENTER);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblHeader.setForeground(ACCENT_GOLD);
        lblHeader.setBorder(new EmptyBorder(15, 0, 15, 0));
        mainPanel.add(lblHeader, BorderLayout.NORTH);

        // --- Form Panel (Center) ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(PRIMARY_DARK);
        formPanel.setBorder(new EmptyBorder(20, 50, 20, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        // 1. Meter Number Text Field (Replaced Dropdown)
        tfMeterNo = createTextField(20);
        
        // Add action listener to search when ENTER is pressed
        tfMeterNo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                autoFillCustomerDetails(tfMeterNo.getText().trim());
            }
        });

        addLabelAndComponent("Enter Meter Number:", tfMeterNo, formPanel, gbc, row++);

        // --- Customer Details Box ---
        JPanel infoPanel = new JPanel(new GridLayout(2, 2, 0, 5));
        infoPanel.setBackground(PRIMARY_DARK.darker());
        infoPanel.setBorder(BorderFactory.createTitledBorder(
            new LineBorder(ACCENT_GOLD, 1),
            "Customer Details",
            0, 0,
            new Font("Segoe UI", Font.BOLD, 14),
            ACCENT_GOLD
        ));
        infoPanel.setPreferredSize(new Dimension(300, 70));
        infoPanel.add(createLabel("Name:"));
        lblNameValue = createInfoLabel("N/A"); // Initialize with N/A
        infoPanel.add(lblNameValue);

        infoPanel.add(createLabel("Address:"));
        lblAddressValue = createInfoLabel("N/A"); // Initialize with N/A
        infoPanel.add(lblAddressValue);
        
        // Add the info panel to the main form
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2; // Span across both columns
        gbc.fill = GridBagConstraints.BOTH;
        formPanel.add(infoPanel, gbc);
        gbc.gridwidth = 1; // Reset grid width
        gbc.fill = GridBagConstraints.HORIZONTAL;


        // 2. Month Dropdown (Kept)
        cbMonth = createComboBox(new Vector<>(java.util.Arrays.asList(MONTHS)));
        addLabelAndComponent("Billing Month:", cbMonth, formPanel, gbc, row++);

        // 3. Unit Consumed Text Box (Kept)
        tfUnitConsumed = createTextField(20);
        addLabelAndComponent("Units Consumed (kWh):", tfUnitConsumed, formPanel, gbc, row++);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // --- Button Panel (Footer) ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 20));
        buttonPanel.setBackground(PRIMARY_DARK);

        btnSubmit = createStyledButton("Submit Bill");
        btnCancel = createStyledButton("Cancel");

        btnSubmit.addActionListener(this);
        btnCancel.addActionListener(this);

        buttonPanel.add(btnSubmit);
        buttonPanel.add(btnCancel);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Add the centered form panel to the background panel
        backgroundPanel.add(mainPanel); 
        
        // Add the centered background panel to the frame's content pane
        getContentPane().add(backgroundPanel, BorderLayout.CENTER);

        setVisible(true);
    }
    
    // --- Gaussian Blur Method (No Change) ---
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

    // --- UI Helper Methods ---
    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl.setForeground(SECONDARY_ACCENT);
        return lbl;
    }

    private JLabel createInfoLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 16)); // Increased font size for clarity
        lbl.setForeground(ACCENT_GOLD); // Highlight the filled value
        return lbl;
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

    // *** MODIFIED: createTextField now takes a column count, and has custom styling ***
    private JTextField createTextField(int columns) {
        JTextField tf = new JTextField(columns);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        tf.setBackground(FIELD_BACKGROUND);
        tf.setForeground(SECONDARY_ACCENT);
        tf.setCaretColor(ACCENT_GOLD);
        tf.setBorder(new LineBorder(ACCENT_GOLD.darker(), 1, true));
        tf.setPreferredSize(new Dimension(250, 30)); // Set preferred size for consistency
        return tf;
    }

    private JComboBox<String> createComboBox(Vector<String> items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        cb.setBackground(FIELD_BACKGROUND);
        cb.setForeground(SECONDARY_ACCENT);
        cb.setBorder(new LineBorder(ACCENT_GOLD.darker(), 1, true));
        
        // Custom Renderer for dark theme readability
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

                // Ensure list items are styled for the dark theme
                if (isSelected) {
                    setBackground(ACCENT_GOLD.darker().darker());
                    setForeground(SECONDARY_ACCENT);
                } else {
                    setBackground(FIELD_BACKGROUND);
                    setForeground(SECONDARY_ACCENT);
                }
                return this;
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
        btn.setPreferredSize(new Dimension(150, 35));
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
    
    // --- Database/Logic Methods ---

    // *** REMOVED: populateMeterNumbers() is no longer needed ***
    // *** REMOVED: MeterSelectionListener is no longer needed ***

    private void autoFillCustomerDetails(String meterNo) {
        // Trim meterNo input and check if it's empty
        meterNo = meterNo.trim();
        if (meterNo.isEmpty()) {
            lblNameValue.setText("N/A");
            lblAddressValue.setText("N/A");
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
                String sql = "SELECT name, address, province FROM customer_details WHERE meter_no = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, meterNo);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            String fullAddress = rs.getString("address") + ", " + rs.getString("province");
                            lblNameValue.setText(rs.getString("name"));
                            lblAddressValue.setText(fullAddress);
                        } else {
                            lblNameValue.setText("Meter No. Not Found");
                            lblAddressValue.setText("Please check the input.");
                        }
                    }
                }
            }
        } catch (Exception ex) {
            lblNameValue.setText("DB Error");
            lblAddressValue.setText("DB Error");
        }
    }

    private boolean validateBill() {
        // *** MODIFIED: Read meterNo from JTextField ***
        String meterNo = tfMeterNo.getText().trim(); 
        String month = (String) cbMonth.getSelectedItem();
        String units = tfUnitConsumed.getText().trim();

        if (meterNo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Meter Number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (month.equals("Select Month")) {
            JOptionPane.showMessageDialog(this, "Please select a valid Billing Month.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        if (units.isEmpty()) {
             JOptionPane.showMessageDialog(this, "Units Consumed cannot be empty.", "Validation Error", JOptionPane.ERROR_MESSAGE);
             return false;
        }
        
        try {
            int unitValue = Integer.parseInt(units);
            if (unitValue < 0) {
                 JOptionPane.showMessageDialog(this, "Units Consumed must be a positive number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                 return false;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Units Consumed must be a valid whole number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }
    
    /**
     * Calculates the total bill based on the Sri Lankan tiered tariff structure
     * using the data from the 'tax_or_tariff' table.
     */
    private double calculateTotalBill(int units) {
        double totalEnergyCharge = 0.0;
        double finalFixedCharge = 0.0;
        int remainingUnits = units;

        // Default to the lowest fixed charge if 0 units are consumed
        if (units == 0) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
                    // Get the fixed charge for the lowest slab (0-30 units)
                    String sql = "SELECT fixed_charge FROM tax_or_tariff WHERE min_units = 0 AND applicable_for = 'Domestic'";
                    try (PreparedStatement ps = conn.prepareStatement(sql);
                         ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            return rs.getDouble("fixed_charge");
                        }
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                return 0.0; // Fallback
            }
            return 30.00; // Hardcoded fallback fixed charge
        }

        // Tiered calculation for units > 0
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
                // Get all domestic tariffs ordered by min_units
                String sql = "SELECT min_units, max_units, cost_per_unit, fixed_charge FROM tax_or_tariff WHERE applicable_for = 'Domestic' ORDER BY min_units ASC";
                try (PreparedStatement ps = conn.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        int min = rs.getInt("min_units");
                        int max = rs.getInt("max_units");
                        double costPerUnit = rs.getDouble("cost_per_unit");
                        double fixedCharge = rs.getDouble("fixed_charge");

                        if (units >= min) {
                            // 1. Determine the Fixed Charge (The highest slab reached determines the fixed charge)
                            finalFixedCharge = fixedCharge;

                            // 2. Calculate the Energy Charge (Tiered calculation)
                            // Slab capacity is (max - min) + 1, unless it's the max unit slab (99999)
                            int slabCapacity = (max == 99999) ? remainingUnits : (max - min) + 1;
                            int unitsInSlab = Math.min(remainingUnits, slabCapacity);
                            
                            if (unitsInSlab > 0) {
                                totalEnergyCharge += unitsInSlab * costPerUnit;
                                remainingUnits -= unitsInSlab;
                            }
                        }
                        
                        if (remainingUnits <= 0) break; 
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error in tariff calculation: " + ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
            return -1.0; 
        }

        return totalEnergyCharge + finalFixedCharge;
    }


    private void submitBill() {
        if (!validateBill()) {
            return;
        }

        // *** MODIFIED: Read meterNo from JTextField ***
        String meterNo = tfMeterNo.getText().trim(); 
        String month = (String) cbMonth.getSelectedItem();
        int unitsConsumed;
        try {
            unitsConsumed = Integer.parseInt(tfUnitConsumed.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Units Consumed must be a valid number.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // --- 1. CALCULATE TOTAL BILL ---
        double totalAmount = calculateTotalBill(unitsConsumed);
        if (totalAmount < 0) {
             JOptionPane.showMessageDialog(this, "Error calculating bill amount. Aborting submission.", "Calculation Error", JOptionPane.ERROR_MESSAGE);
             return;
        }
        
        // --- 2. SQL Statement for the NEW 'bill' table ---
        String insertSQL = "INSERT INTO bill (meter_no, bill_month, units_consumed, total_amount, status, created_date) VALUES (?, ?, ?, ?, 'Not Paid', CURDATE())";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
                
                // Check for duplicate bill before inserting
                String checkSQL = "SELECT * FROM bill WHERE meter_no = ? AND bill_month = ?";
                try(PreparedStatement psCheck = conn.prepareStatement(checkSQL)) {
                    psCheck.setString(1, meterNo);
                    psCheck.setString(2, month);
                    if(psCheck.executeQuery().next()){
                        JOptionPane.showMessageDialog(this, "A bill for Meter No. " + meterNo + " for the month of " + month + " already exists.", "Duplicate Bill", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
                
                // Insert the new bill with the calculated total_amount
                try (PreparedStatement ps = conn.prepareStatement(insertSQL)) {
                    ps.setString(1, meterNo);
                    ps.setString(2, month);
                    ps.setInt(3, unitsConsumed);
                    ps.setDouble(4, totalAmount); // Calculated Total Bill
                    ps.executeUpdate();
                }

                // --- SUCCESS MESSAGE ---
                JOptionPane.showMessageDialog(this, 
                    "Customer Bill Updated Successfully!\n" +
                    "Meter: " + meterNo + " | Month: " + month + "\n" +
                    "Units: " + unitsConsumed + " | Total Bill: Rs. " + String.format("%.2f", totalAmount), 
                    "Bill Submission Complete", JOptionPane.INFORMATION_MESSAGE);
                
                // ACTION: Open AdminHP after successful submission
                dispose();
                // Assuming Adminhp has a constructor that launches the frame
                new Adminhp(); 

            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error: Could not save bill data. Details: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }


    /**
     * The corrected action listener to open AdminHP when Cancel is pressed.
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnCancel) {
            
            dispose();
            
            try {
                // Assuming Adminhp constructor takes no arguments and is the correct next window
                new Adminhp(); 
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: Could not open Admin Home Page.", "Navigation Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
            
        } else if (e.getSource() == btnSubmit) {
            submitBill();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(CalculateBill::new);
    }
}