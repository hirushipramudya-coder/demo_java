package Electricity_Billing_System;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.regex.Pattern;
import java.awt.image.BufferedImage;
import java.awt.image.BufferedImageOp;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import javax.imageio.ImageIO;

public class NewCustomer extends JFrame implements ActionListener {

    // --- Color Palette (Matching Admin Dashboard) ---
    private static final Color PRIMARY_DARK = new Color(25, 25, 25);
    private static final Color ACCENT_GOLD = new Color(255, 193, 7);
    private static final Color SECONDARY_ACCENT = new Color(255, 255, 255);
    private static final Color FIELD_BACKGROUND = new Color(60, 60, 60);
    
    // --- New Colors for Web-Look Background ---
    private static final Color WEB_BACKGROUND_OVERLAY = new Color(0, 0, 0, 150); // Dark overlay for readability
    
    // --- Constants for Centered Panel Size (Adjusted for more fields) ---
    private static final int PANEL_WIDTH = 750;
    private static final int PANEL_HEIGHT = 600;

    // Database Constants (Must Match Your Setup)
    private static final String DB_URL = "jdbc:mysql://localhost:3306/electricity?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    // Form Components
    private JTextField tfName, tfMeterNo, tfEmail, tfPhone; 
    private JComboBox<String> cbProvince;
    private JTextArea taAddress;
    private JButton btnNext, btnCancel;

    // --- Image for Background ---
    private BufferedImage backgroundImage;
    private BufferedImage blurredImage;
    private static final String BACKGROUND_IMAGE_PATH = "/ICT414/src/iconn/WhatsApp Image 2025-09-21 at 16.03.07 (1).jpeg"; 


    // Sri Lankan Provinces for the drop-down list
    private static final String[] PROVINCES = {
        "Select Province", // Placeholder
        "Central", "Eastern", "North Central", "North Western",
        "Northern", "Sabaragamuwa", "Southern", "Uva", "Western"
    };

    public NewCustomer() {
        setTitle("New Customer Registration (Sri Lanka)");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        // Use BorderLayout for the main content pane
        getContentPane().setLayout(new BorderLayout());
        
        // --- Load and Blur Image ---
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
                    g.setColor(new Color(30, 30, 30));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
                
                // Add a dark overlay for better text readability
                g.setColor(WEB_BACKGROUND_OVERLAY);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        backgroundPanel.setLayout(new GridBagLayout()); // Use GridBagLayout to center the form panel

        // 2. Centered Form Panel (The "Web Form Box")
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
        JLabel lblHeader = new JLabel("Add New Customer Details", JLabel.CENTER);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblHeader.setForeground(ACCENT_GOLD);
        lblHeader.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        mainPanel.add(lblHeader, BorderLayout.NORTH);

        // --- Form Panel (Center) ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(PRIMARY_DARK);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // --- Labels and Fields Setup ---
        int row = 0;

        // 1. Meter Number
        tfMeterNo = createTextField();
        addLabelAndComponent("Meter Number:", tfMeterNo, formPanel, gbc, row++);

        // 2. Customer Name
        tfName = createTextField();
        addLabelAndComponent("Customer Name:", tfName, formPanel, gbc, row++);

        // 3. Address (Multi-line)
        JLabel lblAddress = new JLabel("Address (Line 1, Line 2...):");
        styleLabel(lblAddress);
        taAddress = new JTextArea(3, 20);
        styleTextArea(taAddress);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.3;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(lblAddress, gbc);

        gbc.gridx = 1;
        gbc.gridy = row++;
        gbc.weightx = 0.7;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.BOTH; // Allow text area to fill
        formPanel.add(new JScrollPane(taAddress), gbc);
        gbc.fill = GridBagConstraints.HORIZONTAL; // Reset fill for other fields

        // 4. Province (Drop-down List)
        cbProvince = createProvinceComboBox();
        addLabelAndComponent("Province:", cbProvince, formPanel, gbc, row++);

        // 5. Email
        tfEmail = createTextField();
        addLabelAndComponent("Email:", tfEmail, formPanel, gbc, row++);

        // 6. Phone Number
        tfPhone = createTextField();
        addLabelAndComponent("Phone Number (7x xxx xxxx):", tfPhone, formPanel, gbc, row++);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // --- Button Panel (Footer) ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 20));
        buttonPanel.setBackground(PRIMARY_DARK);

        btnNext = createStyledButton("Next");
        btnCancel = createStyledButton("Cancel");

        btnNext.addActionListener(this);
        btnCancel.addActionListener(this);

        buttonPanel.add(btnNext);
        buttonPanel.add(btnCancel);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // --- Add the centered form panel to the background panel ---
        backgroundPanel.add(mainPanel); 
        
        // Add the centered background panel to the frame's content pane
        getContentPane().add(backgroundPanel, BorderLayout.CENTER);

        setVisible(true);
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

    // --- Helper Methods ---
    private void styleLabel(JLabel lbl) {
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl.setForeground(SECONDARY_ACCENT);
    }

    private void addLabelAndComponent(String labelText, JComponent component, JPanel panel, GridBagConstraints gbc, int row) {
        JLabel lbl = new JLabel(labelText);
        styleLabel(lbl);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.3;
        gbc.anchor = GridBagConstraints.WEST; // Anchor labels to the left
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.weightx = 0.7;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(component, gbc);
    }

    private JTextField createTextField() {
        JTextField tf = new JTextField(20);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        tf.setBackground(FIELD_BACKGROUND);
        tf.setForeground(SECONDARY_ACCENT);
        tf.setCaretColor(ACCENT_GOLD);
        tf.setBorder(new LineBorder(ACCENT_GOLD.darker(), 1, true));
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
                // Ensure list items are styled for the dark theme
                c.setBackground(isSelected ? ACCENT_GOLD.darker() : FIELD_BACKGROUND);
                c.setForeground(SECONDARY_ACCENT);
                return c;
            }
        });
        cb.setBorder(new LineBorder(ACCENT_GOLD.darker(), 1, true));
        return cb;
    }

    private void styleTextArea(JTextArea ta) {
        ta.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        ta.setBackground(FIELD_BACKGROUND);
        ta.setForeground(SECONDARY_ACCENT);
        ta.setCaretColor(ACCENT_GOLD);
        ta.setBorder(new LineBorder(ACCENT_GOLD.darker(), 1, true));
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
    }

    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setBackground(ACCENT_GOLD);
        btn.setForeground(PRIMARY_DARK);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(120, 35));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // --- Validation Logic (MODIFIED for specific error messages) ---
    private boolean validateFields() {
        String name = tfName.getText().trim();
        String meterNo = tfMeterNo.getText().trim(); 
        String address = taAddress.getText().trim();
        String province = (String) cbProvince.getSelectedItem();
        String email = tfEmail.getText().trim();
        String phone = tfPhone.getText().trim();

        // 1. Check for blank/missing fields (specific error messages)
        if (meterNo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Please fill in the Meter Number field.", "Input Required", JOptionPane.WARNING_MESSAGE);
            tfMeterNo.requestFocus();
            return false;
        }
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Please fill in the Customer Name field.", "Input Required", JOptionPane.WARNING_MESSAGE);
            tfName.requestFocus();
            return false;
        }
        if (address.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Please fill in the Address field.", "Input Required", JOptionPane.WARNING_MESSAGE);
            taAddress.requestFocus();
            return false;
        }
        if (province.equals("Select Province")) {
            JOptionPane.showMessageDialog(this, "⚠️ Please select a Province.", "Input Required", JOptionPane.WARNING_MESSAGE);
            cbProvince.requestFocus();
            return false;
        }
        if (email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Please fill in the Email field.", "Input Required", JOptionPane.WARNING_MESSAGE);
            tfEmail.requestFocus();
            return false;
        }
        if (phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Please fill in the Phone Number field.", "Input Required", JOptionPane.WARNING_MESSAGE);
            tfPhone.requestFocus();
            return false;
        }
        
        // 2. Format Validation
        if (!meterNo.matches("^\\d{10}$")) {
            JOptionPane.showMessageDialog(this, "❌ Meter Number must be exactly 10 digits and contain only numbers.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            tfMeterNo.requestFocus();
            return false;
        }

        // Changed name regex slightly to allow names like "O'Malley" or hyphenated names if needed, but keeping simple
        if (!Pattern.matches("^[A-Za-z]+( [A-Za-z]+)+$", name)) {
            JOptionPane.showMessageDialog(this, "Customer Name must contain a first and last name (e.g., John Doe).", "Validation Error", JOptionPane.ERROR_MESSAGE);
            tfName.requestFocus();
            return false;
        }

        String emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$";
        if (!Pattern.compile(emailRegex).matcher(email).matches()) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address (e.g., user@example.com).", "Validation Error", JOptionPane.ERROR_MESSAGE);
            tfEmail.requestFocus();
            return false;
        }

        // Updated regex to handle 07XXXXXXXX, 7XXXXXXXX or +947XXXXXXXX
        String slPhoneRegex = "^(\\+94|0)?(7[0-9]{8})$";
        if (!Pattern.compile(slPhoneRegex).matcher(phone).matches()) {
            JOptionPane.showMessageDialog(this, "Please enter a valid Sri Lankan Phone Number (e.g., 07XXXXXXXX or +947XXXXXXXX).", "Validation Error", JOptionPane.ERROR_MESSAGE);
            tfPhone.requestFocus();
            return false;
        }

        return true;
    }

    // --- Save Logic (Modified to open MeterInformation on success) ---
    private void saveCustomerDetails() {
        String name = tfName.getText().trim();
        String meterNo = tfMeterNo.getText().trim();
        String address = taAddress.getText().trim();
        String province = (String) cbProvince.getSelectedItem();
        String email = tfEmail.getText().trim();
        String phone = tfPhone.getText().trim();

        // Include `date_created` column in SQL if your database schema requires it. 
        // If the database has a default value for date_created, the simpler SQL below is sufficient.
        String insertSQL = "INSERT INTO customer_details (meter_no, name, address, province, email, phone) VALUES (?, ?, ?, ?, ?, ?)";

        try {
            // Ensure MySQL Driver is loaded
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {

                // 1. Check for Duplicate Meter Number
                String checkSQL = "SELECT * FROM customer_details WHERE meter_no = ?";
                try(PreparedStatement psCheck = conn.prepareStatement(checkSQL)) {
                    psCheck.setString(1, meterNo);
                    if(psCheck.executeQuery().next()){
                        JOptionPane.showMessageDialog(this, "Customer details for Meter No. " + meterNo + " already exist.", "Duplicate Entry", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }

                // 2. Insert New Customer
                try (PreparedStatement ps = conn.prepareStatement(insertSQL)) {
                    ps.setString(1, meterNo);
                    ps.setString(2, name);
                    ps.setString(3, address);
                    ps.setString(4, province);
                    ps.setString(5, email);
                    ps.setString(6, phone);
                    ps.executeUpdate();
                }

                // 3. Success Message and Transition
                JOptionPane.showMessageDialog(this, "Customer Record Saved Successfully! Moving to Meter Setup.", "Success", JOptionPane.INFORMATION_MESSAGE);

                dispose(); // Close the current NewCustomer window

                // OPEN THE NEXT FORM: MeterInformation
                // Assuming MeterInformation has a constructor that accepts the meter number
                new MeterInformation(meterNo); 

            }
        } catch (ClassNotFoundException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "JDBC Driver not found. Please check your MySQL Connector settings.", "Database Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error: Could not save data. Details: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error opening MeterInformation window: " + ex.getMessage(), "Navigation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnCancel) {
            dispose();
            // Assuming Adminhp is the main admin dashboard class
            try {
                new Adminhp().setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: Could not open Admin Home Page.", "Navigation Error", JOptionPane.ERROR_MESSAGE);
            }
            
        } else if (e.getSource() == btnNext) {
            if (validateFields()) {
                saveCustomerDetails();
            }
        }
    }
    

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
             // Fallback to default L&F
        }
        SwingUtilities.invokeLater(NewCustomer::new);
    }
}