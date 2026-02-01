package Electricity_Billing_System;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import javax.imageio.ImageIO;
import java.io.IOException;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.border.MatteBorder;
import java.util.Date;
import java.text.SimpleDateFormat;


public class Customerhp extends JFrame {

    // --- Color Palette (Matching Admin Dashboard) ---
    private static final Color PRIMARY_DARK = new Color(25, 25, 25); // Deep Black/Dark Gray
    private static final Color ACCENT_GOLD = new Color(255, 193, 7); // Bright Gold/Amber
    private static final Color SECONDARY_ACCENT = new Color(255, 255, 255); // White for text/contrast
    private static final Color CARD_BACKGROUND = new Color(40, 40, 40); // Slightly lighter than primary dark
    private static final Color OVERLAY_DARK = new Color(0, 0, 0, 150); // Semi-transparent black for text readability
    
    // --- New Colors ---
    private static final Color BENCHMARK_GOOD = new Color(0, 200, 83); 
    private static final Color BENCHMARK_BAD = new Color(255, 23, 68); 
    private static final Color ACCENT_RED = new Color(220, 50, 50); // New color for warnings/late fees

    // --- Database Constants (ADDED) ---
    private static final String DB_URL = "jdbc:mysql://localhost:3306/electricity?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    // --- Image File Paths ---
    private static final String BACKGROUND_IMAGE_PATH = "/iconn/bg1.jpg";
    private static final String LOGO_IMAGE_PATH = "/iconn/logoo.png";
    
    private String customerUsername;

    public Customerhp(String username) {
        this.customerUsername = username;
        setTitle("Customer Dashboard - Electricity Billing System");
        
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        getContentPane().setBackground(PRIMARY_DARK);

        // --- 1. Top Panel (Header) ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_DARK.darker());
        headerPanel.setPreferredSize(new Dimension(1200, 70)); 

        // Logo in Header (Left)
        JLabel lblLogo = createResizedImageLabel(LOGO_IMAGE_PATH, 50, 50);
        
        // Title in Header (Center)
        JLabel lblTitle = new JLabel("  Electricity Billing System Customer Console", JLabel.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblTitle.setForeground(ACCENT_GOLD);

        JPanel titleContainer = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        titleContainer.setBackground(PRIMARY_DARK.darker());
        titleContainer.add(lblLogo);
        titleContainer.add(lblTitle);
        headerPanel.add(titleContainer, BorderLayout.WEST);

        // Welcome Message (Right)
        JLabel lblCustomerName = new JLabel("WELCOME, " + username.toUpperCase() + "  ", JLabel.RIGHT);
        lblCustomerName.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        lblCustomerName.setForeground(SECONDARY_ACCENT);
        headerPanel.add(lblCustomerName, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // --- 2. Main Content Panel (Combined Image and Dashboard Grid) ---
        JPanel mainContentPanel = new JPanel(new BorderLayout(10, 10));
        mainContentPanel.setBackground(PRIMARY_DARK);
        mainContentPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        // 2a. Top Section: Background Image Panel
        JPanel imagePanel = createImagePlaceholder(BACKGROUND_IMAGE_PATH); 
        imagePanel.setPreferredSize(new Dimension(1200, 250));
        mainContentPanel.add(imagePanel, BorderLayout.NORTH);

        // 2b. Bottom Section: Dashboard Grid (4 Columns for better spacing)
        JPanel dashboardGrid = new JPanel(new GridLayout(2, 4, 30, 30)); 
        dashboardGrid.setBackground(PRIMARY_DARK);
        dashboardGrid.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        // --- CUSTOMER MENU ITEMS ---
        
        // Row 1: Core Functionality (4 items)
        dashboardGrid.add(createDashboardItem("Information", ACCENT_GOLD, "ⓘ", e -> showInformationMenu()));
        dashboardGrid.add(createDashboardItem("User / Billing", ACCENT_GOLD, "💰", e -> showBillingMenu())); 
        dashboardGrid.add(createDashboardItem("Consumption Analysis", ACCENT_GOLD, "📈", e -> showConsumptionAnalysis())); 
        dashboardGrid.add(createDashboardItem("Late Fees & PTP", ACCENT_RED, "🚨", e -> showLateFeesApplication())); 

        // Row 2: Secondary Features (4 items)
        dashboardGrid.add(createDashboardItem("Generate Bill", ACCENT_GOLD, "📜", e -> showGenerateBillReportPage()));
        dashboardGrid.add(createDashboardItem("Energy Saving Tips", BENCHMARK_GOOD, "💡", e -> showEnergySavingSuggestions()));
        dashboardGrid.add(createDashboardItem("System Info", SECONDARY_ACCENT, "❓", e -> showAbout())); 
        dashboardGrid.add(createDashboardItem("Logout", SECONDARY_ACCENT, "🔒", e -> logout()));
        
        mainContentPanel.add(dashboardGrid, BorderLayout.CENTER);
        add(mainContentPanel, BorderLayout.CENTER);

        setVisible(true);
    }
    
    // =================================================================
    //                   HELPER METHODS (RESIZED & RESOURCE LOADING)
    // =================================================================

    private JLabel createResizedImageLabel(String path, int width, int height) {
        JLabel label = new JLabel();
        try {
            // Use getResource for classpath loading (recommended for JAR files)
            URL imgURL = getClass().getResource(path);
            if (imgURL != null) {
                ImageIcon originalIcon = new ImageIcon(imgURL);
                Image image = originalIcon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
                label.setIcon(new ImageIcon(image));
            } else {
                // Fallback or error if resource not found
                System.err.println("Resource not found on classpath: " + path);
                label.setText("LOGO"); 
                label.setForeground(ACCENT_GOLD);
                label.setFont(new Font("Segoe UI", Font.BOLD, 18));
            }
        } catch (Exception e) {
            System.err.println("Error loading logo image " + path + ": " + e.getMessage());
            label.setText("LOGO"); 
            label.setForeground(ACCENT_GOLD);
            label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        }
        return label;
    }

    private JPanel createImagePlaceholder(String imagePath) {
        JPanel panel = new JPanel(new BorderLayout()) {
            private Image image;
            {
                try {
                    // Use getResourceAsStream for robust image loading
                    URL imgURL = getClass().getResource(imagePath);
                    if (imgURL != null) {
                        image = ImageIO.read(imgURL);
                    } else {
                        throw new IOException("Resource not found at: " + imagePath);
                    }
                } catch (Exception e) {
                    System.err.println("Background image not found or loaded: " + e.getMessage());
                    setBackground(new Color(50, 50, 50));
                }
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (image != null) {
                    g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
                    g.setColor(OVERLAY_DARK);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };

        JLabel lblTagline = new JLabel("MANAGE YOUR ENERGY, SMARTER.", JLabel.CENTER);
        lblTagline.setFont(new Font("Segoe UI", Font.ITALIC, 24));
        lblTagline.setForeground(SECONDARY_ACCENT);
        lblTagline.setBorder(BorderFactory.createEmptyBorder(90, 0, 0, 0));
        panel.add(lblTagline, BorderLayout.CENTER);
        
        return panel;
    }

    private JPanel createDashboardItem(String text, Color iconColor, String iconText, ActionListener action) {
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setBackground(CARD_BACKGROUND);
        panel.setPreferredSize(new Dimension(280, 200));
        panel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        panel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_GOLD, 3), 
                BorderFactory.createRaisedBevelBorder() 
            )
        );

        JLabel iconLabel = new JLabel(iconText, JLabel.CENTER);
        iconLabel.setFont(new Font("Segoe UI Symbol", Font.BOLD, 70));
        iconLabel.setForeground(iconColor); 
        iconLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
        panel.add(iconLabel, BorderLayout.CENTER);

        JLabel textLabel = new JLabel(text, JLabel.CENTER);
        textLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        textLabel.setForeground(SECONDARY_ACCENT);
        
        JPanel textBar = new JPanel();
        textBar.setBackground(PRIMARY_DARK.brighter());
        textBar.add(textLabel);
        textBar.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        
        panel.add(textBar, BorderLayout.SOUTH);

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                action.actionPerformed(null);
            }

            @Override
            public void mouseEntered(MouseEvent evt) {
                panel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ACCENT_GOLD.brighter(), 5),
                    BorderFactory.createRaisedBevelBorder()
                ));
            }
            @Override
            public void mouseExited(MouseEvent evt) {
                panel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ACCENT_GOLD, 3),
                    BorderFactory.createRaisedBevelBorder()
                ));
            }
        });
        
        return panel;
    }
    
    // =================================================================
    //                 ACTION IMPLEMENTATIONS
    // =================================================================

    private void showInformationMenu() {
        String[] options = {"View Information", "Update Customer Information", "Cancel"};
        int choice = JOptionPane.showOptionDialog(this, 
            "Select an Information Task:", "Information Menu", 
            JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, 
            null, options, options[0]);
            
        if (choice == 0) {
            dispose();
            new ViewCustomerInformation(customerUsername).setVisible(true);
        } else if (choice == 1) {
            dispose();
            new UpdateCustomerInformation(customerUsername).setVisible(true);
        }
    }

    private void showBillingMenu() {
        String[] mainOptions = {"Bill Details", "Pay Bill", "Cancel"};
        int mainChoice = JOptionPane.showOptionDialog(this, 
            "Select a Billing Task:", "User/Billing Menu", 
            JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, 
            null, mainOptions, mainOptions[0]);
            
        if (mainChoice == 0) {
            // Option: Bill Details
            dispose();
            new BillDetails(customerUsername).setVisible(true); 
        } 
        else if (mainChoice == 1) {
            // Option: Pay Bill -> Show Sub-Menu for Payment Type
            String[] paymentOptions = {"Credit Card", "Cash Payment", "Back"};
            int paymentChoice = JOptionPane.showOptionDialog(this,
                "Select Payment Method:", "Payment Selection",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, paymentOptions, paymentOptions[0]);

            if (paymentChoice == 0) {
                // Choice: Credit Card
                dispose();
                new CreditCardPayment(customerUsername).setVisible(true);
            } 
            else if (paymentChoice == 1) {
                // Choice: Cash Payment (Standard PayBill form)
                dispose();
                new PayBill(customerUsername).setVisible(true);
            }
            // If choice is 2 (Back), the dialog simply closes and stays on Customerhp
        }
    }
    
    // *** REMOVED: showReportMenu() ***
    
    // *** NEW ACTION: Energy Saving Suggestions ***
    private void showEnergySavingSuggestions() {
        dispose();
        new EnergySavingSuggestionsPage(customerUsername).setVisible(true);
    }
    
    // *** NEW ACTION: Generate Bill Report ***
    private void showGenerateBillReportPage() {
        dispose();
        // Assuming GenerateBillReportPage takes the username to fetch data
        new GenerateBillReportPage(customerUsername).setVisible(true); 
    }
    
    private void showAbout() {
        new AboutSystemPage(); 
    }

    private void logout() {
        dispose();
       
        new MeterDataRatingPage(customerUsername).setVisible(true);
        // Placeholder for actual login screen: 
        // new Login().setVisible(true);
    }
    
    private void showConsumptionAnalysis() {
        dispose();
        new ConsumptionAnalysisPage(customerUsername).setVisible(true); 
    }
    
    private void showLateFeesApplication() {
        dispose();
        new LateFeeDetails(customerUsername).setVisible(true); // Placeholder/Bridge class
    }

    // =================================================================
    //                 INNER CLASS: CONSUMPTION ANALYSIS PAGE (EXISTING)
    // =================================================================

    private class ConsumptionAnalysisPage extends JFrame {

        private JComboBox<String> cbCategories;
        private JPanel chartPanel;
        private JLabel lblBenchmark;
        private String currentMeterNo;
        private Timer pulseTimer;

        public ConsumptionAnalysisPage(String username) {
            setTitle("Consumption Analysis & Benchmarking");
            setExtendedState(JFrame.MAXIMIZED_BOTH);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            setLayout(new BorderLayout());
            getContentPane().setBackground(PRIMARY_DARK);

            Map<String, String> userDetails = fetchUserDetails(username);
            currentMeterNo = userDetails.getOrDefault("meter_no", "N/A");
            
            // --- Header with Glow Effect ---
            JPanel headerContainer = new JPanel(new BorderLayout());
            headerContainer.setBackground(PRIMARY_DARK);
            headerContainer.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
            
            JLabel header = new JLabel("⚡ Energy Efficiency Benchmarking", JLabel.CENTER);
            header.setFont(new Font("Segoe UI", Font.BOLD, 36));
            header.setForeground(ACCENT_GOLD);
            
            JLabel meterLabel = new JLabel("Meter: " + currentMeterNo, JLabel.CENTER);
            meterLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            meterLabel.setForeground(SECONDARY_ACCENT);
            
            headerContainer.add(header, BorderLayout.CENTER);
            headerContainer.add(meterLabel, BorderLayout.SOUTH);
            add(headerContainer, BorderLayout.NORTH);

            // --- Enhanced Control Panel with Modern Design ---
            JPanel controlPanel = new JPanel(new BorderLayout());
            controlPanel.setBackground(CARD_BACKGROUND);
            controlPanel.setBorder(createModernBorder("SELECT CONSUMPTION CATEGORY", ACCENT_GOLD, 3));

            JPanel controlContent = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 20));
            controlContent.setBackground(CARD_BACKGROUND);

            // Styled Category Dropdown
            JLabel categoryIcon = new JLabel("📊 ", JLabel.CENTER);
            categoryIcon.setFont(new Font("Segoe UI Symbol", Font.BOLD, 28));
            
            String[] categories = {"Select Category", "Domestic (D)", "Commercial (C)", "Industrial (I)", "Religious (R)", "Government (G)"};
            cbCategories = new JComboBox<>(categories);
            cbCategories.setFont(new Font("Segoe UI", Font.BOLD, 16));
            cbCategories.setPreferredSize(new Dimension(250, 40));
            cbCategories.setBackground(PRIMARY_DARK.brighter());
            cbCategories.setForeground(SECONDARY_ACCENT);
            cbCategories.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_GOLD, 2),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
            ));
            cbCategories.addActionListener(e -> updateAnalysis(currentMeterNo));
            
            // Enhanced Benchmark Label with Panel
            JPanel benchmarkPanel = new JPanel(new BorderLayout());
            benchmarkPanel.setBackground(CARD_BACKGROUND.darker());
            benchmarkPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_GOLD.darker(), 2),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
            ));
            benchmarkPanel.setPreferredSize(new Dimension(900, 80));
            
            lblBenchmark = new JLabel("Select a category to view your energy analysis", JLabel.CENTER);
            lblBenchmark.setFont(new Font("Segoe UI", Font.BOLD, 16));
            lblBenchmark.setForeground(SECONDARY_ACCENT);
            benchmarkPanel.add(lblBenchmark, BorderLayout.CENTER);

            controlContent.add(categoryIcon);
            controlContent.add(cbCategories);
            
            controlPanel.add(controlContent, BorderLayout.NORTH);
            controlPanel.add(benchmarkPanel, BorderLayout.CENTER);

            // --- Enhanced Chart Panel with Animated Border ---
            chartPanel = new JPanel(new BorderLayout()) {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    
                    GradientPaint gradient = new GradientPaint(
                        0, 0, CARD_BACKGROUND.darker(),
                        0, getHeight(), CARD_BACKGROUND
                    );
                    g2d.setPaint(gradient);
                    g2d.fillRect(0, 0, getWidth(), getHeight());
                }
            };
            chartPanel.setBackground(CARD_BACKGROUND.darker());
            chartPanel.setBorder(createAnimatedBorder("CONSUMPTION COMPARISON GRAPH", SECONDARY_ACCENT, 3));
            
            JLabel initialMessage = new JLabel("📈 Awaiting category selection...", JLabel.CENTER);
            initialMessage.setFont(new Font("Segoe UI", Font.ITALIC, 20));
            initialMessage.setForeground(SECONDARY_ACCENT.darker());
            chartPanel.add(initialMessage, BorderLayout.CENTER);

            // Main Center Container with padding
            JPanel centerContainer = new JPanel(new BorderLayout(0, 20));
            centerContainer.setBackground(PRIMARY_DARK);
            centerContainer.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
            centerContainer.add(controlPanel, BorderLayout.NORTH);
            centerContainer.add(chartPanel, BorderLayout.CENTER);
            
            add(centerContainer, BorderLayout.CENTER);
            
            // --- Stylish Footer with Back Button ---
            JButton btnBack = new JButton("◄ Back to Dashboard");
            btnBack.setFont(new Font("Segoe UI", Font.BOLD, 18));
            btnBack.setBackground(ACCENT_GOLD);
            btnBack.setForeground(PRIMARY_DARK);
            btnBack.setFocusPainted(false);
            btnBack.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_GOLD.darker(), 2),
                BorderFactory.createEmptyBorder(10, 30, 10, 30)
            ));
            btnBack.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            
            btnBack.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    btnBack.setBackground(ACCENT_GOLD.brighter());
                    btnBack.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ACCENT_GOLD.brighter(), 3),
                        BorderFactory.createEmptyBorder(10, 30, 10, 30)
                    ));
                }
                
                @Override
                public void mouseExited(MouseEvent e) {
                    btnBack.setBackground(ACCENT_GOLD);
                    btnBack.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ACCENT_GOLD.darker(), 2),
                        BorderFactory.createEmptyBorder(10, 30, 10, 30)
                    ));
                }
            });
            
            btnBack.addActionListener(e -> {
                if (pulseTimer != null) pulseTimer.stop();
                dispose();
                new Customerhp(username).setVisible(true);
            });
            
            JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 25));
            footerPanel.setBackground(PRIMARY_DARK);
            footerPanel.setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, ACCENT_GOLD.darker()));
            footerPanel.add(btnBack);
            add(footerPanel, BorderLayout.SOUTH);

            setVisible(true);
        }
        
        // Helper Methods for Analysis Page UI
        private Border createModernBorder(String title, Color color, int thickness) {
            TitledBorder titledBorder = BorderFactory.createTitledBorder(
                BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(color, thickness),
                    BorderFactory.createLineBorder(color.darker(), 1)
                ),
                title,
                TitledBorder.CENTER,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 16),
                color
            );
            return BorderFactory.createCompoundBorder(titledBorder, BorderFactory.createEmptyBorder(15, 15, 15, 15));
        }
        
        private Border createAnimatedBorder(String title, Color color, int thickness) {
            return BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                    BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(color, thickness),
                        BorderFactory.createMatteBorder(2, 2, 2, 2, color.darker())
                    ),
                    title,
                    TitledBorder.CENTER,
                    TitledBorder.TOP,
                    new Font("Segoe UI", Font.BOLD, 18),
                    color
                ),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
            );
        }
        
        private Map<String, String> fetchUserDetails(String username) {
            Map<String, String> details = new HashMap<>();
            String meterNo = "N/A";
            
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
                    String sql = "SELECT meter_number FROM user_table WHERE username = ?";
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, username);
                        ResultSet rs = ps.executeQuery();
                        if (rs.next()) {
                            meterNo = rs.getString("meter_number");
                            details.put("meter_no", meterNo);
                        }
                    }
                    if (!meterNo.equals("N/A")) {
                         String sql2 = "SELECT category FROM meter_info WHERE meter_no = ?";
                         try (PreparedStatement ps2 = conn.prepareStatement(sql2)) {
                             ps2.setString(1, meterNo);
                             ResultSet rs2 = ps2.executeQuery();
                             if (rs2.next()) {
                                 details.put("category", rs2.getString("category"));
                             }
                         }
                    }
                }
            } catch (Exception ex) {
                // System.err.println("DB Error fetching user details: " + ex.getMessage());
            }
            return details;
        }

        private void updateAnalysis(String currentMeterNo) {
            String selectedCategory = (String) cbCategories.getSelectedItem();
            if (selectedCategory == null || selectedCategory.equals("Select Category")) {
                lblBenchmark.setText("Select a category to view your energy analysis");
                lblBenchmark.setForeground(SECONDARY_ACCENT);
                chartPanel.removeAll();
                JLabel emptyMsg = new JLabel("📈 Awaiting category selection...", JLabel.CENTER);
                emptyMsg.setFont(new Font("Segoe UI", Font.ITALIC, 20));
                emptyMsg.setForeground(SECONDARY_ACCENT.darker());
                chartPanel.add(emptyMsg, BorderLayout.CENTER);
                chartPanel.revalidate();
                chartPanel.repaint();
                return;
            }

            // --- Placeholder Data Generation ---
            int userConsumptionKWH = (int) (Math.random() * 500) + 100;
            int benchmarkKWH = (int) (Math.random() * 200) + 250;
            
            if (selectedCategory.contains("Industrial")) {
                 userConsumptionKWH = (int) (Math.random() * 5000) + 1000;
                 benchmarkKWH = (int) (Math.random() * 2000) + 2500;
            } else if (selectedCategory.contains("Commercial")) {
                 userConsumptionKWH = (int) (Math.random() * 2000) + 500;
                 benchmarkKWH = (int) (Math.random() * 1000) + 1500;
            }
            
            // --- Benchmarking Logic ---
            String statusIcon;
            Color statusColor;
            
            if (userConsumptionKWH < benchmarkKWH * 0.9) {
                statusIcon = "✅ ";
                statusColor = BENCHMARK_GOOD;
                lblBenchmark.setText(statusIcon + "EXCELLENT! Usage: " + userConsumptionKWH + " KWH | " + 
                    (benchmarkKWH - userConsumptionKWH) + " KWH below average (" + benchmarkKWH + " KWH)");
            } else if (userConsumptionKWH > benchmarkKWH * 1.1) {
                statusIcon = "⚠️ ";
                statusColor = BENCHMARK_BAD;
                lblBenchmark.setText(statusIcon + "HIGH USAGE: " + userConsumptionKWH + " KWH | " + 
                    (userConsumptionKWH - benchmarkKWH) + " KWH above average (" + benchmarkKWH + " KWH) - Consider reducing");
            } else {
                statusIcon = "👍 ";
                statusColor = ACCENT_GOLD;
                lblBenchmark.setText(statusIcon + "GOOD: Usage " + userConsumptionKWH + " KWH | " + 
                    "Close to average (" + benchmarkKWH + " KWH)");
            }
            
            lblBenchmark.setForeground(statusColor);
            startPulseEffect(lblBenchmark, statusColor);
            
            // --- Enhanced Chart Display ---
            chartPanel.removeAll();
            JPanel chartContent = new JPanel(new BorderLayout(0, 20));
            chartContent.setBackground(CARD_BACKGROUND.darker());
            
            JLabel chartTitle = new JLabel("📊 " + selectedCategory + " Consumption Analysis", JLabel.CENTER);
            chartTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
            chartTitle.setForeground(ACCENT_GOLD);
            chartTitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 15, 0));
            chartContent.add(chartTitle, BorderLayout.NORTH);
            
            JPanel barChart = createEnhancedBarChart(userConsumptionKWH, benchmarkKWH);
            chartContent.add(barChart, BorderLayout.CENTER);
            
            chartPanel.add(chartContent, BorderLayout.CENTER);
            chartPanel.revalidate();
            chartPanel.repaint();
        }
        
        private void startPulseEffect(JLabel label, Color baseColor) {
            if (pulseTimer != null) pulseTimer.stop();
            
            pulseTimer = new Timer(50, new ActionListener() {
                float alpha = 1.0f;
                boolean increasing = false;
                
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (increasing) {
                        alpha += 0.05f;
                        if (alpha >= 1.0f) {
                            alpha = 1.0f;
                            increasing = false;
                        }
                    } else {
                        alpha -= 0.05f;
                        if (alpha <= 0.5f) {
                            alpha = 0.5f;
                            increasing = true;
                        }
                    }
                    
                    int r = (int) (baseColor.getRed() * alpha);
                    int g = (int) (baseColor.getGreen() * alpha);
                    int b = (int) (baseColor.getBlue() * alpha);
                    label.setForeground(new Color(r, g, b));
                }
            });
            pulseTimer.start();
        }
        
        private JPanel createEnhancedBarChart(int userValue, int avgValue) {
            JPanel chart = new JPanel(new GridLayout(1, 2, 80, 0));
            chart.setBackground(CARD_BACKGROUND.darker());
            chart.setBorder(BorderFactory.createEmptyBorder(30, 100, 50, 100));

            int maxValue = Math.max(userValue, avgValue) * 11 / 10;
            
            chart.add(createEnhancedBar("Your Usage", userValue, maxValue, BENCHMARK_GOOD, "👤"));
            chart.add(createEnhancedBar("Category Average", avgValue, maxValue, ACCENT_GOLD, "👥"));
            
            return chart;
        }
        
        private JPanel createEnhancedBar(String label, int value, int maxValue, Color color, String icon) {
            JPanel container = new JPanel(new BorderLayout(0, 15));
            container.setBackground(CARD_BACKGROUND.darker());
            container.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 2),
                BorderFactory.createEmptyBorder(15, 10, 15, 10)
            ));

            JPanel barComponent = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    
                    int chartHeight = getHeight();
                    int chartWidth = getWidth();
                    double normalizedValue = (double) value / maxValue;
                    int barHeight = (int) (chartHeight * normalizedValue);
                    
                    // Draw shadow
                    g2d.setColor(new Color(0, 0, 0, 80));
                    g2d.fillRoundRect(5, chartHeight - barHeight + 5, chartWidth - 10, barHeight, 15, 15);
                    
                    // Draw gradient bar
                    GradientPaint gradient = new GradientPaint(
                        0, chartHeight - barHeight, color.brighter(),
                        0, chartHeight, color.darker()
                    );
                    g2d.setPaint(gradient);
                    g2d.fillRoundRect(0, chartHeight - barHeight, chartWidth - 10, barHeight, 15, 15);
                    
                    // Draw border
                    g2d.setColor(color.brighter());
                    g2d.setStroke(new BasicStroke(3));
                    g2d.drawRoundRect(0, chartHeight - barHeight, chartWidth - 10, barHeight, 15, 15);
                    
                    // Draw value on top with background
                    g2d.setColor(new Color(0, 0, 0, 150));
                    g2d.fillRoundRect(10, chartHeight - barHeight - 40, chartWidth - 30, 35, 10, 10);
                    
                    g2d.setColor(SECONDARY_ACCENT);
                    g2d.setFont(new Font("Segoe UI", Font.BOLD, 22));
                    String valStr = value + " KWH";
                    int strWidth = g2d.getFontMetrics().stringWidth(valStr);
                    g2d.drawString(valStr, (chartWidth - strWidth) / 2, chartHeight - barHeight - 15);
                }
            };
            barComponent.setBackground(CARD_BACKGROUND.darker());
            barComponent.setPreferredSize(new Dimension(120, 400));

            JLabel iconLabel = new JLabel(icon, JLabel.CENTER);
            iconLabel.setFont(new Font("Segoe UI Symbol", Font.BOLD, 32));
            iconLabel.setForeground(color);
            
            JLabel lbl = new JLabel("<html><center>" + label + "</center></html>", JLabel.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
            lbl.setForeground(SECONDARY_ACCENT);
            
            JPanel labelPanel = new JPanel(new BorderLayout(0, 5));
            labelPanel.setBackground(CARD_BACKGROUND.darker());
            labelPanel.add(iconLabel, BorderLayout.NORTH);
            labelPanel.add(lbl, BorderLayout.CENTER);
            
            container.add(barComponent, BorderLayout.CENTER);
            container.add(labelPanel, BorderLayout.SOUTH);

            return container;
        }
    }


    // =================================================================
    //                 INNER CLASS: ABOUT SYSTEM PAGE (EXISTING)
    // =================================================================
    
    private class AboutSystemPage extends JFrame {
        
        private static final String SYSTEM_NAME = "Electricity Billing System v1.0";
        private static final String EMAIL = "support@ebs.com";
        private static final String CONTACT_NUMBER = "+1 (555) 123-4567";
        private static final String WEBSITE = "https://www.google.com"; 

        public AboutSystemPage() {
            setTitle("About " + SYSTEM_NAME);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            setLayout(new BorderLayout());
            getContentPane().setBackground(PRIMARY_DARK);

            setExtendedState(JFrame.MAXIMIZED_BOTH);
            
            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            int windowWidth = (int) screenSize.getWidth();

            // --- Header Panel ---
            JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
            headerPanel.setBackground(PRIMARY_DARK.darker());
            headerPanel.setPreferredSize(new Dimension(windowWidth, 60));

            JLabel headerLabel = new JLabel("About Our System", JLabel.CENTER);
            headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
            headerLabel.setForeground(ACCENT_GOLD);
            headerPanel.add(headerLabel);
            add(headerPanel, BorderLayout.NORTH);

            // --- Main Content Panel ---
            JPanel contentPanel = new JPanel();
            contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
            contentPanel.setBackground(PRIMARY_DARK);
            contentPanel.setBorder(BorderFactory.createEmptyBorder(50, 150, 50, 150)); 

            // System Description
            addDetailPanel(contentPanel, "System Overview", 
                "<html><p style='width: 700px; text-align: center; color: white; line-height: 1.6; font-size: 18px;'>The **Electricity Billing System** is a robust administrative console designed to streamline the management of customer accounts, electricity usage calculations, and deposit tracking. It provides a professional and efficient platform for all energy billing operations, ensuring **accuracy and accountability** in power consumption management.</p></html>");

            // Contact Details
            addDetailPanel(contentPanel, "Contact Information", 
                "<html><p style='color: white; text-align: center; font-size: 18px;'>" + 
                "<b>Email (Support):</b> <span style='color: " + toHex(ACCENT_GOLD) + ";'>" + EMAIL + "</span><br>" +
                "<b>Contact Number:</b> <span style='color: " + toHex(ACCENT_GOLD) + ";'>" + CONTACT_NUMBER + "</span><br>" +
                "<b>Official Website:</b> <a href=\"" + WEBSITE + "\" style='color: " + toHex(ACCENT_GOLD) + ";'>Click Here to Visit " + WEBSITE + "</a>" +
                "</p></html>");
            
            // --- Footer / Close Button ---
            JButton closeButton = new JButton("Close Window");
            closeButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
            closeButton.setBackground(ACCENT_GOLD);
            closeButton.setForeground(PRIMARY_DARK);
            closeButton.setFocusPainted(false);
            closeButton.addActionListener(e -> dispose());
            
            contentPanel.add(Box.createVerticalGlue());
            
            JPanel buttonContainer = new JPanel(new FlowLayout(FlowLayout.CENTER));
            buttonContainer.setBackground(PRIMARY_DARK);
            buttonContainer.add(closeButton);
            
            contentPanel.add(buttonContainer);
            contentPanel.add(Box.createVerticalStrut(20)); 

            JScrollPane scrollPane = new JScrollPane(contentPanel);
            scrollPane.setBorder(BorderFactory.createEmptyBorder());
            scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);
            add(scrollPane, BorderLayout.CENTER);
            
            setVisible(true);
        }

        private String toHex(Color color) {
            return String.format("#%06X", (0xFFFFFF & color.getRGB()));
        }

        private void addDetailPanel(JPanel parent, String title, String contentHtml) {
            JPanel detailPanel = createInteractivePanel(title, CARD_BACKGROUND);
            detailPanel.setLayout(new BoxLayout(detailPanel, BoxLayout.Y_AXIS));
            detailPanel.setAlignmentX(Component.CENTER_ALIGNMENT); 
            
            JEditorPane editorPane = new JEditorPane("text/html", contentHtml);
            editorPane.setEditable(false);
            editorPane.setOpaque(false);
            editorPane.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
            editorPane.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            editorPane.setBackground(CARD_BACKGROUND);
            editorPane.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
            
            editorPane.addHyperlinkListener(e -> {
                if (e.getEventType() == javax.swing.event.HyperlinkEvent.EventType.ACTIVATED) {
                    openWebpage(e.getURL().toString());
                }
            });

            detailPanel.add(editorPane);
            parent.add(detailPanel);
            parent.add(Box.createVerticalStrut(40)); 
        }

        private JPanel createInteractivePanel(String title, Color bgColor) {
            JPanel panel = new JPanel(new BorderLayout()); 
            panel.setBackground(bgColor);
            panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_GOLD, 3), 
                BorderFactory.createRaisedBevelBorder()
            ));
            panel.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel titleLabel = new JLabel("<html><b>" + title + "</b></html>", JLabel.CENTER);
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24)); 
            titleLabel.setForeground(ACCENT_GOLD);
            titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

            JPanel titleBar = new JPanel(new FlowLayout(FlowLayout.CENTER));
            titleBar.setBackground(PRIMARY_DARK.brighter());
            titleBar.add(titleLabel);
            panel.add(titleBar, BorderLayout.NORTH); 
            
            return panel;
        }

        private void openWebpage(String urlString) {
            try {
                if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                    Desktop.getDesktop().browse(new URI(urlString));
                } else {
                    JOptionPane.showMessageDialog(this, "Your system does not support opening links automatically.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (IOException | URISyntaxException e) {
                JOptionPane.showMessageDialog(this, "Failed to open link: " + urlString + "\nError: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Customerhp("TEST_USER"));
    }
}