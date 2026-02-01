package Electricity_Billing_System;

import javax.swing.*;
import java.awt.*;
import javax.swing.border.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.awt.image.BufferedImage;
import java.awt.image.BufferedImageOp;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import javax.imageio.ImageIO;
import java.io.IOException;

public class Login extends JFrame implements ActionListener {

    private static final Color PRIMARY_DARK = new Color(25, 25, 25);         // Main Background (Very Dark Gray)
    private static final Color ACCENT_GOLD = new Color(255, 193, 7);          // Title/Button/Highlight (Gold)
    private static final Color SECONDARY_ACCENT = new Color(255, 255, 255);    // Text/Label Foreground (White)
    private static final Color FIELD_BACKGROUND = new Color(60, 60, 60);      // Text Field Background (Dark Gray)
    private static final Color HOVER_COLOR = ACCENT_GOLD.darker();            // Button Hover Color (Darker Gold)
    
    // --- New Colors and Sizes ---
    private static final Color WEB_BACKGROUND_OVERLAY = new Color(0, 0, 0, 150); 
    private static final int PANEL_WIDTH = 600; 
    private static final int PANEL_HEIGHT = 550;

    // Database Constants
    private static final String DB_URL = "jdbc:mysql://localhost:3306/electricity?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = ""; 

    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "123";
    
    // --- Image URLs ---
    // Reverting to fallback for full screen, as path was unreliable
    private static final String FULL_SCREEN_IMAGE_PATH = "/iconn/Electricity-Lines-Generic.jpg"; 
    // This is the new, specific path for the small icon
    private static final String LOGO_ICON_PATH = "/iconn/admin-login-icon-15.jpg"; 
    
    private BufferedImage blurredImage;

    JTextField tfUsername;
    JPasswordField pfPassword;
    JComboBox<String> roleBox;
    JButton btnLogin, btnCancel, btnSignup;
    JLabel lblForgotPassword;
    JCheckBox showPassword;

    Login() {
        setTitle("Electricity Billing System - Login");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // --- Load and Blur Full-Screen Background Image (Retaining original logic for structure) ---
        try {
            BufferedImage backgroundImage = ImageIO.read(getClass().getResource(FULL_SCREEN_IMAGE_PATH));
            if (backgroundImage != null) {
                blurredImage = applyGaussianBlur(backgroundImage, 15);
            }
        } catch (Exception e) {
            // Error loading the background image, blurredImage remains null
            System.err.println("Background image load failed. Using solid color fallback. Error: " + e.getMessage());
        }


        // 1. Full-Screen Background Panel with Image
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (blurredImage != null) {
                    g.drawImage(blurredImage, 0, 0, getWidth(), getHeight(), this);
                } else {
                    // Fallback to dark gray background
                    g.setColor(new Color(30, 30, 30));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
                
                // Add a dark overlay for better text readability
                g.setColor(WEB_BACKGROUND_OVERLAY);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        backgroundPanel.setLayout(new GridBagLayout());

        // 2. Centered Form Panel 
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

        // --- Load the new, specific logo icon and place it ---
        JLabel logoLabel = new JLabel();
        try {
            // Use the absolute path from the classpath root
            java.net.URL iconURL = getClass().getResource(LOGO_ICON_PATH);
            if (iconURL != null) {
                ImageIcon icon = new ImageIcon(iconURL);
                Image img = icon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH); // Slightly smaller icon
                logoLabel.setIcon(new ImageIcon(img));
            } else {
                logoLabel.setText("[Icon Not Found]");
                logoLabel.setForeground(ACCENT_GOLD);
            }
        } catch (Exception e) {
            logoLabel.setText("[Icon Load Error]");
            logoLabel.setForeground(Color.RED);
            System.err.println("Error loading logo icon: " + e.getMessage());
        }
        logoLabel.setBounds(20, 20, 100, 100);
        formPanel.add(logoLabel);
        
        // Header 
        JLabel lblTitle = new JLabel("User Authentication", JLabel.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblTitle.setForeground(ACCENT_GOLD); 
        lblTitle.setBounds(100, 40, 450, 40);
        formPanel.add(lblTitle);

        // Username
        JLabel lblUsername = new JLabel("Username:");
        styleLabel(lblUsername, 50, 140);
        formPanel.add(lblUsername);

        tfUsername = createTextField(250, 140);
        formPanel.add(tfUsername);

        // Password
        JLabel lblPassword = new JLabel("Password:");
        styleLabel(lblPassword, 50, 200);
        formPanel.add(lblPassword);

        pfPassword = createPasswordField(250, 200);
        formPanel.add(pfPassword);

     
        showPassword = new JCheckBox("Show Password");
        showPassword.setBounds(250, 240, 150, 25);
        showPassword.setBackground(PRIMARY_DARK);
        showPassword.setForeground(SECONDARY_ACCENT);
        showPassword.addActionListener(e -> {
            if (showPassword.isSelected()) {
                pfPassword.setEchoChar((char) 0); 
            } else {
                pfPassword.setEchoChar('•'); 
            }
        });
        formPanel.add(showPassword);

        // Role
        JLabel lblRole = new JLabel("Logging in as:");
        styleLabel(lblRole, 50, 290);
        formPanel.add(lblRole);

        String[] roles = {"Select Role", "Admin", "Customer"};
        roleBox = createRoleComboBox(roles, 250, 290);
        formPanel.add(roleBox);

        // Buttons
        btnLogin = createStyledButton("Login");
        btnLogin.setBounds(50, 370, 150, 40);
        formPanel.add(btnLogin);

        btnCancel = createStyledButton("Cancel");
        btnCancel.setBounds(225, 370, 150, 40);
        formPanel.add(btnCancel);

        btnSignup = createStyledButton("Signup");
        btnSignup.setBounds(400, 370, 150, 40);
        formPanel.add(btnSignup);

        // Forgot Password as Label (below buttons)
        lblForgotPassword = new JLabel("Forgot Password?");
        lblForgotPassword.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblForgotPassword.setForeground(ACCENT_GOLD);
        lblForgotPassword.setBounds(230, 420, 200, 25);
        lblForgotPassword.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        lblForgotPassword.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                 new FogetPassword().setVisible(true);
                 dispose();
            }
            public void mouseEntered(java.awt.event.MouseEvent e) {
                lblForgotPassword.setText("<html><a style='color:#FFC107;'>Forgot Password?</a></html>");
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                lblForgotPassword.setText("Forgot Password?");
            }
        });
        formPanel.add(lblForgotPassword);

        // -------- BUTTON ACTIONS --------
        btnLogin.addActionListener(this); 
        btnCancel.addActionListener(e -> dispose());
        btnSignup.addActionListener(e -> { new Signup().setVisible(true); dispose(); });

        // Footer
        JLabel lblFooter = new JLabel("© 2025 Electricity Billing System | Secure Login", JLabel.CENTER);
        lblFooter.setForeground(Color.GRAY);
        lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblFooter.setBounds(100, 480, 400, 30);
        formPanel.add(lblFooter);

        backgroundPanel.add(formPanel); 
        getContentPane().add(backgroundPanel, BorderLayout.CENTER);
        setVisible(true);
    }
    
    // --- UI Helper Methods ---
    
    private void styleLabel(JLabel lbl, int x, int y) {
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lbl.setForeground(SECONDARY_ACCENT);
        lbl.setBounds(x, y, 180, 40);
    }
    
    private JTextField createTextField(int x, int y) {
        JTextField tf = new JTextField();
        tf.setBounds(x, y, 300, 35);
        tf.setForeground(SECONDARY_ACCENT);
        tf.setBackground(FIELD_BACKGROUND);
        tf.setCaretColor(ACCENT_GOLD);
        tf.setBorder(new LineBorder(ACCENT_GOLD.darker(), 2, true));
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        return tf;
    }
    
    private JPasswordField createPasswordField(int x, int y) {
        JPasswordField pf = new JPasswordField();
        pf.setBounds(x, y, 300, 35);
        pf.setForeground(SECONDARY_ACCENT);
        pf.setBackground(FIELD_BACKGROUND);
        pf.setCaretColor(ACCENT_GOLD);
        pf.setBorder(new LineBorder(ACCENT_GOLD.darker(), 2, true));
        pf.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        pf.setEchoChar('•');
        return pf;
    }
    
    private JComboBox<String> createRoleComboBox(String[] roles, int x, int y) {
        JComboBox<String> cb = new JComboBox<>(roles);
        cb.setBounds(x, y, 300, 35);
        cb.setForeground(SECONDARY_ACCENT);
        cb.setBackground(FIELD_BACKGROUND);
        cb.setBorder(new LineBorder(ACCENT_GOLD.darker(), 2, true));
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        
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
        btn.setForeground(PRIMARY_DARK);
        btn.setBackground(ACCENT_GOLD);
        btn.setFocusPainted(false);
        btn.setBorder(new LineBorder(HOVER_COLOR, 2, true));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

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
    
    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == btnLogin) {
            String username = tfUsername.getText();
            String password = new String(pfPassword.getPassword());
            String role = (String) roleBox.getSelectedItem();
            
            if (role.equals("Select Role")) {
                JOptionPane.showMessageDialog(this, "Please select a Role.", "Login Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (role.equals("Admin")) {
                if (username.equals(ADMIN_USERNAME) && password.equals(ADMIN_PASSWORD)) {
                    dispose();
                    try {
                        new Adminhp();
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Error opening Admin Dashboard. Check Adminhp.java.", "Navigation Error", JOptionPane.ERROR_MESSAGE);
                        ex.printStackTrace();
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid Admin Credentials.", "Login Error", JOptionPane.ERROR_MESSAGE);
                }
            } else if (role.equals("Customer")) {
                
                try {
                    Class.forName("com.mysql.cj.jdbc.Driver");
                    try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
                        String sql = "SELECT username FROM user_table WHERE username = ? AND password = ?";
                        try (PreparedStatement ps = conn.prepareStatement(sql)) {
                            ps.setString(1, username);
                            ps.setString(2, password);
                            
                            try (ResultSet rs = ps.executeQuery()) {
                                if (rs.next()) {
                                    String loggedInUsername = rs.getString("username");
                                    dispose();
                                    new Customerhp(loggedInUsername); 
                                } else {
                                    JOptionPane.showMessageDialog(this, "Invalid Customer Username or Password.", "Login Error", JOptionPane.ERROR_MESSAGE);
                                }
                            }
                        }
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Database Error during Customer Login: " + ex.getMessage(), "DB Connection Failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }


    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
        }
        SwingUtilities.invokeLater(Login::new);
    }
}