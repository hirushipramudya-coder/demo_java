package Electricity_Billing_System;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL; 

public class Adminhp extends JFrame {

    // --- Color Palette (Black, Gold/Yellow, White) ---
    private static final Color PRIMARY_DARK = new Color(25, 25, 25); // Deep Black/Dark Gray
    private static final Color ACCENT_GOLD = new Color(255, 193, 7); // Bright Gold/Amber
    private static final Color SECONDARY_ACCENT = new Color(255, 255, 255); // White for text/contrast
    private static final Color CARD_BACKGROUND = new Color(40, 40, 40); // Slightly lighter than primary dark
    private static final Color OVERLAY_DARK = new Color(0, 0, 0, 150); // Semi-transparent black for text readability

    // --- Image File Paths (Update these paths relative to your compiled classes) ---
    private static final String BACKGROUND_IMAGE_PATH = "/iconn/log.jpeg"; 
    private static final String LOGO_IMAGE_PATH = "/iconn/logoo.png"; 

    public Adminhp() {
        setTitle("Admin Dashboard - Electricity Billing System");
        
       
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        

        setDefaultCloseOperation(EXIT_ON_CLOSE); 
        setLayout(new BorderLayout());
        
        getContentPane().setBackground(PRIMARY_DARK);

        // --- 1. Top Panel (Header - Black background, Gold text) ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_DARK.darker());
        headerPanel.setPreferredSize(new Dimension(1200, 70));

        // Logo in Header (Left)
        JLabel lblLogo = createResizedImageLabel(LOGO_IMAGE_PATH, 50, 50);
        
        // Title in Header (Center)
        JLabel lblTitle = new JLabel("  Electricity Billing System Admin Console", JLabel.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblTitle.setForeground(ACCENT_GOLD);

        JPanel titleContainer = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        titleContainer.setBackground(PRIMARY_DARK.darker());
        titleContainer.add(lblLogo);
        titleContainer.add(lblTitle);
        headerPanel.add(titleContainer, BorderLayout.WEST);


        JLabel lblAdminName = new JLabel("WELCOME ADMIN  ", JLabel.RIGHT);
        lblAdminName.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        lblAdminName.setForeground(SECONDARY_ACCENT);
        headerPanel.add(lblAdminName, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // --- 2. Main Content Panel (Combined Image and Dashboard Grid) ---
        JPanel mainContentPanel = new JPanel(new BorderLayout(10, 10));
        mainContentPanel.setBackground(PRIMARY_DARK);
        mainContentPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        // 2a. Top Section: Background Image Panel
        JPanel imagePanel = createImagePlaceholder(BACKGROUND_IMAGE_PATH); 
        imagePanel.setPreferredSize(new Dimension(1200, 250));
        mainContentPanel.add(imagePanel, BorderLayout.NORTH);

        // 2b. Bottom Section: Dashboard Grid
        JPanel dashboardGrid = new JPanel(new GridLayout(2, 3, 30, 30)); 
        dashboardGrid.setBackground(PRIMARY_DARK);
        dashboardGrid.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        // Master Menu Items (Primary Gold Accent)
        dashboardGrid.add(createDashboardItem("Add New Customer", ACCENT_GOLD, "👤+", e -> openAddCustomer()));
        
        // Customer Details
        dashboardGrid.add(createDashboardItem("Customer Details", ACCENT_GOLD, "👥", e -> showCustomerMenu())); 
        
        dashboardGrid.add(createDashboardItem("Calculate Electricity", ACCENT_GOLD, "🧮", e -> openCalculateBill())); 
        
        // Utility / About / Logout Items (Secondary White/Gold Accent)
        dashboardGrid.add(createDashboardItem("Deposit Details", SECONDARY_ACCENT, "💳", e -> openDepositDetails()));
        
        // 🌟 MODIFIED: Replaced Utility Tools with Pay Bill
        dashboardGrid.add(createDashboardItem("Pay Bill", ACCENT_GOLD, "💰", e -> showPayBillMenu()));
        
        dashboardGrid.add(createDashboardItem("System & Logout", SECONDARY_ACCENT, "🔒", e -> showAboutAndLogout()));
        
        mainContentPanel.add(dashboardGrid, BorderLayout.CENTER);
        add(mainContentPanel, BorderLayout.CENTER);

        setVisible(true);
    }
    
    // =================================================================
    //         HELPER METHODS (RESIZED & RESOURCE LOADING)
    // =================================================================

    /**
     * Creates a JLabel containing a resized image. Used for the logo.
     */
    private JLabel createResizedImageLabel(String path, int width, int height) {
        JLabel label = new JLabel();
        try {
            URL imgURL = getClass().getResource(path);
            if (imgURL != null) {
                ImageIcon originalIcon = new ImageIcon(imgURL);
                Image image = originalIcon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
                label.setIcon(new ImageIcon(image));
            } else {
                 throw new IOException("Resource not found: " + path);
            }
        } catch (Exception e) {
            System.err.println("Error loading logo image " + path + ": " + e.getMessage());
            label.setText("LOGO"); // Fallback text
            label.setForeground(ACCENT_GOLD);
            label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        }
        return label;
    }

    /**
     * Creates the panel with the main dashboard background image.
     */
    private JPanel createImagePlaceholder(String imagePath) {
        JPanel panel = new JPanel(new BorderLayout()) {
            private Image image;
            {
                try {
                    URL imgURL = getClass().getResource(imagePath);
                     if (imgURL != null) {
                         ImageIcon icon = new ImageIcon(imgURL); 
                         image = icon.getImage();
                     } else {
                         throw new IOException("Resource not found: " + imagePath);
                     }
                } catch (Exception e) {
                    System.err.println("Background image not found or loaded: " + e.getMessage());
                    // Fallback to solid dark background
                    setBackground(new Color(50, 50, 50)); 
                }
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (image != null) {
                    // Draw image to fill the component area
                    g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
                    // Draw semi-transparent overlay
                    g.setColor(OVERLAY_DARK);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };

        // Add a motivational text/tagline on the image overlay (optional)
        JLabel lblTagline = new JLabel("POWERING THE FUTURE OF ENERGY MANAGEMENT", JLabel.CENTER);
        lblTagline.setFont(new Font("Segoe UI", Font.ITALIC, 24));
        lblTagline.setForeground(SECONDARY_ACCENT);
        lblTagline.setBorder(BorderFactory.createEmptyBorder(90, 0, 0, 0));
        panel.add(lblTagline, BorderLayout.CENTER);
        
        return panel;
    }

    /**
     * Creates a visually powerful, interactive dashboard tile.
     */
    private JPanel createDashboardItem(String text, Color iconColor, String iconText, ActionListener action) {
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setBackground(CARD_BACKGROUND);
        panel.setPreferredSize(new Dimension(280, 200));
        panel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        // Border for 3D and Gold accent
        panel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_GOLD, 3), 
                BorderFactory.createRaisedBevelBorder() 
            )
        );

        // Icon area (using large unicode characters for simplicity)
        JLabel iconLabel = new JLabel(iconText, JLabel.CENTER);
        iconLabel.setFont(new Font("Segoe UI Symbol", Font.BOLD, 70));
        iconLabel.setForeground(iconColor); 
        iconLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
        panel.add(iconLabel, BorderLayout.CENTER);

        // Text area (Bottom Bar Style)
        JLabel textLabel = new JLabel(text, JLabel.CENTER);
        textLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        textLabel.setForeground(SECONDARY_ACCENT);
        
        JPanel textBar = new JPanel();
        textBar.setBackground(PRIMARY_DARK.brighter()); 
        textBar.add(textLabel);
        textBar.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        
        panel.add(textBar, BorderLayout.SOUTH);

        // Action Listener (makes the whole tile clickable)
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                action.actionPerformed(null);
            }

            // Interactive Hover Effect: Gold glow on hover
            @Override
            public void mouseEntered(MouseEvent evt) {
                panel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ACCENT_GOLD.brighter(), 5), // Thicker glow on hover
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
    //          ACTION IMPLEMENTATIONS
    // =================================================================

    /**
     * Hides AdminHP and opens NewCustomer.
     */
    private void openAddCustomer() {
        try {
            this.setVisible(false); 
            // The class name must match your file name exactly
            new NewCustomer().setVisible(true); 
        } catch (Exception e) {
            this.setVisible(true); 
            JOptionPane.showMessageDialog(this, "Error opening New Customer page: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    /**
     * Displays a menu for Customer Details options.
     */
    private void showCustomerMenu() {
        String[] options = {"Show Customer Details", "Update Customer Details", "Cancel"};
        int choice = JOptionPane.showOptionDialog(this, 
            "Select a Customer Task:", "Customer Details Menu", 
            JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, 
            null, options, options[0]);
            
        if (choice == 0) {
            // Option 1: Show Customer Details
            viewCustomerDetails();
        } else if (choice == 1) {
            // Option 2: Update Customer Details
            updateCustomerDetails();
        }
    }

    /**
     * Action for viewing customer details. (Former openCustomerDetails logic)
     */
    private void viewCustomerDetails() {
        try {
            this.setVisible(false);
            // Assuming ViewCustomerDetails is the frame for showing details
            new ViewCustomerDetails().setVisible(true); 
        } catch (Exception e) {
            this.setVisible(true);
            JOptionPane.showMessageDialog(this, "Error opening View Customer Details page: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    /**
     * Action for updating customer details. (Placeholder - You need to create the UpdateCustomerDetails class)
     */
    private void updateCustomerDetails() {
        try {
            this.setVisible(false);
            // Assuming the Admin update class is named UpdateCustomerDetailsAdmin
            // This is the class you created in the previous interaction
            // *** NOTE: Change "UpdateCustomer" to "UpdateCustomerDetailsAdmin"
            // The argument "Admin" is the username/context passed to the constructor.
            new UpdateCustomer("Admin").setVisible(true);
        } catch (NoClassDefFoundError e) {
            this.setVisible(true);
            JOptionPane.showMessageDialog(this, "Error: The 'UpdateCustomerDetailsAdmin' class was not found. Please create or rename this file.", "Missing Class Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            this.setVisible(true);
            JOptionPane.showMessageDialog(this, "Error opening Update Customer Details page: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }


    /**
     * Hides AdminHP and opens CalculateBill.
     */
    private void openCalculateBill() {
        try {
            this.setVisible(false); 
            // The class name must match your file name exactly
            new CalculateBill().setVisible(true);
        } catch (Exception e) {
            this.setVisible(true); 
            JOptionPane.showMessageDialog(this, "Error opening Calculate Bill page: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    /**
     * Hides AdminHP and opens DepositDetails.
     */
    private void openDepositDetails() {
        try {
            this.setVisible(false); 
            // The class name must match your file name exactly
            new DepositDetails().setVisible(true); 
        } catch (Exception e) {
            this.setVisible(true);
            JOptionPane.showMessageDialog(this, "Error opening Deposit Details page: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    // 🌟 MODIFIED METHOD: Removed Credit Card option
    private void showPayBillMenu() {
        String[] options = {"Cash Payment", "Cancel"};
        int choice = JOptionPane.showOptionDialog(this, 
            "Select Payment Method:", "Pay Bill Menu", 
            JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, 
            null, options, options[0]);
            
        if (choice == 0) {
            openCashPayment();
        }
    }

    // This method is now unused by the menu but kept to maintain class structure
    private void openCreditCardPayment() {
        try {
            this.setVisible(false); 
            new CreditCardPayment("Admin").setVisible(true);
        } catch (NoClassDefFoundError e) {
            this.setVisible(true); 
            JOptionPane.showMessageDialog(this, "Error: The 'CreditCardPayment' class was not found.", "Missing Class Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            this.setVisible(true);
            JOptionPane.showMessageDialog(this, "Error opening Credit Card Payment page: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 🌟 NEW METHOD: Opens Cash Payment page
    private void openCashPayment() {
        try {
            this.setVisible(false); 
            // *** NOTE: You must create a class named CashPayment for this to work ***
            // You will need to implement database connectivity in this class.
            new CashPayment().setVisible(true); 
        } catch (NoClassDefFoundError e) {
            this.setVisible(true); 
            JOptionPane.showMessageDialog(this, "Error: The 'CashPayment' class was not found. Please create this file.", "Missing Class Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            this.setVisible(true);
            JOptionPane.showMessageDialog(this, "Error opening Cash Payment page: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void showAboutAndLogout() {
        String[] options = {"About System", "Logout", "Cancel"};
        int choice = JOptionPane.showOptionDialog(this, 
            "Select an action:", "System Menu", 
            JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, 
            null, options, options[0]);
            
        if (choice == 0) {
            showAbout();
        } else if (choice == 1) {
            logout();
        }
    }

    private void showAbout() {
        new AboutSystemPage(); 
    }

    private void logout() {
        // Use dispose() here as the user is permanently leaving this frame
        dispose(); 
        new Login().setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Adminhp::new);
    }

    
    /**
     * Inner Class for the Interactive About System Page.
     */
    private class AboutSystemPage extends JFrame {
        
        // System Details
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
            
            int windowWidth = 1; 
            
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

        /** Converts Color to Hex string for use in HTML links. */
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

        // --- Helper Methods for Opening Links/Files ---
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
}