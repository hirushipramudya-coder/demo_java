package Electricity_Billing_System;

import javax.swing.*;
import java.awt.*;
import javax.swing.border.*;
import java.sql.*;
import java.util.regex.Pattern;
import java.awt.image.BufferedImage;
import java.awt.image.BufferedImageOp;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import javax.imageio.ImageIO;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Signup extends JFrame {

    // --- Color Palette (Matching Theme) ---
    private static final Color PRIMARY_DARK = new Color(25, 25, 25);
    private static final Color ACCENT_GOLD = new Color(255, 193, 7);
    private static final Color SECONDARY_ACCENT = new Color(255, 255, 255);
    private static final Color FIELD_BACKGROUND = new Color(60, 60, 60);
    private static final Color HOVER_COLOR = ACCENT_GOLD.darker();
    private static final Color WEB_BACKGROUND_OVERLAY = new Color(0, 0, 0, 150); 

    // --- UPDATED FIELDS: tfMeter replaces cbMeter ---
    private JTextField tfUsername, tfName, tfSecurityQuestion, tfAnswer;
    private JTextField tfMeter;             // New Text Field for meter number input
    private JPasswordField pfPassword;
    private JButton btnCreate, btnBack;
    private JButton btnSearchMeter;          // New Search Button
    private JCheckBox showPassword;

    // Database constants
    private static final String DB_URL = "jdbc:mysql://localhost:3306/electricity?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";
    
    // --- Constants for Centered Panel Size ---
    private static final int PANEL_WIDTH = 550;
    private static final int PANEL_HEIGHT = 550;

    // --- Image for Background ---
    private BufferedImage backgroundImage;
    private BufferedImage blurredImage;
    // NOTE: Update this path if it's incorrect in your environment.
    private static final String BACKGROUND_IMAGE_PATH = "/ICT414/src/iconn/bg1.jpg"; 

    public Signup() {
        setTitle("Electricity Billing System - Customer Signup");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        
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
                blurredImage = applyGaussianBlur(backgroundImage, 15);
            } else {
                System.err.println("Background image not found or could not be loaded: " + BACKGROUND_IMAGE_PATH);
            }
        } catch (Exception e) {
            System.err.println("Error loading or blurring background image: " + e.getMessage());
            e.printStackTrace();
        }

        // 1. Full-Screen Background Panel with Image
        JPanel backgroundPanel = new JPanel() {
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
        backgroundPanel.setLayout(new GridBagLayout());
        
        // 2. Centered Form Panel (The "Web Form Box")
        JPanel formPanel = new JPanel();
        formPanel.setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        formPanel.setLayout(null);
        formPanel.setBackground(PRIMARY_DARK);
        formPanel.setBorder(
            BorderFactory.createCompoundBorder(
                new LineBorder(ACCENT_GOLD, 3, true),
                new EmptyBorder(10, 10, 10, 10)
            )
        );
        
        // Header
        JLabel lblTitle = new JLabel("Customer Account Registration", JLabel.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(ACCENT_GOLD);
        lblTitle.setBounds(50, 20, 450, 35);
        formPanel.add(lblTitle);

        int y_pos = 70; // Starting Y position

        // 1. Meter Number (TEXT FIELD + SEARCH BUTTON)
        JLabel lblMeter = new JLabel("Meter Number:");
        styleLabel(lblMeter, 50, y_pos);
        formPanel.add(lblMeter);

        // Meter Text Field (Replaces ComboBox)
        tfMeter = new JTextField();
        styleTextField(tfMeter, 220, y_pos);
        tfMeter.setBounds(220, y_pos, 245, 30); // Adjusted width for button space
        formPanel.add(tfMeter);

        // Search Button
        btnSearchMeter = createStyledButton("Search", 475, y_pos, 70, 30);
        formPanel.add(btnSearchMeter);
        
        y_pos += 50;
        
        // 2. Name (READ-ONLY)
        JLabel lblName = new JLabel("Name:");
        styleLabel(lblName, 50, y_pos);
        formPanel.add(lblName);

        tfName = new JTextField();
        styleTextField(tfName, 220, y_pos);
        tfName.setEditable(false);
        tfName.setBackground(FIELD_BACKGROUND.brighter()); 
        tfName.setForeground(SECONDARY_ACCENT); // Color will be updated after successful search
        formPanel.add(tfName);
        y_pos += 50;

        // 3. Username
        JLabel lblUsername = new JLabel("Username:");
        styleLabel(lblUsername, 50, y_pos);
        formPanel.add(lblUsername);

        tfUsername = new JTextField();
        styleTextField(tfUsername, 220, y_pos);
        formPanel.add(tfUsername);
        y_pos += 50;

        // 4. Security Question
        JLabel lblSecurityQuestion = new JLabel("Security Question:");
        styleLabel(lblSecurityQuestion, 50, y_pos);
        formPanel.add(lblSecurityQuestion);

        tfSecurityQuestion = new JTextField();
        styleTextField(tfSecurityQuestion, 220, y_pos);
        formPanel.add(tfSecurityQuestion);
        y_pos += 50;

        // 5. Answer
        JLabel lblAnswer = new JLabel("Answer:");
        styleLabel(lblAnswer, 50, y_pos);
        formPanel.add(lblAnswer);

        tfAnswer = new JTextField();
        styleTextField(tfAnswer, 220, y_pos);
        formPanel.add(tfAnswer);
        y_pos += 50;

        // 6. Password
        JLabel lblPassword = new JLabel("Password:");
        styleLabel(lblPassword, 50, y_pos);
        formPanel.add(lblPassword);

        pfPassword = new JPasswordField();
        stylePasswordField(pfPassword, 220, y_pos);
        formPanel.add(pfPassword);
        y_pos += 35;

        // Show password
        showPassword = new JCheckBox("Show Password");
        showPassword.setBounds(220, y_pos, 150, 25);
        showPassword.setBackground(PRIMARY_DARK);
        showPassword.setForeground(SECONDARY_ACCENT);
        showPassword.setFocusPainted(false);
        showPassword.addActionListener(e -> pfPassword.setEchoChar(showPassword.isSelected() ? (char)0 : '•'));
        formPanel.add(showPassword);
        y_pos += 45;

        // Buttons
        btnCreate = createStyledButton("Create", 100, y_pos, 140, 40);
        btnBack = createStyledButton("Back", 280, y_pos, 140, 40);
        formPanel.add(btnCreate);
        formPanel.add(btnBack);

        // --- Listeners ---
        // NEW LISTENER: Triggers search and auto-fill
        btnSearchMeter.addActionListener(e -> searchAndAutoFillName()); 
        
        btnCreate.addActionListener(e -> validateAndSave());
        
        btnBack.addActionListener(e -> {
             try {
                 // Assumes Login class exists and works
                 Class<?> loginClass = Class.forName("Electricity_Billing_System.Login");
                 JFrame loginFrame = (JFrame) loginClass.getDeclaredConstructor().newInstance();
                 loginFrame.setVisible(true);
             } catch (Exception ex) {
                 JOptionPane.showMessageDialog(this, "Error: Could not open Login Page.", "Navigation Error", JOptionPane.ERROR_MESSAGE);
             }
             dispose();
        });

        // Footer
        JLabel lblFooter = new JLabel("© 2025 Electricity Billing System", JLabel.CENTER);
        lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblFooter.setForeground(Color.GRAY);
        lblFooter.setBounds(50, 480, 450, 20);
        formPanel.add(lblFooter);
        
        backgroundPanel.add(formPanel);
        getContentPane().add(backgroundPanel, BorderLayout.CENTER);
        
        // --- Initial State ---
        setFormFieldsEnabled(false); // Disable all fields until meter search is successful
        tfMeter.requestFocus();

        setVisible(true);
    }
    
    // --- HELPER METHOD: Control Form State ---
    private void setFormFieldsEnabled(boolean enabled) {
        tfUsername.setEditable(enabled);
        pfPassword.setEditable(enabled);
        tfSecurityQuestion.setEditable(enabled);
        tfAnswer.setEditable(enabled);
        btnCreate.setEnabled(enabled);
        showPassword.setEnabled(enabled);
        
        // Visual cue for editable fields
        Color bg = enabled ? FIELD_BACKGROUND : FIELD_BACKGROUND.darker();
        tfUsername.setBackground(bg);
        pfPassword.setBackground(bg);
        tfSecurityQuestion.setBackground(bg);
        tfAnswer.setBackground(bg);
    }

    // --- CORE LOGIC: Search Meter and Auto-Fill Name ---
    private void searchAndAutoFillName() {
        String meterNo = tfMeter.getText().trim();
        
        if (meterNo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Meter Number before clicking Search.", "Input Required", JOptionPane.WARNING_MESSAGE);
            tfName.setText("");
            setFormFieldsEnabled(false);
            return;
        }
        
        tfName.setText("Searching...");
        tfName.setForeground(SECONDARY_ACCENT);
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
                
                // 1. Check if account already exists in user_table
                String checkAccountSql = "SELECT meter_number FROM user_table WHERE meter_number = ?";
                try (PreparedStatement ps = conn.prepareStatement(checkAccountSql)) {
                    ps.setString(1, meterNo);
                    if (ps.executeQuery().next()) {
                        JOptionPane.showMessageDialog(this, "🚫 Account Already Exists for Meter No: " + meterNo + ". Please go to Login.", "Duplicate Account", JOptionPane.ERROR_MESSAGE);
                        tfName.setText("Account Exists");
                        tfName.setForeground(Color.RED);
                        setFormFieldsEnabled(false);
                        return;
                    }
                }
                
                // 2. Get the Name from customer_details
                String sql = "SELECT name FROM customer_details WHERE meter_no = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, meterNo);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            tfName.setText(rs.getString("name"));
                            tfName.setForeground(ACCENT_GOLD);
                            
                            // Successful search: Enable the rest of the form fields
                            setFormFieldsEnabled(true);
                            tfUsername.requestFocus();
                            
                        } else {
                            // Meter Number not found in customer_details
                            JOptionPane.showMessageDialog(this, "❌ Meter Number " + meterNo + " not found in the customer database.", "Data Error", JOptionPane.ERROR_MESSAGE);
                            tfName.setText("Not Found");
                            tfName.setForeground(Color.RED);
                            setFormFieldsEnabled(false);
                        }
                    }
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database Error during search: " + ex.getMessage(), "DB Failed", JOptionPane.ERROR_MESSAGE);
            tfName.setText("DB Error");
            tfName.setForeground(Color.RED);
            setFormFieldsEnabled(false);
        }
    }


    // --- Gaussian Blur Method (Unchanged) ---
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

    // --- Styling Helpers (Unchanged) ---
    private void styleLabel(JLabel lbl, int x, int y) {
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lbl.setForeground(SECONDARY_ACCENT);
        lbl.setBounds(x, y, 180, 25);
    }

    private void styleTextField(JTextField field, int x, int y) {
        field.setBounds(x, y, 250, 30);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        field.setForeground(SECONDARY_ACCENT);
        field.setBackground(FIELD_BACKGROUND);
        field.setCaretColor(ACCENT_GOLD);
        field.setBorder(new LineBorder(ACCENT_GOLD.darker(), 2, true));
    }

    private void stylePasswordField(JPasswordField field, int x, int y) {
        field.setBounds(x, y, 250, 30);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        field.setForeground(SECONDARY_ACCENT);
        field.setBackground(FIELD_BACKGROUND);
        field.setCaretColor(ACCENT_GOLD);
        field.setBorder(new LineBorder(ACCENT_GOLD.darker(), 2, true));
        field.setEchoChar('•');
    }

    private JButton createStyledButton(String text, int x, int y, int width, int height) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setForeground(PRIMARY_DARK);
        btn.setBackground(ACCENT_GOLD);
        btn.setFocusPainted(false);
        btn.setBorder(new LineBorder(HOVER_COLOR, 2, true));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBounds(x, y, width, height);

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                btn.setBackground(HOVER_COLOR);
                btn.setForeground(SECONDARY_ACCENT);
            }
            public void mouseExited(MouseEvent evt) {
                btn.setBackground(ACCENT_GOLD);
                btn.setForeground(PRIMARY_DARK);
            }
        });
        return btn;
    }

    // --- Validation and Save Logic (UPDATED) ---
    private void validateAndSave() {
        String meter = tfMeter.getText().trim();
        String username = tfUsername.getText().trim();
        String name = tfName.getText().trim();
        String securityQ = tfSecurityQuestion.getText().trim();
        String answer = tfAnswer.getText().trim();
        String password = new String(pfPassword.getPassword());

        if (meter.isEmpty() || name.isEmpty() || name.equals("Not Found") || name.equals("DB Error")) {
            JOptionPane.showMessageDialog(this, "⚠️ Please enter a Meter Number and click Search to validate customer details first.", "Missing Information", JOptionPane.WARNING_MESSAGE);
            tfMeter.requestFocus();
            return;
        }
        
        // Ensure the form fields are actually enabled (i.e., search was successful)
        if (!btnCreate.isEnabled()) {
             JOptionPane.showMessageDialog(this, "⚠️ Please search and validate the Meter Number first.", "Validation Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (username.isEmpty() || password.isEmpty() || securityQ.isEmpty() || answer.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Please fill out all fields. Every field is required for registration.", "Missing Information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // VALIDATION: Username
        if (!Pattern.matches("^[A-Za-z0-9_]+$", username)) {
            JOptionPane.showMessageDialog(this, "❌ Username must be a single word, alphanumeric, and cannot contain spaces.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Strong Password validation
        String strongPasswordRegex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$";
        if (!Pattern.matches(strongPasswordRegex, password)) {
            JOptionPane.showMessageDialog(this,
                "🔒 Strong Password Required:\n" +
                "Your password must be at least 8 characters and include:\n" +
                "• One uppercase letter\n" +
                "• One lowercase letter\n" +
                "• One digit\n" +
                "• One special character (@#$%^&+=!)",
                "Security Requirement", JOptionPane.ERROR_MESSAGE);
            return;
        }

        saveToDatabase(meter, username, name, securityQ, answer, password);
    }

    // --- Save to Database Logic (Unchanged) ---
    private void saveToDatabase(String meter, String username, String name, String securityQ, String answer, String password) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {

                // Check for duplicate username
                String dupQuery = "SELECT username FROM user_table WHERE username=?";
                try (PreparedStatement ps = conn.prepareStatement(dupQuery)) {
                    ps.setString(1, username);
                    if (ps.executeQuery().next()) {
                        JOptionPane.showMessageDialog(this, "🚫 Account Conflict: The username you entered is already in use.", "Duplicate Entry", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }

                // Insert new user account
                String insertSQL = "INSERT INTO user_table (meter_number, username, name, security_question, answer, password) VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertSQL)) {

                    ps.setString(1, meter);
                    ps.setString(2, username);
                    ps.setString(3, name);
                    ps.setString(4, securityQ);
                    ps.setString(5, answer);
                    ps.setString(6, password);
                    ps.executeUpdate();
                }

                JOptionPane.showMessageDialog(this, "✅ Success! Your customer account has been created. You can now log in.", "Account Created", JOptionPane.INFORMATION_MESSAGE);
                
                // Navigate to Login after success
                Class<?> loginClass = Class.forName("Electricity_Billing_System.Login");
                JFrame loginFrame = (JFrame) loginClass.getDeclaredConstructor().newInstance();
                loginFrame.setVisible(true);
                dispose();

            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "⚠️ Database Error: Could not connect or save data. Details: " + ex.getMessage(), "Database Connection Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        tfMeter.setText("");
        tfUsername.setText("");
        tfName.setText("");
        tfSecurityQuestion.setText("");
        tfAnswer.setText("");
        pfPassword.setText("");
        setFormFieldsEnabled(false);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
             // Fallback to default L&F
        }
        SwingUtilities.invokeLater(Signup::new);
    }
}