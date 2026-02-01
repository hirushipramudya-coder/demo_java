package Electricity_Billing_System;

import javax.swing.*;
import java.awt.*;
import javax.swing.border.*;
import java.sql.*;
import java.awt.image.BufferedImage;
import java.awt.image.BufferedImageOp;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import javax.imageio.ImageIO;

// NOTE: Class name is FogetPassword, keeping it for consistency, but typically should be ForgetPassword.
public class FogetPassword extends JFrame {

    private static final Color PRIMARY_DARK = new Color(25, 25, 25);         // Main Background (Very Dark Gray)
    private static final Color ACCENT_GOLD = new Color(255, 193, 7);          // Title/Button/Highlight (Gold)
    private static final Color SECONDARY_ACCENT = new Color(255, 255, 255);    // Text/Label Foreground (White)
    private static final Color FIELD_BACKGROUND = new Color(60, 60, 60);      // Text Field Background (Dark Gray)
    private static final Color HOVER_COLOR = ACCENT_GOLD.darker();            // Button Hover Color (Darker Gold)
    
   
    private static final Color WEB_BACKGROUND_OVERLAY = new Color(0, 0, 0, 150); // Dark overlay for readability

    private JTextField tfUsername, tfSecurityQuestion, tfAnswer;
    private JPasswordField pfPassword;
    private JButton btnSearch, btnRetrieve, btnBack;
    private JCheckBox showPassword;

 
    private static final String DB_URL = "jdbc:mysql://localhost:3306/electricity?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";
    
    
    private static final int PANEL_WIDTH = 550;
    private static final int PANEL_HEIGHT = 500;
    
    
    private BufferedImage backgroundImage;
    private BufferedImage blurredImage;
    private static final String BACKGROUND_IMAGE_PATH = "/ICT414/src/iconn/Electricity-Lines-Generic.jpg"; // <--- Ensure this image exists!

    public FogetPassword() {
        setTitle("Electricity Billing System - Password Recovery");
        
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        
        
        getContentPane().setLayout(new BorderLayout());
        
  
        try {
            java.net.URL imgURL = getClass().getResource(BACKGROUND_IMAGE_PATH);
            if (imgURL != null) {
                backgroundImage = ImageIO.read(imgURL);
            } else {
                backgroundImage = ImageIO.read(new java.io.File(BACKGROUND_IMAGE_PATH));
            }
            
            if (backgroundImage != null) {
                blurredImage = applyGaussianBlur(backgroundImage, 15); // Blur radius 15
            } else {
                System.err.println("Background image not found or could not be loaded: " + BACKGROUND_IMAGE_PATH);
            }
        } catch (Exception e) {
            System.err.println("Error loading or blurring background image: " + e.getMessage());
        }

       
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
                
            
                g.setColor(WEB_BACKGROUND_OVERLAY);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        backgroundPanel.setLayout(new GridBagLayout()); 
        
        
        JPanel formPanel = new JPanel();
        formPanel.setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        formPanel.setLayout(null); // Keep null layout for pixel-perfect component placement
        formPanel.setBackground(PRIMARY_DARK); // Dark background for the form box
        formPanel.setBorder(
            BorderFactory.createCompoundBorder(
                new LineBorder(ACCENT_GOLD, 3, true), // Gold border
                new EmptyBorder(10, 10, 10, 10) // Padding
            )
        );

        JLabel lblTitle = new JLabel("Password Recovery", JLabel.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(ACCENT_GOLD);
        lblTitle.setBounds(75, 20, 400, 40); 
        formPanel.add(lblTitle);

        JLabel lblUsername = new JLabel("Username:");
        styleLabel(lblUsername, 50, 80);
        formPanel.add(lblUsername);

        tfUsername = new JTextField();
        styleTextField(tfUsername, 220, 80);
        formPanel.add(tfUsername);

        // Security Question
        JLabel lblSecurityQuestion = new JLabel("Security Question:");
        styleLabel(lblSecurityQuestion, 50, 130);
        formPanel.add(lblSecurityQuestion);

        tfSecurityQuestion = new JTextField();
        styleTextField(tfSecurityQuestion, 220, 130);
        tfSecurityQuestion.setEditable(false);
        tfSecurityQuestion.setBackground(FIELD_BACKGROUND.brighter()); 
        tfSecurityQuestion.setForeground(ACCENT_GOLD);
        formPanel.add(tfSecurityQuestion);

        // Answer
        JLabel lblAnswer = new JLabel("Answer:");
        styleLabel(lblAnswer, 50, 180);
        formPanel.add(lblAnswer);

        tfAnswer = new JTextField();
        styleTextField(tfAnswer, 220, 180);
        formPanel.add(tfAnswer);

        // Password
        JLabel lblPassword = new JLabel("Password:");
        styleLabel(lblPassword, 50, 230);
        formPanel.add(lblPassword);

        pfPassword = new JPasswordField();
        stylePasswordField(pfPassword, 220, 230);
        pfPassword.setEditable(false);
        pfPassword.setBackground(FIELD_BACKGROUND.brighter());
        pfPassword.setForeground(ACCENT_GOLD);
        formPanel.add(pfPassword);

        
        showPassword = new JCheckBox("Show Password");
        showPassword.setBounds(220, 265, 150, 25);
        showPassword.setBackground(PRIMARY_DARK);
        showPassword.setForeground(SECONDARY_ACCENT);
        showPassword.setFocusPainted(false);
        showPassword.addActionListener(e -> pfPassword.setEchoChar(showPassword.isSelected() ? (char)0 : '•'));
        formPanel.add(showPassword);

        // Buttons
        btnSearch = createStyledButton("Search", 50, 320, 120, 40);
        btnRetrieve = createStyledButton("Retrieve", 215, 320, 120, 40); // Adjusted position for centering
        btnBack = createStyledButton("Back", 380, 320, 120, 40); // Adjusted position
        formPanel.add(btnSearch);
        formPanel.add(btnRetrieve);
        formPanel.add(btnBack);

        // Button actions
        btnSearch.addActionListener(e -> searchUser());
        btnRetrieve.addActionListener(e -> retrievePassword());
        btnBack.addActionListener(e -> {
             try {
                 // Assumes Login class exists and works
                 new Login().setVisible(true); 
             } catch (Exception ex) {
                 JOptionPane.showMessageDialog(this, "Error: Could not open Login Page.", "Navigation Error", JOptionPane.ERROR_MESSAGE);
             }
             dispose(); 
        });

        // Footer
        JLabel lblFooter = new JLabel("© 2025 Electricity Billing System", JLabel.CENTER);
        lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblFooter.setForeground(Color.GRAY);
        lblFooter.setBounds(75, 430, 400, 20); // Adjusted Y and X
        formPanel.add(lblFooter);
        
        // Add the form panel to the centered background panel
        backgroundPanel.add(formPanel); 
        
        // Add the centered background panel to the frame's content pane
        getContentPane().add(backgroundPanel, BorderLayout.CENTER);

        setVisible(true);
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


    private void styleLabel(JLabel lbl, int x, int y) {
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lbl.setForeground(SECONDARY_ACCENT); // White
        lbl.setBounds(x, y, 180, 25);
    }
    
  
    
    private void styleTextField(JTextField field, int x, int y) {
        field.setBounds(x, y, 250, 30);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        field.setForeground(SECONDARY_ACCENT); // White
        field.setBackground(FIELD_BACKGROUND); // Dark Gray
        field.setCaretColor(ACCENT_GOLD); // Gold caret
        field.setBorder(new LineBorder(ACCENT_GOLD.darker(), 2, true)); // Darker Gold border
    }

    private void stylePasswordField(JPasswordField field, int x, int y) {
        field.setBounds(x, y, 250, 30);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        field.setForeground(SECONDARY_ACCENT); // White
        field.setBackground(FIELD_BACKGROUND); // Dark Gray
        field.setCaretColor(ACCENT_GOLD); // Gold caret
        field.setBorder(new LineBorder(ACCENT_GOLD.darker(), 2, true)); // Darker Gold border
        field.setEchoChar('•');
    }

    private JButton createStyledButton(String text, int x, int y, int width, int height) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setForeground(PRIMARY_DARK); // Dark text
        btn.setBackground(ACCENT_GOLD); // Gold background
        btn.setFocusPainted(false);
        btn.setBorder(new LineBorder(HOVER_COLOR, 2, true)); // Darker Gold Border
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBounds(x, y, width, height);

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(HOVER_COLOR); // Darker Gold on hover
                btn.setForeground(SECONDARY_ACCENT); // White text on hover
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(ACCENT_GOLD); // Gold default
                btn.setForeground(PRIMARY_DARK); // Dark text default
            }
        });
        return btn;
    }

    
    private void searchUser() {
        String username = tfUsername.getText().trim();
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a username.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
                String sql = "SELECT security_question FROM user_table WHERE username=?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, username);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            tfSecurityQuestion.setText(rs.getString("security_question"));
                            pfPassword.setText("");
                            tfAnswer.setText(""); 
                        } else {
                            JOptionPane.showMessageDialog(this, "Username not found.", "Error", JOptionPane.ERROR_MESSAGE);
                            tfSecurityQuestion.setText("Not Registered");
                        }
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database connection failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void retrievePassword() {
        String username = tfUsername.getText().trim();
        String answer = tfAnswer.getText().trim();
        
        if (tfSecurityQuestion.getText().trim().isEmpty() || tfSecurityQuestion.getText().trim().equals("Not Registered")) {
            JOptionPane.showMessageDialog(this, "Please search for your username first.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (answer.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the answer.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
                String sql = "SELECT password FROM user_table WHERE username=? AND answer=?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, username);
                    ps.setString(2, answer);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            // Show the retrieved password
                            pfPassword.setText(rs.getString("password"));
                            JOptionPane.showMessageDialog(this, "Password Retrieved Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(this, "Incorrect answer for the security question.", "Error", JOptionPane.ERROR_MESSAGE);
                            pfPassword.setText("");
                        }
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database connection failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
             // Fallback to default L&F
        }
        SwingUtilities.invokeLater(FogetPassword::new);
    }
}