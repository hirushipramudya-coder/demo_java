package Electricity_Billing_System;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.awt.image.BufferedImage;
import java.awt.image.BufferedImageOp;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import javax.imageio.ImageIO;

public class CreditCardPayment extends JFrame implements ActionListener {

    // --- Color Palette ---
    private static final Color PRIMARY_DARK = new Color(25, 25, 25);
    private static final Color ACCENT_GOLD = new Color(255, 193, 7);
    private static final Color SECONDARY_ACCENT = new Color(255, 255, 255);
    private static final Color FIELD_BACKGROUND = new Color(60, 60, 60);
    private static final Color DISPLAY_VALUE_COLOR = new Color(255, 255, 255);
    private static final Color DISPLAY_BG_COLOR = new Color(35, 35, 35);
    private static final Color DISABLED_BG_COLOR = new Color(50, 50, 50); 
    private static final Color WEB_BACKGROUND_OVERLAY = new Color(0, 0, 0, 150); 

    // --- Database Constants ---
    private static final String DB_URL = "jdbc:mysql://localhost:3306/electricity?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    // --- Form Components ---
    private JTextField tfMeterNumber;
    private JLabel lblNameValue, lblBillAmountValue;
    private JComboBox<String> cbBillMonth;
    private JTextField tfCardNumber, tfCardholderName, tfExpiryMonth, tfExpiryYear, tfCVV;
    private JButton btnSearch, btnPay, btnCancel;

    // --- Data Holders ---
    private Map<String, Double> pendingBills;
    private String currentMeterNumber = null;
    private String customerUsername; // Added to track user
    
    // --- Image Fields ---
    private BufferedImage backgroundImage;
    private BufferedImage blurredImage;
    private static final String BACKGROUND_IMAGE_PATH = "/ICT414/src/iconn/bg1.jpg"; 


    public CreditCardPayment(String customerUsername) {
        this.customerUsername = customerUsername; // Initialize username
        setTitle("Customer Console - Credit Card Payment Processing");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        loadAndBlurImage();
        
        JPanel backgroundPanel = createBackgroundPanel();
        backgroundPanel.setLayout(new GridBagLayout()); 
        
        JPanel formContainer = createFormContainerPanel();
        backgroundPanel.add(formContainer); 
        
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(backgroundPanel, BorderLayout.CENTER);

        setPaymentControlsEnabled(false);

        setVisible(true);
    }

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
            }
        } catch (Exception e) {
            System.err.println("Error loading background image: " + e.getMessage());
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
                    g.setColor(PRIMARY_DARK);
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

    private JPanel createFormContainerPanel() {
        JPanel formContainer = new JPanel(new BorderLayout(0, 20));
        formContainer.setPreferredSize(new Dimension(1100, 650));
        formContainer.setBackground(PRIMARY_DARK);
        formContainer.setBorder(
            BorderFactory.createCompoundBorder(
                new LineBorder(ACCENT_GOLD, 3, true),
                new EmptyBorder(25, 35, 25, 35)
            )
        );

        JLabel lblHeader = new JLabel("Process Credit Card Payment", JLabel.CENTER);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblHeader.setForeground(ACCENT_GOLD);
        formContainer.add(lblHeader, BorderLayout.NORTH);

        JPanel centerWrapper = new JPanel(new BorderLayout(0, 20));
        centerWrapper.setBackground(PRIMARY_DARK);
        centerWrapper.add(createSearchPanel(), BorderLayout.NORTH);

        JPanel splitPanel = new JPanel(new GridLayout(1, 2, 40, 0));
        splitPanel.setBackground(PRIMARY_DARK);
        splitPanel.add(createBillDetailsPanel());
        splitPanel.add(createCardDetailsPanel());
        centerWrapper.add(splitPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 50, 10));
        buttonPanel.setBackground(PRIMARY_DARK);

        btnPay = createStyledButton("Process Card Payment");
        btnCancel = createStyledButton("Cancel/Back");

        btnPay.addActionListener(this);
        btnCancel.addActionListener(this);

        buttonPanel.add(btnPay);
        buttonPanel.add(btnCancel);

        centerWrapper.add(buttonPanel, BorderLayout.SOUTH);
        formContainer.add(centerWrapper, BorderLayout.CENTER);

        return formContainer;
    }

    private JPanel createSearchPanel() {
        JPanel searchWrapper = new JPanel(new GridBagLayout());
        searchWrapper.setBackground(PRIMARY_DARK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);

        gbc.gridx = 0; gbc.gridy = 0;
        searchWrapper.add(createStyledLabel("Meter Number:"), gbc);

        tfMeterNumber = createTextField(true);
        tfMeterNumber.setPreferredSize(new Dimension(200, 35));
        gbc.gridx = 1; gbc.gridy = 0;
        searchWrapper.add(tfMeterNumber, gbc);

        btnSearch = createStyledButton("Search Bills");
        btnSearch.setPreferredSize(new Dimension(130, 35));
        btnSearch.addActionListener(this);
        gbc.gridx = 2; gbc.gridy = 0;
        searchWrapper.add(btnSearch, gbc);

        return searchWrapper;
    }

    private JPanel createBillDetailsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(PRIMARY_DARK);
        panel.setBorder(new LineBorder(ACCENT_GOLD.darker().darker(), 1, true));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(createSeparator("Bill Details"), gbc);

        lblNameValue = createDisplayLabel();
        addLabelAndComponent("Customer Name:", lblNameValue, panel, gbc, 1);

        cbBillMonth = createComboBox();
        cbBillMonth.addActionListener(e -> updateBillAmountDisplay());
        cbBillMonth.setEnabled(false);
        addLabelAndComponent("Select Bill Month:", cbBillMonth, panel, gbc, 2);

        lblBillAmountValue = createDisplayLabel();
        lblBillAmountValue.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblBillAmountValue.setForeground(ACCENT_GOLD.brighter());
        lblBillAmountValue.setBackground(new Color(50, 50, 50));
        addLabelAndComponent("Amount Due (Rs.):", lblBillAmountValue, panel, gbc, 3);

        return panel;
    }

    private JPanel createCardDetailsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(PRIMARY_DARK);
        panel.setBorder(new LineBorder(ACCENT_GOLD.darker().darker(), 1, true));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 4;
        panel.add(createSeparator("Credit Card Information"), gbc);

        tfCardNumber = createTextField(true);
        addLabelAndComponentExtended("Card Number:", tfCardNumber, panel, gbc, 1, 4);

        tfCardholderName = createTextField(true);
        addLabelAndComponentExtended("Cardholder Name:", tfCardholderName, panel, gbc, 2, 4);

        tfExpiryMonth = createTextField(true);
        tfExpiryMonth.setPreferredSize(new Dimension(60, 35));
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 1;
        panel.add(createStyledLabel("Exp. Month:"), gbc);
        gbc.gridx = 1; panel.add(tfExpiryMonth, gbc);

        tfExpiryYear = createTextField(true);
        tfExpiryYear.setPreferredSize(new Dimension(60, 35));
        gbc.gridx = 2; panel.add(createStyledLabel("Year:"), gbc);
        gbc.gridx = 3; panel.add(tfExpiryYear, gbc);

        tfCVV = createTextField(true);
        tfCVV.setPreferredSize(new Dimension(80, 35));
        addLabelAndComponentExtended("CVV:", tfCVV, panel, gbc, 4, 4);

        return panel;
    }

    private JComboBox<String> createComboBox() {
        JComboBox<String> cb = new JComboBox<>();
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        cb.setBackground(FIELD_BACKGROUND);
        cb.setForeground(SECONDARY_ACCENT);
        cb.setBorder(new LineBorder(ACCENT_GOLD.darker(), 2, true));
        return cb;
    }

    private JLabel createStyledLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl.setForeground(SECONDARY_ACCENT);
        return lbl;
    }

    private JTextField createTextField(boolean isEditable) {
        JTextField tf = new JTextField(20);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        tf.setBackground(FIELD_BACKGROUND);
        tf.setForeground(SECONDARY_ACCENT);
        tf.setEditable(isEditable);
        tf.setBorder(new LineBorder(ACCENT_GOLD.darker(), 2, true));
        return tf;
    }

    private JLabel createDisplayLabel() {
        JLabel lbl = new JLabel("---");
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lbl.setForeground(DISPLAY_VALUE_COLOR);
        lbl.setBackground(DISPLAY_BG_COLOR);
        lbl.setOpaque(true);
        lbl.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 5));
        lbl.setPreferredSize(new Dimension(280, 35));
        return lbl;
    }

    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setForeground(PRIMARY_DARK);
        btn.setBackground(ACCENT_GOLD);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel createSeparator(String title) {
        JPanel sepPanel = new JPanel(new BorderLayout());
        sepPanel.setBackground(PRIMARY_DARK);
        JLabel titleLabel = new JLabel("  " + title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(ACCENT_GOLD);
        sepPanel.add(titleLabel, BorderLayout.WEST);
        return sepPanel;
    }

    private void addLabelAndComponent(String labelText, JComponent component, JPanel panel, GridBagConstraints gbc, int row) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        panel.add(createStyledLabel(labelText), gbc);
        gbc.gridx = 1; panel.add(component, gbc);
    }

    private void addLabelAndComponentExtended(String labelText, JComponent component, JPanel panel, GridBagConstraints gbc, int row, int totalCols) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        panel.add(createStyledLabel(labelText), gbc);
        gbc.gridx = 1; gbc.gridwidth = totalCols - 1;
        panel.add(component, gbc);
    }

    private void resetAndDisableFields() {
        lblNameValue.setText("---");
        lblBillAmountValue.setText("---");
        cbBillMonth.removeAllItems();
        tfCardNumber.setText("");
        tfCardholderName.setText("");
        tfExpiryMonth.setText("");
        tfExpiryYear.setText("");
        tfCVV.setText("");
        setPaymentControlsEnabled(false);
        currentMeterNumber = null;
        pendingBills = null;
    }

    private void setPaymentControlsEnabled(boolean enabled) {
        Color bg = enabled ? FIELD_BACKGROUND : DISABLED_BG_COLOR;
        cbBillMonth.setEnabled(enabled);
        cbBillMonth.setBackground(bg);
        tfCardNumber.setEditable(enabled); tfCardNumber.setBackground(bg);
        tfCardholderName.setEditable(enabled); tfCardholderName.setBackground(bg);
        tfExpiryMonth.setEditable(enabled); tfExpiryMonth.setBackground(bg);
        tfExpiryYear.setEditable(enabled); tfExpiryYear.setBackground(bg);
        tfCVV.setEditable(enabled); tfCVV.setBackground(bg);
        btnPay.setEnabled(enabled && (cbBillMonth.getSelectedIndex() > 0));
        tfMeterNumber.setEditable(!enabled);
        btnSearch.setEnabled(!enabled);
    }

    private void updateBillAmountDisplay() {
        String selectedMonth = (String) cbBillMonth.getSelectedItem();
        if (selectedMonth != null && !selectedMonth.equals("-- Select Month --") && pendingBills != null) {
            Double amount = pendingBills.get(selectedMonth);
            if (amount != null) {
                lblBillAmountValue.setText(String.format("Rs. %.2f", amount));
                setPaymentControlsEnabled(true);
                return;
            }
        }
        lblBillAmountValue.setText("---");
        setPaymentControlsEnabled(false);
    }

    private void searchBill() {
        String meterNumber = tfMeterNumber.getText().trim();
        if (meterNumber.isEmpty()) return;
        resetAndDisableFields();
        currentMeterNumber = meterNumber;
        pendingBills = new HashMap<>();
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            PreparedStatement ps = conn.prepareStatement("SELECT name FROM customer_details WHERE meter_no = ?");
            ps.setString(1, meterNumber);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                lblNameValue.setText(rs.getString("name"));
                PreparedStatement psBill = conn.prepareStatement("SELECT bill_month, total_amount FROM bill WHERE meter_no = ? AND status = 'Not Paid'");
                psBill.setString(1, meterNumber);
                ResultSet rsBill = psBill.executeQuery();
                cbBillMonth.addItem("-- Select Month --");
                while (rsBill.next()) {
                    pendingBills.put(rsBill.getString("bill_month"), rsBill.getDouble("total_amount"));
                    cbBillMonth.addItem(rsBill.getString("bill_month"));
                }
                cbBillMonth.setEnabled(true);
            } else {
                JOptionPane.showMessageDialog(this, "Customer not found.");
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void recordCardPayment() {
        String selectedMonth = (String) cbBillMonth.getSelectedItem();
        if (selectedMonth == null || selectedMonth.equals("-- Select Month --")) return;
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            conn.setAutoCommit(false);
            PreparedStatement psUpdate = conn.prepareStatement("UPDATE bill SET status = 'Paid' WHERE meter_no = ? AND bill_month = ?");
            psUpdate.setString(1, currentMeterNumber);
            psUpdate.setString(2, selectedMonth);
            psUpdate.executeUpdate();

            PreparedStatement psHistory = conn.prepareStatement("INSERT INTO payment_history (meter_no, bill_month, amount_paid, payment_method, payment_date) VALUES (?, ?, ?, 'Credit Card', ?)");
            psHistory.setString(1, currentMeterNumber);
            psHistory.setString(2, selectedMonth);
            psHistory.setDouble(3, pendingBills.get(selectedMonth));
            psHistory.setDate(4, Date.valueOf(LocalDate.now()));
            psHistory.executeUpdate();

            conn.commit();
            JOptionPane.showMessageDialog(this, "Payment Successful!");
            resetAndDisableFields();
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnSearch) {
            searchBill();
        } else if (e.getSource() == btnPay) {
            recordCardPayment();
        } else if (e.getSource() == btnCancel) {
            dispose();
            new Customerhp(customerUsername).setVisible(true); // Changed to open Customerhp
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CreditCardPayment("User"));
    }
}