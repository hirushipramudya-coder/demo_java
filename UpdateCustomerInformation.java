package Electricity_Billing_System;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.image.BufferedImageOp;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;

public class UpdateCustomerInformation extends JFrame implements ActionListener {

    // --- Color Palette (Matching the rest of the project) ---
    private static final Color PRIMARY_DARK = new Color(25, 25, 25);
    private static final Color ACCENT_GOLD = new Color(255, 193, 7);
    private static final Color SECONDARY_ACCENT = new Color(255, 255, 255);
    private static final Color FIELD_BACKGROUND = new Color(60, 60, 60);
    private static final Color DISPLAY_VALUE_COLOR = new Color(255, 255, 255); // White for displayed values
    private static final Color DISPLAY_BG_COLOR = new Color(35, 35, 35);        // Slightly lighter dark for display area
    private static final Color WEB_BACKGROUND_OVERLAY = new Color(0, 0, 0, 150); // Dark overlay for readability
    
    // --- Constants for Centered Panel Size ---
    private static final int PANEL_WIDTH = 750;
    private static final int PANEL_HEIGHT = 650;

    // --- Database Constants (Must Match Your Setup) ---
    private static final String DB_URL = "jdbc:mysql://localhost:3306/electricity?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    // --- Form Components ---
    private JLabel lblMeterNumberValue, lblNameValue, lblUsernameValue; 
    private JTextField tfEmail, tfPhone; 
    private JComboBox<String> cbProvince;
    private JTextArea taAddress;
    
    private JButton btnUpdate, btnCancel;
    
    // --- Data Holder ---
    private String loggedInUsername; 
    
    // --- Image for Background ---
    private BufferedImage backgroundImage;
    private BufferedImage blurredImage;
    // Corrected Path for classpath loading
    private static final String BACKGROUND_IMAGE_PATH = "/iconn/Electricity-Lines-Generic.jpg"; 

    // Sri Lankan Provinces for the drop-down list
    private static final String[] PROVINCES = {
        "Central", "Eastern", "North Central", "North Western",
        "Northern", "Sabaragamuwa", "Southern", "Uva", "Western"
    };

    /**
     * Constructor accepts the logged-in username to fetch specific details.
     */
    public UpdateCustomerInformation(String username) {
        this.loggedInUsername = username;
        setTitle("Electricity Billing System - Update Customer Information");
        
        // Set to full screen/maximized
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        // Use BorderLayout for the main content pane
        getContentPane().setLayout(new BorderLayout());

        // --- Load and Blur Image ---
        loadAndBlurImage();
        
        // 1. Full-Screen Background Panel with Image
        JPanel backgroundPanel = createBackgroundPanel();
        backgroundPanel.setLayout(new GridBagLayout()); // Use GridBagLayout to center the form panel
        
        // 2. Centered Form Panel (The "Web Form Box")
        JPanel formPanel = createFormPanel();

        // Add the form panel to the centered background panel
        backgroundPanel.add(formPanel); 
        
        // Add the centered background panel to the frame's content pane
        getContentPane().add(backgroundPanel, BorderLayout.CENTER);
        
        // Load data immediately upon initialization
        loadCustomerData(); 
        
        setVisible(true);
    }
    
    // ==================================================================
    // BACKGROUND & STYLING IMPLEMENTATION
    // ==================================================================

    private void loadAndBlurImage() {
         try {
            java.io.InputStream imgStream = getClass().getResourceAsStream(BACKGROUND_IMAGE_PATH);
            
            if (imgStream != null) {
                backgroundImage = ImageIO.read(imgStream);
                
                if (backgroundImage != null) {
                    blurredImage = applyGaussianBlur(backgroundImage, 15); // Blur radius 15
                }
            } else {
                System.err.println("Background image not found on classpath: " + BACKGROUND_IMAGE_PATH);
            }
        } catch (Exception e) {
            System.err.println("Error loading or blurring background image: " + e.getMessage());
            e.printStackTrace();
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
                    g.setColor(new Color(30, 30, 30));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
                
                // Add a dark overlay for better text readability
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

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new BorderLayout(0, 15));
        formPanel.setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        formPanel.setBackground(PRIMARY_DARK);
        formPanel.setBorder(
            BorderFactory.createCompoundBorder(
                new LineBorder(ACCENT_GOLD, 3, true), // Gold border
                new EmptyBorder(20, 30, 20, 30) // Padding
            )
        );

        // --- Header ---
        JLabel lblHeader = new JLabel("Update Your Account Details", JLabel.CENTER);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblHeader.setForeground(ACCENT_GOLD);
        formPanel.add(lblHeader, BorderLayout.NORTH);

        // --- Form Panel (Center) ---
        JPanel innerFormPanel = new JPanel(new GridBagLayout());
        innerFormPanel.setBackground(PRIMARY_DARK);
        innerFormPanel.setBorder(new EmptyBorder(20, 30, 20, 30)); // Inner padding

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // --- Fields Setup ---
        int row = 0;

        // 1. Meter Number (Label)
        lblMeterNumberValue = createDisplayLabel();
        addLabelAndComponent("Meter Number:", lblMeterNumberValue, innerFormPanel, gbc, row++);

        // 2. Customer Name (Label)
        lblNameValue = createDisplayLabel();
        addLabelAndComponent("Customer Name:", lblNameValue, innerFormPanel, gbc, row++);
        
        // 3. Username (Label)
        lblUsernameValue = createDisplayLabel();
        lblUsernameValue.setText(loggedInUsername); 
        addLabelAndComponent("Username (Login ID):", lblUsernameValue, innerFormPanel, gbc, row++);

        // 4. Address (Editable Text Area)
        JLabel lblAddress = new JLabel("Address:");
        styleLabel(lblAddress);
        taAddress = new JTextArea(3, 20);
        styleTextArea(taAddress);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.3;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        innerFormPanel.add(lblAddress, gbc);

        gbc.gridx = 1;
        gbc.gridy = row++;
        gbc.weightx = 0.7;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.BOTH; 
        innerFormPanel.add(new JScrollPane(taAddress), gbc);
        gbc.fill = GridBagConstraints.HORIZONTAL; 

        // 5. Province (Editable Drop-down List)
        cbProvince = createProvinceComboBox();
        addLabelAndComponent("Province:", cbProvince, innerFormPanel, gbc, row++);

        // 6. Email (Editable Text Field)
        tfEmail = createTextField(true);
        addLabelAndComponent("Email:", tfEmail, innerFormPanel, gbc, row++);

        // 7. Phone Number (Editable Text Field)
        tfPhone = createTextField(true);
        addLabelAndComponent("Phone Number:", tfPhone, innerFormPanel, gbc, row++);

        formPanel.add(innerFormPanel, BorderLayout.CENTER);
        
        // --- Button Panel (Footer) ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 50, 20));
        buttonPanel.setBackground(PRIMARY_DARK);

        btnUpdate = createStyledButton("Update Details");
        btnCancel = createStyledButton("Cancel/Back");

        btnUpdate.addActionListener(this);
        btnCancel.addActionListener(this);

        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnCancel);

        formPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        return formPanel;
    }
    
    // ==================================================================
    // 1. DATA LOADING LOGIC (UNCHANGED) 
    // ==================================================================

    private void loadCustomerData() {
        Connection conn = null;
        PreparedStatement psUser = null;
        PreparedStatement psCust = null;
        ResultSet rsUser = null;
        ResultSet rsCust = null;
        String meterNumberFromUser = null; 
        String customerName = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            
            // STEP 1: Get Meter Number (meter_number) AND Name from user_table
            String getMeterSql = "SELECT meter_number, name FROM user_table WHERE username = ?";
            psUser = conn.prepareStatement(getMeterSql);
            psUser.setString(1, loggedInUsername);
            rsUser = psUser.executeQuery();
            
            if (rsUser.next()) {
                meterNumberFromUser = rsUser.getString("meter_number");
                customerName = rsUser.getString("name");
                
                // Set the non-editable labels
                lblMeterNumberValue.setText(meterNumberFromUser); 
                lblNameValue.setText(customerName);
            } else {
                JOptionPane.showMessageDialog(this, "User details (Meter/Name) not found in user_table for: " + loggedInUsername, "Data Error", JOptionPane.ERROR_MESSAGE);
                dispose();
                return;
            }
            rsUser.close(); 
            psUser.close(); 
            
            // STEP 2: Load editable details from customer_details using the Meter Number
            String getDetailsSql = "SELECT address, province, email, phone FROM customer_details WHERE meter_no = ?";
            psCust = conn.prepareStatement(getDetailsSql);
            psCust.setString(1, meterNumberFromUser); 
            rsCust = psCust.executeQuery();

            if (rsCust.next()) {
                // Set Editable Fields
                taAddress.setText(rsCust.getString("address"));
                tfEmail.setText(rsCust.getString("email"));
                tfPhone.setText(rsCust.getString("phone"));
                
                // Set the Province ComboBox
                String currentProvince = rsCust.getString("province");
                cbProvince.setSelectedItem(currentProvince);

            } else {
                JOptionPane.showMessageDialog(this, "Customer contact details not found in customer_details for Meter Number: " + meterNumberFromUser, "Data Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error during data load: " + ex.getMessage(), "DB Failed", JOptionPane.ERROR_MESSAGE);
        } finally {
            // Close resources safely
            try { if (rsUser != null) rsUser.close(); } catch (SQLException e) { /* ignore */ }
            try { if (psUser != null) psUser.close(); } catch (SQLException e) { /* ignore */ }
            try { if (rsCust != null) rsCust.close(); } catch (SQLException e) { /* ignore */ }
            try { if (psCust != null) psCust.close(); } catch (SQLException e) { /* ignore */ }
            try { if (conn != null) conn.close(); } catch (SQLException e) { /* ignore */ }
        }
    }
    
    // ==================================================================
    // 2. DATA UPDATE LOGIC (UNCHANGED)
    // ==================================================================

    private void updateCustomerDetails() {
        if (!validateFields()) {
            return;
        }
        
        String meterNumber = lblMeterNumberValue.getText().trim(); 
        String address = taAddress.getText().trim();
        String province = (String) cbProvince.getSelectedItem();
        String email = tfEmail.getText().trim();
        String phone = tfPhone.getText().trim();
        
        // Update customer_details table using 'meter_no' column
        String updateSQL = "UPDATE customer_details SET address = ?, province = ?, email = ?, phone = ? WHERE meter_no = ?";
        
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            ps = conn.prepareStatement(updateSQL);
            
            ps.setString(1, address);
            ps.setString(2, province);
            ps.setString(3, email);
            ps.setString(4, phone);
            ps.setString(5, meterNumber); // Pass the meter value to the 'meter_no' WHERE clause
            
            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, "Details updated successfully! (Meter No: " + meterNumber + ")", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Update failed. No record found for meter number: " + meterNumber + " in customer_details.", "Update Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error during update: " + ex.getMessage(), "DB Failed", JOptionPane.ERROR_MESSAGE);
        } finally {
            // Close resources
            try { if (ps != null) ps.close(); } catch (SQLException e) { /* ignore */ }
            try { if (conn != null) conn.close(); } catch (SQLException e) { /* ignore */ }
        }
    }

    // ==================================================================
    // 3. VALIDATION LOGIC (UNCHANGED)
    // ==================================================================
    
    private boolean validateFields() {
        String address = taAddress.getText().trim();
        String email = tfEmail.getText().trim();
        String phone = tfPhone.getText().trim();

        if (address.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Address, Email, and Phone cannot be empty.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        String emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$";
        if (!Pattern.compile(emailRegex).matcher(email).matches()) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        String slPhoneRegex = "^(\\+94|0)?(7[0-9]{8})$";
        if (!Pattern.compile(slPhoneRegex).matcher(phone).matches()) {
            JOptionPane.showMessageDialog(this, "Please enter a valid Sri Lankan Phone Number (e.g., 07XXXXXXXX or +947XXXXXXXX).", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

    // ==================================================================
    // 4. UI HELPER METHODS (STYLED)
    // ==================================================================

    private void styleLabel(JLabel lbl) {
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl.setForeground(SECONDARY_ACCENT);
    }

    private JLabel createDisplayLabel() {
        JLabel lbl = new JLabel(" "); 
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lbl.setForeground(DISPLAY_VALUE_COLOR);
        lbl.setBackground(DISPLAY_BG_COLOR); 
        lbl.setOpaque(true); 
        lbl.setBorder(new LineBorder(Color.DARK_GRAY, 1, true));
        lbl.setPreferredSize(new Dimension(250, 30)); // Adjusted width to match text field better
        lbl.setHorizontalAlignment(SwingConstants.LEFT);
        lbl.setVerticalAlignment(SwingConstants.CENTER);
        lbl.setBorder(BorderFactory.createCompoundBorder(
            lbl.getBorder(), 
            BorderFactory.createEmptyBorder(0, 10, 0, 5) // Padding
        ));
        return lbl;
    }


    private void addLabelAndComponent(String labelText, JComponent component, JPanel panel, GridBagConstraints gbc, int row) {
        JLabel lbl = new JLabel(labelText);
        styleLabel(lbl);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.3;
        gbc.anchor = GridBagConstraints.WEST; 
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.weightx = 0.7;
        gbc.anchor = GridBagConstraints.CENTER;
        
        // Ensure editable components have matching preferred size
        if (component instanceof JTextField || component instanceof JComboBox) {
             component.setPreferredSize(new Dimension(250, 30));
        }
        
        panel.add(component, gbc);
    }

    private JTextField createTextField(boolean isEditable) {
        JTextField tf = new JTextField(20);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        tf.setBackground(FIELD_BACKGROUND);
        tf.setForeground(SECONDARY_ACCENT);
        tf.setCaretColor(ACCENT_GOLD);
        tf.setEditable(isEditable);
        tf.setBorder(new LineBorder(ACCENT_GOLD.darker(), 2, true)); // Thicker border for editable fields
        return tf;
    }

    private JComboBox<String> createProvinceComboBox() {
        JComboBox<String> cb = new JComboBox<>(PROVINCES);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        cb.setBackground(FIELD_BACKGROUND);
        cb.setForeground(SECONDARY_ACCENT);
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                c.setBackground(isSelected ? ACCENT_GOLD.darker() : FIELD_BACKGROUND);
                c.setForeground(SECONDARY_ACCENT);
                return c;
            }
        });
        cb.setBorder(new LineBorder(ACCENT_GOLD.darker(), 2, true));
        return cb;
    }

    private void styleTextArea(JTextArea ta) {
        ta.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        ta.setBackground(FIELD_BACKGROUND);
        ta.setForeground(SECONDARY_ACCENT);
        ta.setCaretColor(ACCENT_GOLD);
        ta.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(ACCENT_GOLD.darker(), 2, true),
            new EmptyBorder(5, 5, 5, 5) // Inner padding
        ));
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
    }

    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setForeground(PRIMARY_DARK); // Dark text
        btn.setBackground(ACCENT_GOLD); // Gold background
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(150, 40));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        // Hover effect (matching FogetPassword)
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
    
    // ==================================================================
    // 5. ACTION HANDLING (UNCHANGED LOGIC)
    // ==================================================================

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnCancel) {
            dispose();
            // Re-open Customerhp 
            try {
                // Use reflection for robust navigation, similar to Adminhp call
                Class<?> customerHpClass = Class.forName("Electricity_Billing_System.Customerhp");
                // Assuming Customerhp takes the username in its constructor
                customerHpClass.getDeclaredConstructor(String.class).newInstance(loggedInUsername);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: Could not open Customer Home Page.", "Navigation Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        } else if (e.getSource() == btnUpdate) {
            updateCustomerDetails();
        }
    }

    public static void main(String[] args) {
        // Set a modern look and feel
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
             // Fallback to default L&F
        }
        // Use a dummy username for testing
        SwingUtilities.invokeLater(() -> new UpdateCustomerInformation("testuser123"));
    }
}