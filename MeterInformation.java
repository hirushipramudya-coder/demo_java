package Electricity_Billing_System;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.awt.image.BufferedImage;
import java.awt.image.BufferedImageOp;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import javax.imageio.ImageIO;

public class MeterInformation extends JFrame {

    // --- Color Palette (Matching Admin Dashboard) ---
    private static final Color PRIMARY_DARK = new Color(25, 25, 25);
    private static final Color ACCENT_GOLD = new Color(255, 193, 7);
    private static final Color SECONDARY_ACCENT = new Color(255, 255, 255);
    private static final Color FIELD_BACKGROUND = new Color(60, 60, 60);
    
    // --- New Colors for Web-Look Background ---
    private static final Color WEB_BACKGROUND_OVERLAY = new Color(0, 0, 0, 150); // Dark overlay for readability
    
    // --- Constants for Centered Panel Size ---
    private static final int PANEL_WIDTH = 650;
    private static final int PANEL_HEIGHT = 550;

    // Database Constants (Must Match Your Setup)
    private static final String DB_URL = "jdbc:mysql://localhost:3306/electricity?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    private JTextField tfMeterNumber;

    // Form Components
    private JComboBox<String> cbMeterLocation, cbCategory, cbSupplyType, cbTariffType;

    // Dropdown items
    private static final String[] CATEGORIES = {"Domestic (D)", "Religious (R)", "Government (G)", "Industrial (I)", "Commercial (C)"};
    private static final String[] SUPPLY_TYPES = {"Single Phase (230V)", "Three Phase (400V)"};
    private static final String[] TARIFF_TYPES = {"Residential (R1)", "General Purpose (GP)", "Industrial (I-1)", "Religious (R-1)"};
    private static final String[] LOCATIONS = {"Outside", "Inside"};
    
    private JButton btnSubmit, btnDashboard;

    // --- Image for Background ---
    private BufferedImage backgroundImage;
    private BufferedImage blurredImage;
    private static final String BACKGROUND_IMAGE_PATH = "/ICT414/src/iconn/bg1.jpg"; // <--- Ensure this image exists!


    /**
     * Constructor that receives the meter number from the previous page.
     */
    public MeterInformation(String meterNo) {
        setTitle("Meter Configuration (Sri Lanka)");
        // Set to full screen/maximized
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
                    g.setColor(new Color(30, 30, 30));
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
        JLabel lblHeader = new JLabel("Setup Meter Details (CEB/LECO)", JLabel.CENTER);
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
        int row = 0;

        // 1. Meter Number
        tfMeterNumber = createReadOnlyField(meterNo);
        addLabelAndComponent("Meter Number:", tfMeterNumber, formPanel, gbc, row++);

        // 2. Meter Location
        cbMeterLocation = createComboBox(LOCATIONS);
        addLabelAndComponent("Meter Location:", cbMeterLocation, formPanel, gbc, row++);

        // 3. Category
        cbCategory = createComboBox(CATEGORIES);
        addLabelAndComponent("Usage Category:", cbCategory, formPanel, gbc, row++);

        // 4. Supply Type
        cbSupplyType = createComboBox(SUPPLY_TYPES);
        addLabelAndComponent("Supply Type:", cbSupplyType, formPanel, gbc, row++);

        // 5. Tariff Type
        cbTariffType = createComboBox(TARIFF_TYPES);
        addLabelAndComponent("Tariff Type:", cbTariffType, formPanel, gbc, row++);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // --- Footer Buttons ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 20));
        buttonPanel.setBackground(PRIMARY_DARK);

        btnSubmit = createStyledButton("Submit & Done");
        btnDashboard = createStyledButton("Go to Dashboard"); 

        btnSubmit.addActionListener(e -> handleSubmit());
        btnDashboard.addActionListener(e -> openAdminDashboard()); 

        buttonPanel.add(btnSubmit);
        buttonPanel.add(btnDashboard); 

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

    // --- UI Helper Methods (Unchanged) ---

    private void addLabelAndComponent(String labelText, JComponent component, JPanel panel, GridBagConstraints gbc, int row) {
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl.setForeground(SECONDARY_ACCENT);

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

    private JTextField createTextField() {
        JTextField tf = new JTextField(20);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        tf.setBackground(FIELD_BACKGROUND);
        tf.setForeground(SECONDARY_ACCENT);
        tf.setCaretColor(ACCENT_GOLD);
        tf.setBorder(new LineBorder(ACCENT_GOLD.darker(), 1, true));
        return tf;
    }

    private JTextField createReadOnlyField(String text) {
        JTextField tf = createTextField();
        tf.setText(text);
        tf.setEditable(false);
        tf.setBackground(FIELD_BACKGROUND.brighter());
        tf.setForeground(ACCENT_GOLD);
        return tf;
    }

    private JComboBox<String> createComboBox(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        cb.setBackground(FIELD_BACKGROUND);
        cb.setForeground(SECONDARY_ACCENT);
        cb.setBorder(new LineBorder(ACCENT_GOLD.darker(), 1, true));

        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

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
        btn.setPreferredSize(new Dimension(180, 35)); 
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // --- New Navigation Method ---
    private void openAdminDashboard() {
        dispose();
        new Adminhp();
        try {
           
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error opening Admin Dashboard. Ensure the 'Adminhp' class exists.", "Navigation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- Database Logic (Unchanged) ---
    private void handleSubmit() {
        String meterNo = tfMeterNumber.getText();
        String location = (String) cbMeterLocation.getSelectedItem();
        String category = (String) cbCategory.getSelectedItem();
        String supply = (String) cbSupplyType.getSelectedItem();
        String tariff = (String) cbTariffType.getSelectedItem();

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {

                String sql = "INSERT INTO meter_info (meter_no, meter_location, category, supply_type, tariff_type, billing_days) VALUES (?, ?, ?, ?, ?, ?)";

                // Check for duplicate entry
                String checkSQL = "SELECT * FROM meter_info WHERE meter_no = ?";
                try (PreparedStatement psCheck = conn.prepareStatement(checkSQL)) {
                    psCheck.setString(1, meterNo);
                    if (psCheck.executeQuery().next()) {
                        JOptionPane.showMessageDialog(this, "Meter information for this number already exists. Opening Admin Dashboard.", "Duplicate Entry", JOptionPane.WARNING_MESSAGE);
                        openAdminDashboard();
                        return;
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, meterNo);
                    ps.setString(2, location);
                    ps.setString(3, category);
                    ps.setString(4, supply);
                    ps.setString(5, tariff);
                    ps.setString(6, "30"); // Hardcoding 30 days
                    
                    ps.executeUpdate();
                }

                JOptionPane.showMessageDialog(this,
                    "✅ Meter Configuration Saved Successfully!\n" +
                    "Configuration complete for Meter No: " + meterNo,
                    "Setup Complete", JOptionPane.INFORMATION_MESSAGE);

                openAdminDashboard();

            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "⚠️ Database Error: Could not save meter info. Check database connection and table schema. Details: " + ex.getMessage(),
                "Database Connection Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // Example usage
        SwingUtilities.invokeLater(() -> new MeterInformation("9876543210"));
    }
}