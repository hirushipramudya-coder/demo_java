package Electricity_Billing_System;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.awt.image.BufferedImageOp;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import javax.imageio.ImageIO;
import java.sql.*;
import java.util.Vector;
import java.awt.print.*; 

public class DepositDetails extends JFrame implements ActionListener {

    // --- Color Palette (Consistent Theme) ---
    private static final Color PRIMARY_DARK = new Color(25, 25, 25);
    private static final Color ACCENT_GOLD = new Color(255, 193, 7);
    private static final Color SECONDARY_ACCENT = new Color(255, 255, 255);
    private static final Color FIELD_BACKGROUND = new Color(60, 60, 60);
    private static final Color DANGER_COLOR = new Color(220, 53, 69); // For 'Not Paid' status
    private static final Color HOVER_COLOR = ACCENT_GOLD.darker();

    // --- New Colors for Web-Look Background ---
    private static final Color WEB_BACKGROUND_OVERLAY = new Color(0, 0, 0, 150); // Dark overlay for readability

    // --- Constants for Centered Panel Size (Width: 750, Height: 650) ---
    private static final int PANEL_WIDTH = 750; 
    private static final int PANEL_HEIGHT = 650; 

    // --- Image for Background ---
    private BufferedImage backgroundImage;
    private BufferedImage blurredImage;
    private static final String BACKGROUND_IMAGE_PATH = "/ICT414/src/iconn/Electricity-Lines-Generic.jpg"; 

    // --- Database Constants ---
    private static final String DB_URL = "jdbc:mysql://localhost:3306/electricity?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    private JTextField tfMeterNo;
    private JComboBox<String> cbMonth;
    private JButton btnSearch, btnPrint, btnCancel;
    private JPanel formPanel; 

    private JLabel lblMeterValue, lblMonthValue, lblUnitValue, lblTotalValue, lblStatusValue;
    private JLabel lblNameValue, lblAddressValue; // To display customer name/address

    private static final String[] MONTHS = {
        "Select Month", "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    };

    public DepositDetails() {
        setTitle("Electricity Billing System - Deposit and Bill Details");
        setExtendedState(JFrame.MAXIMIZED_BOTH); 
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        getContentPane().setLayout(new BorderLayout());

        loadAndBlurImage();

        JPanel backgroundPanel = createBackgroundPanel();
        formPanel = createMainFormPanel();

        setupFormComponents(formPanel);

        backgroundPanel.add(formPanel);
        getContentPane().add(backgroundPanel, BorderLayout.CENTER);

        btnPrint.setEnabled(false);

        setVisible(true);
    }
    
    // --- Image Loading and Processing (Unchanged) ---
    private void loadAndBlurImage() {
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
        }
    }
    
    private JPanel createBackgroundPanel() {
        JPanel panel = new JPanel() {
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
        panel.setLayout(new GridBagLayout()); 
        return panel;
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
    
    private JPanel createMainFormPanel() {
        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT)); 
        panel.setLayout(new BorderLayout()); 
        panel.setBackground(PRIMARY_DARK);
        panel.setBorder(
            BorderFactory.createCompoundBorder(
                new LineBorder(ACCENT_GOLD, 3, true), 
                new EmptyBorder(10, 10, 10, 10) 
            )
        );
        return panel;
    }
    
    private void setupFormComponents(JPanel mainPanel) {
        // Header
        JLabel lblHeader = new JLabel("View Customer Bill and Deposit", JLabel.CENTER);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblHeader.setForeground(ACCENT_GOLD);
        lblHeader.setBorder(new EmptyBorder(10, 0, 10, 0));
        mainPanel.add(lblHeader, BorderLayout.NORTH);

        // --- Center Panel Wrapper (Search + Details) ---
        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setBackground(PRIMARY_DARK);
        
        // Top Control Panel (Search Inputs)
        JPanel searchPanel = createSearchInputPanel();
        centerWrapper.add(searchPanel, BorderLayout.NORTH);

        // Details Display Panel (Interactive Output)
        JPanel detailsPanel = createDetailsDisplayPanel();
        centerWrapper.add(detailsPanel, BorderLayout.CENTER);
        
        mainPanel.add(centerWrapper, BorderLayout.CENTER);
        
        // Button Panel
        JPanel buttonPanel = createButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createSearchInputPanel() {
        // Main panel using GridBagLayout for row/column structure
        JPanel panel = new JPanel(new GridBagLayout()); 
        panel.setBackground(PRIMARY_DARK.brighter()); 
        panel.setBorder(new EmptyBorder(15, 10, 15, 10)); 
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 15, 5, 15); 
        
        // --- Row 0: Meter Number Input ---
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(createLabel("Meter Number:"), gbc); 

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        tfMeterNo = createTextField(15);
        panel.add(tfMeterNo, gbc);

        // --- Row 0: Bill Month Input ---
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(createLabel("Bill Month:"), gbc); 

        gbc.gridx = 3;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        cbMonth = createComboBox(new Vector<>(java.util.Arrays.asList(MONTHS)));
        cbMonth.removeItemAt(0);
        cbMonth.insertItemAt("Select Month", 0);
        cbMonth.setSelectedIndex(0);
        panel.add(cbMonth, gbc);

        // --- Row 1: Search Button (Centered) ---
        // We use a small, intermediate panel with FlowLayout.CENTER to center the button
        JPanel buttonWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0)); 
        buttonWrapper.setOpaque(false); // Make it transparent
        
        // Use smaller dimensions for the button
        btnSearch = createStyledButton("Search", 120, 35); 
        btnSearch.addActionListener(this);
        buttonWrapper.add(btnSearch);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 4; // Span across all 4 columns
        gbc.fill = GridBagConstraints.NONE; // Do not stretch the wrapper
        gbc.anchor = GridBagConstraints.CENTER; // Center the wrapper itself
        gbc.insets = new Insets(15, 0, 5, 0); // Add extra padding above
        
        panel.add(buttonWrapper, gbc);
        
        return panel;
    }
    
    private JPanel createDetailsDisplayPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(PRIMARY_DARK);
        panel.setBorder(BorderFactory.createTitledBorder(
            new LineBorder(ACCENT_GOLD, 1),
            "Bill Information",
            0, 0,
            new Font("Segoe UI", Font.BOLD, 16),
            ACCENT_GOLD
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 15, 12, 15); 
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        int row = 0;
        
        // --- Customer Info ---
        lblNameValue = createCustomerValueLabel("N/A"); 
        lblAddressValue = createCustomerValueLabel("N/A"); 
        addLabelAndValue("Customer Name:", lblNameValue, panel, gbc, row++);
        addLabelAndValue("Address:", lblAddressValue, panel, gbc, row++);
        
        // Separator
        row++; 
        
        // --- Bill Details ---
        lblMeterValue = createValueLabel("N/A");
        lblMonthValue = createValueLabel("N/A");
        lblUnitValue = createValueLabel("N/A");
        lblTotalValue = createValueLabel("N/A");
        lblStatusValue = createValueLabel("N/A");
        
        addLabelAndValue("Meter Number:", lblMeterValue, panel, gbc, row++);
        addLabelAndValue("Billing Month:", lblMonthValue, panel, gbc, row++);
        addLabelAndValue("Units Consumed (kWh):", lblUnitValue, panel, gbc, row++);
        addLabelAndValue("TOTAL BILL AMOUNT (Rs):", lblTotalValue, panel, gbc, row++);
        addLabelAndValue("Payment Status:", lblStatusValue, panel, gbc, row++);
        
        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 20)); 
        panel.setBackground(PRIMARY_DARK.brighter());
        panel.setBorder(new EmptyBorder(15, 0, 15, 0)); 
        
        // Main buttons retain larger size for prominence
        btnPrint = createStyledButton("Print Bill", 150, 40); 
        btnPrint.addActionListener(this);
        
        btnCancel = createStyledButton("Cancel", 150, 40);
        btnCancel.addActionListener(this);

        panel.add(btnPrint);
        panel.add(btnCancel);
        return panel;
    }
    
    // --- UI Helper Methods ---
    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl.setForeground(SECONDARY_ACCENT);
        return lbl;
    }
    
    private JTextField createTextField(int columns) {
        JTextField tf = new JTextField(columns);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        tf.setBackground(FIELD_BACKGROUND);
        tf.setForeground(SECONDARY_ACCENT);
        tf.setCaretColor(ACCENT_GOLD);
        tf.setBorder(new LineBorder(ACCENT_GOLD.darker(), 1, true));
        tf.setPreferredSize(new Dimension(160, 30)); 
        return tf;
    }


    private JLabel createValueLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lbl.setForeground(ACCENT_GOLD);
        return lbl;
    }
    
    private JLabel createCustomerValueLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 18)); 
        lbl.setForeground(ACCENT_GOLD.brighter());
        return lbl;
    }


    private void addLabelAndValue(String labelText, JLabel valueLabel, JPanel panel, GridBagConstraints gbc, int row) {
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl.setForeground(SECONDARY_ACCENT);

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
    
    private JComboBox<String> createComboBox(Vector<String> items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        cb.setBackground(FIELD_BACKGROUND);
        cb.setForeground(SECONDARY_ACCENT);
        cb.setBorder(new LineBorder(ACCENT_GOLD.darker(), 1, true));
        cb.setPreferredSize(new Dimension(160, 30)); 
        return cb;
    }

    private JButton createStyledButton(String text, int width, int height) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setBackground(ACCENT_GOLD);
        btn.setForeground(PRIMARY_DARK);
        btn.setFocusPainted(false);
        // MODIFIED: Use the provided smaller dimensions
        btn.setPreferredSize(new Dimension(width, height)); 
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new LineBorder(HOVER_COLOR, 2, true));
        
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
    
    // --- Database/Logic Methods (Unchanged) ---
    private void populateMeterNumbers() {}
    
    private void searchBillDetails() {
        String meterNo = tfMeterNo.getText().trim();
        String month = (String) cbMonth.getSelectedItem();

        if (meterNo.isEmpty()) {
             JOptionPane.showMessageDialog(this, "Please enter a Meter Number.", "Input Error", JOptionPane.ERROR_MESSAGE);
             return;
        }

        if (month.equals("Select Month")) {
            JOptionPane.showMessageDialog(this, "Please select the Billing Month.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        resetDetailsLabels();

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
                
                // 1. Fetch Customer Details
                String customerSql = "SELECT name, address, province FROM customer_details WHERE meter_no = ?";
                try (PreparedStatement ps = conn.prepareStatement(customerSql)) {
                    ps.setString(1, meterNo);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            lblNameValue.setText(rs.getString("name"));
                            lblAddressValue.setText(rs.getString("address") + ", " + rs.getString("province"));
                        } else {
                            lblNameValue.setText("Meter Not Found");
                            lblAddressValue.setText("N/A");
                        }
                    }
                }

                // 2. Fetch Bill Details
                String billSql = "SELECT units_consumed, total_amount, status FROM bill WHERE meter_no = ? AND bill_month = ?";
                try (PreparedStatement ps = conn.prepareStatement(billSql)) {
                    ps.setString(1, meterNo);
                    ps.setString(2, month);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            int units = rs.getInt("units_consumed");
                            double total = rs.getDouble("total_amount");
                            String status = rs.getString("status");

                            lblMeterValue.setText(meterNo);
                            lblMonthValue.setText(month);
                            lblUnitValue.setText(String.valueOf(units));
                            lblTotalValue.setText("Rs. " + String.format("%.2f", total));
                            lblStatusValue.setText(status);
                            
                            // Highlight status
                            if (status.equalsIgnoreCase("Not Paid")) {
                                lblStatusValue.setForeground(DANGER_COLOR);
                            } else {
                                lblStatusValue.setForeground(ACCENT_GOLD.brighter());
                            }
                            
                            btnPrint.setEnabled(true);
                            

                        } else {
                            // Bill not found
                            lblMeterValue.setText(meterNo);
                            lblMonthValue.setText(month);
                            JOptionPane.showMessageDialog(this, "No bill found for " + meterNo + " in " + month + ".", "Not Found", JOptionPane.WARNING_MESSAGE);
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
        lblMeterValue.setText("N/A");
        lblMonthValue.setText("N/A");
        lblUnitValue.setText("N/A");
        lblTotalValue.setText("N/A");
        lblStatusValue.setText("N/A");
        lblStatusValue.setForeground(ACCENT_GOLD);
        btnPrint.setEnabled(false);
        lblNameValue.setText("N/A");
        lblAddressValue.setText("N/A");
    }
    
    // --- Printing Logic (Unchanged) ---
    private void printBill() {
        PrinterJob job = PrinterJob.getPrinterJob();
        
        JPanel centerWrapper = (JPanel) ((BorderLayout)formPanel.getLayout()).getLayoutComponent(formPanel, BorderLayout.CENTER);
        JPanel detailsPanelToPrint = (JPanel) ((BorderLayout)centerWrapper.getLayout()).getLayoutComponent(centerWrapper, BorderLayout.CENTER); 

        job.setPrintable(new BillPrintable(detailsPanelToPrint, lblNameValue.getText()));
        
        boolean doPrint = job.printDialog();
        if (doPrint) {
            try {
                job.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Printing Error: " + ex.getMessage(), "Print Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // --- Printable Class for custom print content (Unchanged) ---
    public class BillPrintable implements Printable {
        private JPanel panelToPrint;
        private String customerName;

        public BillPrintable(JPanel detailsPanel, String name) {
            this.panelToPrint = detailsPanel;
            this.customerName = name;
        }

        @Override
        public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) throws PrinterException {
            if (pageIndex > 0) {
                return NO_SUCH_PAGE;
            }

            Graphics2D g2d = (Graphics2D) graphics;
            g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());

            int originalWidth = panelToPrint.getWidth();
            int originalHeight = panelToPrint.getHeight();

            if (originalWidth <= 0 || originalHeight <= 0) {
                 originalWidth = 600; 
                 originalHeight = 500;
            }

            double scaleX = pageFormat.getImageableWidth() / originalWidth;
            double scaleY = pageFormat.getImageableHeight() / originalHeight;
            double scale = Math.min(scaleX, scaleY);
            
            g2d.scale(scale, scale);
            
            // Header for printout
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Arial", Font.BOLD, (int)(20/scale))); 
            g2d.drawString("ELECTRICITY BILL RECEIPT - " + customerName, 20, 20);
            
            g2d.translate(0, 30/scale); 
            
            // Render the component (the details panel)
            Color originalBg = panelToPrint.getBackground();
            panelToPrint.setBackground(Color.WHITE); 
            panelToPrint.printAll(g2d);
            panelToPrint.setBackground(originalBg); 

            g2d.translate(0, originalHeight + 30);
            g2d.setFont(new Font("Arial", Font.PLAIN, (int)(10/scale)));
            g2d.drawString("Generated: " + new java.util.Date(), 20, 0);


            return PAGE_EXISTS;
        }
    }

    // --- ActionListener implementation (Unchanged) ---
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnCancel) {
            dispose();
            try {
                // Navigate back to Admin Home Page
                Class<?> adminClass = Class.forName("Electricity_Billing_System.Adminhp");
                JFrame adminFrame = (JFrame) adminClass.getDeclaredConstructor().newInstance();
                adminFrame.setVisible(true);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: Could not open Admin Home Page. " + ex.getMessage(), "Navigation Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        } else if (e.getSource() == btnSearch) {
            searchBillDetails();
        } else if (e.getSource() == btnPrint) {
            printBill();
        }
    }
    
    public static void main(String[] args) {
          try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
             // Fallback to default L&F
        }
        SwingUtilities.invokeLater(DepositDetails::new);
    }
}