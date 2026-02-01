package Electricity_Billing_System;

import javax.swing.*;
import java.awt.*;
import javax.swing.border.*;
import java.awt.event.*;
import java.sql.*;
import java.awt.image.BufferedImage;
import java.awt.image.BufferedImageOp;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import javax.imageio.ImageIO;

public class ViewCustomerInformation extends JFrame implements ActionListener {

    // --- Color Palette (Consistent with other classes) ---
    private static final Color PRIMARY_DARK = new Color(25, 25, 25);         // Main Background (Very Dark Gray)
    private static final Color ACCENT_GOLD = new Color(255, 193, 7);          // Title/Button/Highlight (Gold)
    private static final Color SECONDARY_ACCENT = new Color(255, 255, 255);    // Text/Label Foreground (White)
    private static final Color CARD_BACKGROUND = new Color(40, 40, 40);      // Inner Card Background
    private static final Color HOVER_COLOR = ACCENT_GOLD.darker();            // Button Hover Color (Darker Gold)
    
    // --- Full Screen / Overlay Colors ---
    private static final Color WEB_BACKGROUND_OVERLAY = new Color(0, 0, 0, 150); 
    
    // --- Centered Panel Dimensions ---
    private static final int PANEL_WIDTH = 750;
    private static final int PANEL_HEIGHT = 550; // Increased height slightly
    
    // --- Background Image ---
    // NOTE: Replace the path below with your actual image path if different
    private BufferedImage blurredImage;
    private static final String BACKGROUND_IMAGE_PATH = "/iconn/Electricity-Lines-Generic.jpg"; 

    // --- Database Constants ---
    private static final String DB_URL = "jdbc:mysql://localhost:3306/electricity?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    // Labels for the displayed data
    private JLabel lblName, lblMeterNo, lblAddress, lblProvince, lblPhone, lblEmail;
    private JButton btnCancel;
    private String loggedInUsername;

    /**
     * Constructor for ViewCustomerInformation form.
     * @param username The unique identifier (username) of the logged-in customer.
     */
    public ViewCustomerInformation(String username) {
        this.loggedInUsername = username; 
        setTitle("View Customer Information - " + username);
        
        // ⭐ Set to full screen/maximized
        setExtendedState(JFrame.MAXIMIZED_BOTH); 
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); 
        setLayout(new BorderLayout());

        // --- Load and Blur Image (from FogetPassword structure) ---
        try {
            java.net.URL imgURL = getClass().getResource(BACKGROUND_IMAGE_PATH);
            BufferedImage backgroundImage = null;
            if (imgURL != null) {
                backgroundImage = ImageIO.read(imgURL);
            }
            
            if (backgroundImage != null) {
                blurredImage = applyGaussianBlur(backgroundImage, 15);
            } else {
                System.err.println("Background image not found at: " + BACKGROUND_IMAGE_PATH + ". Using solid color fallback.");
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
                    // Fallback to dark gray background
                    g.setColor(new Color(30, 30, 30));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
                
                // Add a dark overlay for better text readability
                g.setColor(WEB_BACKGROUND_OVERLAY);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        backgroundPanel.setLayout(new GridBagLayout()); // Use GridBagLayout to center the form panel

        // 2. Centered Form Panel (The "Data Card")
        JPanel mainPanel = new JPanel();
        mainPanel.setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(CARD_BACKGROUND); // Darker gray for the card itself
        mainPanel.setBorder(
            BorderFactory.createCompoundBorder(
                new LineBorder(ACCENT_GOLD, 3, true), // Gold border
                BorderFactory.createEmptyBorder(30, 50, 30, 50) // Increased padding
            )
        );

        // --- Header ---
        JLabel headerLabel = new JLabel("CUSTOMER PROFILE DETAILS", JLabel.CENTER);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        headerLabel.setForeground(ACCENT_GOLD);
        headerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));
        mainPanel.add(headerLabel);

        // --- Details Panel (Grid for Key-Value Pairs) ---
        JPanel detailsGrid = new JPanel(new GridLayout(6, 2, 25, 25)); // Increased gap
        detailsGrid.setBackground(CARD_BACKGROUND);
        detailsGrid.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Initialize Labels
        lblName = createDetailLabel("Loading...");
        lblMeterNo = createDetailLabel("Loading...");
        lblAddress = createDetailLabel("Loading...");
        lblProvince = createDetailLabel("Loading...");
        lblPhone = createDetailLabel("Loading...");
        lblEmail = createDetailLabel("Loading...");

        // Add components to the grid
        detailsGrid.add(createTitleLabel("Customer Name:"));
        detailsGrid.add(lblName);
        
        detailsGrid.add(createTitleLabel("Meter Number:"));
        detailsGrid.add(lblMeterNo);
        
        detailsGrid.add(createTitleLabel("Address:"));
        detailsGrid.add(lblAddress);
        
        detailsGrid.add(createTitleLabel("Province/State:"));
        detailsGrid.add(lblProvince);

        detailsGrid.add(createTitleLabel("Phone Number:"));
        detailsGrid.add(lblPhone);
        
        detailsGrid.add(createTitleLabel("Email Address:"));
        detailsGrid.add(lblEmail);

        mainPanel.add(detailsGrid);
        mainPanel.add(Box.createVerticalStrut(40)); // Increased vertical space

        // --- Footer/Button Panel ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(CARD_BACKGROUND);
        
        btnCancel = createStyledButton("Close & Back to Dashboard");
        btnCancel.addActionListener(this); 
        
        buttonPanel.add(btnCancel);
        
        mainPanel.add(buttonPanel);
        
        // Add centered panel to the background panel
        backgroundPanel.add(mainPanel);
        
        // Add background panel to the frame
        add(backgroundPanel, BorderLayout.CENTER);
        
        // --- Load Data on startup ---
        loadCustomerData();
        
        setVisible(true);
    }
    
    // ==================================================================
    // 1. DATA LOADING LOGIC (Unchanged)
    // ==================================================================

    private void loadCustomerData() {
        Connection conn = null;
        PreparedStatement psUser = null;
        PreparedStatement psCust = null;
        ResultSet rsUser = null;
        ResultSet rsCust = null;
        String meterNumberFromUser = null; 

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
                String customerName = rsUser.getString("name");
                
                lblName.setText(customerName);
                lblMeterNo.setText(meterNumberFromUser); 
            } else {
                lblName.setText("USER NOT FOUND");
                return;
            }
            rsUser.close(); 
            psUser.close(); 
            
            // STEP 2: Load customer details from customer_details table
            String getDetailsSql = "SELECT address, province, email, phone FROM customer_details WHERE meter_no = ?";
            psCust = conn.prepareStatement(getDetailsSql);
            psCust.setString(1, meterNumberFromUser);
            rsCust = psCust.executeQuery();

            if (rsCust.next()) {
                lblAddress.setText(rsCust.getString("address"));
                lblProvince.setText(rsCust.getString("province"));
                lblEmail.setText(rsCust.getString("email"));
                lblPhone.setText(rsCust.getString("phone"));

            } else {
                lblAddress.setText("DETAILS INCOMPLETE");
                lblProvince.setText("-");
                lblEmail.setText("-");
                lblPhone.setText("-");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            lblName.setText("DATABASE ERROR");
            JOptionPane.showMessageDialog(this, "Database connection failed or query error: " + ex.getMessage(), "DB Failed", JOptionPane.ERROR_MESSAGE);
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
    // 2. UI HELPER METHODS (Styled to match FogetPassword)
    // ==================================================================
    
    private JLabel createTitleLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        label.setForeground(SECONDARY_ACCENT); 
        return label;
    }

    private JLabel createDetailLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        label.setForeground(ACCENT_GOLD); 
        return label;
    }
    
    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setForeground(PRIMARY_DARK); 
        btn.setBackground(ACCENT_GOLD); 
        btn.setFocusPainted(false);
        btn.setBorder(new LineBorder(HOVER_COLOR, 2, true)); 
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(250, 40)); // Wider button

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
    
    // --- Gaussian Blur Method (Copied from FogetPassword) ---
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
    // 3. ACTION LISTENER
    // ==================================================================

    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == btnCancel) {
            this.dispose(); 
            // This re-opens the Customerhp dashboard, ensuring it's visible.
            try {
                // Ensure you have a Customerhp class with this constructor
                new Customerhp(loggedInUsername);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error opening Customer Dashboard. Check Customerhp.java.", "Navigation Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
             // Fallback
        }
        SwingUtilities.invokeLater(() -> new ViewCustomerInformation("testuser123")); 
    }
}