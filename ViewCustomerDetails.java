package Electricity_Billing_System;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.Vector;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.image.BufferedImageOp;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;

public class ViewCustomerDetails extends JFrame implements ActionListener {

    // --- Color Palette (Consistent Theme from ForgetPassword) ---
    private static final Color PRIMARY_DARK = new Color(25, 25, 25);         
    private static final Color ACCENT_GOLD = new Color(255, 193, 7);          
    private static final Color SECONDARY_ACCENT = new Color(255, 255, 255);    
    private static final Color FIELD_BACKGROUND = new Color(60, 60, 60);      
    private static final Color HOVER_COLOR = ACCENT_GOLD.darker();             
    private static final Color WEB_BACKGROUND_OVERLAY = new Color(0, 0, 0, 150); 
    
    // --- Constants for Centered Panel Size ---
    private static final int PANEL_WIDTH = 800;
    private static final int PANEL_HEIGHT = 600;

    // --- Database Constants ---
    private static final String DB_URL = "jdbc:mysql://localhost:3306/electricity?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    // *** MODIFIED: Changed JComboBox to JTextField ***
    private JTextField txtMeterNo;
    private JButton btnSearch, btnCancel;
    private JPanel detailsPanel; 

    // Labels matching your customer_details table
    private JLabel lblNameValue;
    private JLabel lblAddressValue;
    private JLabel lblProvinceValue;
    private JLabel lblPhoneValue;
    private JLabel lblEmailValue;
    private JLabel lblDateCreatedValue;
    
    // --- Image for Background ---
    private BufferedImage backgroundImage;
    private BufferedImage blurredImage;
    private static final String BACKGROUND_IMAGE_PATH = "/iconn/Electricity-Lines-Generic.jpg"; 

    public ViewCustomerDetails() {
        setTitle("Electricity Billing System - View Customer Details");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE); 
        
        getContentPane().setLayout(new BorderLayout());

        // --- Load and Blur Image ---
        loadAndBlurImage();
        
        // 1. Full-Screen Background Panel with Image
        JPanel backgroundPanel = createBackgroundPanel();
        backgroundPanel.setLayout(new GridBagLayout()); 
        
        // 2. Centered Form Panel (The "Web Form Box")
        JPanel formPanel = createFormPanel();

        backgroundPanel.add(formPanel); 
        
        getContentPane().add(backgroundPanel, BorderLayout.CENTER);

        // Initialize details to N/A
        resetDetailsLabels(); 
        
        setVisible(true);
    }
    
    // --- Image & Background Helpers (No Change) ---
    private void loadAndBlurImage() {
         try {
            java.io.InputStream imgStream = getClass().getResourceAsStream(BACKGROUND_IMAGE_PATH);
            
            if (imgStream != null) {
                backgroundImage = ImageIO.read(imgStream);
                
                if (backgroundImage != null) {
                    blurredImage = applyGaussianBlur(backgroundImage, 15); 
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
        JPanel formPanel = new JPanel();
        formPanel.setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        formPanel.setLayout(new BorderLayout(0, 15)); 
        formPanel.setBackground(PRIMARY_DARK); 
        formPanel.setBorder(
            BorderFactory.createCompoundBorder(
                new LineBorder(ACCENT_GOLD, 3, true), 
                new EmptyBorder(15, 20, 15, 20) 
            )
        );
        
        // --- 1. Header ---
        JLabel lblHeader = new JLabel("Customer Information Lookup", JLabel.CENTER);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblHeader.setForeground(ACCENT_GOLD);
        formPanel.add(lblHeader, BorderLayout.NORTH);

        // --- 2. Center Content Wrapper (Search + Details) ---
        JPanel centerWrapper = new JPanel();
        centerWrapper.setLayout(new BoxLayout(centerWrapper, BoxLayout.Y_AXIS)); 
        centerWrapper.setBackground(PRIMARY_DARK);
        
        // Search Panel
        JPanel searchPanel = createSearchInputPanel();
        centerWrapper.add(searchPanel);
        centerWrapper.add(Box.createVerticalStrut(20)); 
        
        // Details Panel
        detailsPanel = createDetailsDisplayPanel();
        centerWrapper.add(detailsPanel);
        
        formPanel.add(centerWrapper, BorderLayout.CENTER);
        
        // --- 3. Button Panel (South) ---
        JPanel buttonPanel = createButtonPanel();
        formPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        return formPanel;
    }

    // --- UI Component Creation ---
    
    private JPanel createSearchInputPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        panel.setBackground(PRIMARY_DARK.darker().darker()); 
        panel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(ACCENT_GOLD.darker(), 1, true),
            new EmptyBorder(10, 10, 10, 10)
        ));
        
        // Meter Number Label
        panel.add(createLabel("Enter Meter Number:"));
        
        // *** MODIFIED: Text Field for Meter Number ***
        txtMeterNo = createTextField(20);
        panel.add(txtMeterNo);

        // Search Button
        btnSearch = createStyledButton("Search", 120, 35);
        btnSearch.addActionListener(this);
        panel.add(btnSearch);
        
        return panel;
    }
    
    private JPanel createDetailsDisplayPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(PRIMARY_DARK);
        
        // --- Set Titled Border ---
        panel.setBorder(BorderFactory.createTitledBorder(
            new LineBorder(ACCENT_GOLD, 2, true), 
            "Customer Details",
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 18),
            ACCENT_GOLD
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20); 
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        int row = 0;
        
        // Initialize all labels
        lblNameValue = createValueLabel("N/A");
        lblAddressValue = createValueLabel("N/A");
        lblProvinceValue = createValueLabel("N/A");
        lblPhoneValue = createValueLabel("N/A");
        lblEmailValue = createValueLabel("N/A");
        lblDateCreatedValue = createValueLabel("N/A");
        
        // --- Details Layout ---
        addLabelAndValue("Name:", lblNameValue, panel, gbc, row++);
        addLabelAndValue("Address:", lblAddressValue, panel, gbc, row++);
        addLabelAndValue("Province:", lblProvinceValue, panel, gbc, row++);
        addLabelAndValue("Phone Number:", lblPhoneValue, panel, gbc, row++);
        addLabelAndValue("Email Address:", lblEmailValue, panel, gbc, row++);
        addLabelAndValue("Account Creation Date:", lblDateCreatedValue, panel, gbc, row++);
        
        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        panel.setBackground(PRIMARY_DARK); 
        panel.setBorder(new EmptyBorder(10, 0, 10, 0));

        btnCancel = createStyledButton("Back", 150, 40); 
        btnCancel.addActionListener(this);

        panel.add(btnCancel);
        return panel;
    }
    
    // --- UI Helper Methods (Styles consistent with ForgetPassword) ---
    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lbl.setForeground(SECONDARY_ACCENT); 
        return lbl;
    }
    
    private JLabel createValueLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        lbl.setForeground(ACCENT_GOLD);
        return lbl;
    }

    private void addLabelAndValue(String labelText, JLabel valueLabel, JPanel panel, GridBagConstraints gbc, int row) {
        JLabel lbl = createLabel(labelText);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.4;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.weightx = 0.6;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(valueLabel, gbc);
    }
    
    // *** NEW HELPER: Text Field Creation ***
    private JTextField createTextField(int columns) {
        JTextField txt = new JTextField(columns);
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txt.setBackground(FIELD_BACKGROUND);
        txt.setForeground(SECONDARY_ACCENT);
        txt.setCaretColor(ACCENT_GOLD); // Gold cursor
        txt.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(ACCENT_GOLD.darker(), 2, true),
            new EmptyBorder(5, 5, 5, 5) // Inner padding
        ));
        txt.setPreferredSize(new Dimension(250, 30));
        return txt;
    }

    private JButton createStyledButton(String text, int width, int height) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setForeground(PRIMARY_DARK); 
        btn.setBackground(ACCENT_GOLD); 
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(width, height));
        btn.setBorder(new LineBorder(HOVER_COLOR, 2, true)); 
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (btn.isEnabled()) {
                    btn.setBackground(HOVER_COLOR); 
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
    
    // --- Database/Logic Methods ---

    // *** REMOVED: populateMeterNumbers() is no longer needed ***
    
    private void searchCustomerDetails() {
        String meterNo = txtMeterNo.getText().trim(); // Get text from the new text field

        if (meterNo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Meter Number to search.", "Input Error", JOptionPane.ERROR_MESSAGE);
            resetDetailsLabels();
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
                
                String sql = "SELECT name, address, province, email, phone, date_created FROM customer_details WHERE meter_no = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, meterNo);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            // Update all interactive labels with fetched data
                            lblNameValue.setText(rs.getString("name"));
                            lblAddressValue.setText(rs.getString("address"));
                            lblProvinceValue.setText(rs.getString("province"));
                            lblPhoneValue.setText(rs.getString("phone"));
                            lblEmailValue.setText(rs.getString("email"));
                            lblDateCreatedValue.setText(rs.getString("date_created"));

                        } else {
                            // Customer not found
                            resetDetailsLabels();
                            JOptionPane.showMessageDialog(this, "No customer found for Meter No. " + meterNo + ".", "Not Found", JOptionPane.WARNING_MESSAGE);
                        }
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            resetDetailsLabels();
            JOptionPane.showMessageDialog(this, "Database Error during search: " + ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void resetDetailsLabels() {
        // Sets all display labels back to N/A
        lblNameValue.setText("N/A");
        lblAddressValue.setText("N/A");
        lblProvinceValue.setText("N/A");
        lblPhoneValue.setText("N/A");
        lblEmailValue.setText("N/A");
        lblDateCreatedValue.setText("N/A");
    }
    
    // --- Action Listener (No Change) ---

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnCancel) {
            dispose();
            try {
                // Assuming Adminhp constructor exists
                Class<?> adminHpClass = Class.forName("Electricity_Billing_System.Adminhp");
                JFrame adminFrame = (JFrame) adminHpClass.getDeclaredConstructor().newInstance();
                adminFrame.setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: Could not open Admin Home Page. Class not found or instantiation failed.", "Navigation Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        } else if (e.getSource() == btnSearch) {
            searchCustomerDetails();
        }
    }

    public static void main(String[] args) {
        // Set a modern look and feel for a more 'web-like' feel
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
             // Fallback to default L&F
        }
        SwingUtilities.invokeLater(ViewCustomerDetails::new);
    }
}