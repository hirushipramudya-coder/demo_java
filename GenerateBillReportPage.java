package Electricity_Billing_System;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.DecimalFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class GenerateBillReportPage extends JFrame implements ActionListener {

    // --- Currency Constant ---
    private static final String CURRENCY_SYMBOL = "LKR "; 
    
    // --- Color Palette ---
    private static final Color PRIMARY_DARK = new Color(25, 25, 25);
    private static final Color ACCENT_GOLD = new Color(255, 193, 7);
    private static final Color SECONDARY_ACCENT = new Color(255, 255, 255);
    private static final Color CARD_BACKGROUND = new Color(40, 40, 40);
    private static final Color TEXT_INFO = new Color(173, 216, 230); 
    private static final Color BENCHMARK_GOOD = new Color(0, 200, 83); 
    private static final Color BENCHMARK_BAD = new Color(255, 23, 68); 

    // --- Database Constants ---
    private static final String DB_URL = "jdbc:mysql://localhost:3306/electricity?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    private String customerUsername;
    private String meterNumber;
    
    private JComboBox<String> monthCombo;
    private JComboBox<Integer> yearCombo;
    private JButton btnGenerate, btnBack, btnPrint;
    private JPanel reportPanel;
    private JPanel detailedReportView = null; 

    public GenerateBillReportPage(String username) {
        this.customerUsername = username;
        setTitle("Bill Report Generation - " + username);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(PRIMARY_DARK);

        // Fetch meter number immediately
        this.meterNumber = fetchMeterNumber(username);

        // --- Header Panel ---
        JPanel headerPanel = createHeaderPanel("Monthly Detailed Bill Report", ACCENT_GOLD);
        add(headerPanel, BorderLayout.NORTH);

        // --- Control Panel ---
        JPanel controlPanel = createControlPanel();
        add(controlPanel, BorderLayout.WEST);
        
        // --- Report Display Panel ---
        reportPanel = createReportDisplayPanel();
        JScrollPane scrollPane = new JScrollPane(reportPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        setVisible(true);
    }
    
    private JPanel createHeaderPanel(String title, Color color) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 20));
        panel.setBackground(PRIMARY_DARK.darker());
        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.BOLD, 30));
        label.setForeground(color);
        panel.add(label);
        return panel;
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(CARD_BACKGROUND);
        panel.setPreferredSize(new Dimension(300, getHeight()));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        TitledBorder border = BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(ACCENT_GOLD, 2),
            "Select Billing Period",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 16),
            ACCENT_GOLD
        );
        panel.setBorder(BorderFactory.createCompoundBorder(border, BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        panel.add(createStyledLabel("Meter Number:", meterNumber, SECONDARY_ACCENT));
        panel.add(Box.createVerticalStrut(20));

        panel.add(createStyledLabel("Month:", "", ACCENT_GOLD));
        String[] months = {"January", "February", "March", "April", "May", "June", 
                           "July", "August", "September", "October", "November", "December"};
        monthCombo = new JComboBox<>(months);
        monthCombo.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        panel.add(monthCombo);
        panel.add(Box.createVerticalStrut(20));

        panel.add(createStyledLabel("Year:", "", ACCENT_GOLD));
        Integer[] years = new Integer[5];
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        for (int i = 0; i < 5; i++) {
            years[i] = currentYear - i;
        }
        yearCombo = new JComboBox<>(years);
        yearCombo.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        panel.add(yearCombo);
        panel.add(Box.createVerticalStrut(40));

        btnGenerate = new JButton("Generate Report 📄");
        btnGenerate.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnGenerate.setBackground(ACCENT_GOLD);
        btnGenerate.setForeground(PRIMARY_DARK);
        btnGenerate.addActionListener(this);
        btnGenerate.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(btnGenerate);
        
        panel.add(Box.createVerticalStrut(20));

        btnPrint = new JButton("🖨️ Print Bill");
        btnPrint.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnPrint.setBackground(new Color(60, 179, 113));
        btnPrint.setForeground(PRIMARY_DARK);
        btnPrint.addActionListener(this);
        btnPrint.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnPrint.setEnabled(false);
        panel.add(btnPrint);

        panel.add(Box.createVerticalGlue());
        
        btnBack = new JButton("◄ Back to Dashboard");
        btnBack.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnBack.setBackground(CARD_BACKGROUND.brighter());
        btnBack.setForeground(SECONDARY_ACCENT);
        btnBack.addActionListener(this);
        btnBack.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(btnBack);

        return panel;
    }

    private JPanel createReportDisplayPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(PRIMARY_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel initialMessage = new JLabel("Select a Month and click 'Generate Report' to view details.", JLabel.CENTER);
        initialMessage.setFont(new Font("Segoe UI", Font.ITALIC, 20));
        initialMessage.setForeground(SECONDARY_ACCENT.darker());
        panel.add(initialMessage, BorderLayout.CENTER);
        
        return panel;
    }

    private JLabel createStyledLabel(String key, String value, Color color) {
        JLabel label = new JLabel("<html><b>" + key + "</b> <span style='color: " + toHex(color) + ";'>" + value + "</span></html>");
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setForeground(SECONDARY_ACCENT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }
    
    private String toHex(Color color) {
        return String.format("#%06X", (0xFFFFFF & color.getRGB()));
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == btnBack) {
            dispose();
            // ⭐ FIXED: Directly instantiate Customerhp
            new Customerhp(customerUsername).setVisible(true);
        } else if (ae.getSource() == btnGenerate) {
            generateReport();
        } else if (ae.getSource() == btnPrint) {
            if (detailedReportView != null) {
                printPanel(detailedReportView);
            }
        }
    }
    
    private void printPanel(JPanel panelToPrint) {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Bill Report - " + meterNumber);
        job.setPrintable((pg, pf, pageNum) -> {
            if (pageNum > 0) return Printable.NO_SUCH_PAGE;
            Graphics2D g2 = (Graphics2D) pg;
            g2.translate(pf.getImageableX(), pf.getImageableY());
            double scale = Math.min(pf.getImageableWidth() / panelToPrint.getWidth(), 
                                    pf.getImageableHeight() / panelToPrint.getHeight());
            g2.scale(scale, scale);
            panelToPrint.printAll(g2);
            return Printable.PAGE_EXISTS;
        });
        if (job.printDialog()) {
            try { job.print(); } catch (PrinterException ex) { ex.printStackTrace(); }
        }
    }
    
    private String fetchMeterNumber(String username) {
        String meterNo = "N/A";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            String sql = "SELECT meter_number FROM user_table WHERE username = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) meterNo = rs.getString("meter_number");
        } catch (Exception ex) { ex.printStackTrace(); }
        return meterNo;
    }

    private void generateReport() {
        if ("N/A".equals(meterNumber)) {
            JOptionPane.showMessageDialog(this, "Meter number not found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String month = (String) monthCombo.getSelectedItem();
        int year = (int) yearCombo.getSelectedItem();

        Map<String, String> billData = fetchBillData(month, year);

        reportPanel.removeAll();
        reportPanel.setLayout(new BorderLayout());
        detailedReportView = null; 

        if (billData.get("status") == null) {
            JLabel noData = new JLabel("No bill data found for " + month + " " + year + ".", JLabel.CENTER);
            noData.setFont(new Font("Segoe UI", Font.BOLD, 22));
            noData.setForeground(BENCHMARK_BAD); 
            reportPanel.add(noData, BorderLayout.CENTER);
            btnPrint.setEnabled(false);
        } else {
            detailedReportView = createDetailedReportView(month, year, billData);
            reportPanel.add(detailedReportView, BorderLayout.NORTH);
            btnPrint.setEnabled(true);
        }

        reportPanel.revalidate();
        reportPanel.repaint();
    }
    
    private Map<String, String> fetchBillData(String monthName, int year) {
        Map<String, String> data = new HashMap<>();
        data.put("status", null); 
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            // 1. Fetch Basic Bill Data (Directly from bill table)
            // ⭐ FIXED: Simplified query to ensure it finds the data for the specific month/year
            String sqlBill = "SELECT units_consumed, total_amount, status, created_date FROM bill " +
                             "WHERE meter_no = ? AND bill_month = ? AND YEAR(created_date) = ?";
            
            try (PreparedStatement psBill = conn.prepareStatement(sqlBill)) {
                psBill.setString(1, meterNumber);
                psBill.setString(2, monthName);
                psBill.setInt(3, year);
                
                ResultSet rsBill = psBill.executeQuery();
                if (rsBill.next()) {
                    data.put("units", String.valueOf(rsBill.getInt("units_consumed"))); 
                    data.put("total_bill", String.valueOf(rsBill.getDouble("total_amount"))); 
                    data.put("status", rsBill.getString("status"));
                    data.put("due_date", rsBill.getString("created_date").split(" ")[0]);
                } else {
                    return data; // Return empty if no bill exists
                }
            }

            // 2. Fetch Meter Info and Tariff Details
            String sqlMeter = "SELECT meter_location, category, supply_type, tariff_type, billing_days FROM meter_info WHERE meter_no = ?";
            try (PreparedStatement psMeter = conn.prepareStatement(sqlMeter)) {
                psMeter.setString(1, meterNumber);
                ResultSet rsMeter = psMeter.executeQuery();
                if (rsMeter.next()) {
                    String cat = rsMeter.getString("category");
                    data.put("location", rsMeter.getString("meter_location"));
                    data.put("supply_type", rsMeter.getString("supply_type"));
                    data.put("tariff_type", rsMeter.getString("tariff_type"));
                    data.put("billing_days", rsMeter.getString("billing_days"));
                    data.put("category", cat);

                    // Fetch Tariff Details based on Category
                    String sqlTariff = "SELECT fixed_charge, cost_per_unit FROM tax_or_tariff WHERE applicable_for = ?";
                    PreparedStatement psT = conn.prepareStatement(sqlTariff);
                    psT.setString(1, cat);
                    ResultSet rsT = psT.executeQuery();
                    if (rsT.next()) {
                        data.put("fixed_charge", rsT.getString("fixed_charge"));
                        data.put("rate_per_unit", rsT.getString("cost_per_unit"));
                    }
                }
            }
        } catch (Exception ex) { ex.printStackTrace(); }
        return data;
    }

    private JPanel createDetailedReportView(String month, int year, Map<String, String> data) {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(CARD_BACKGROUND);
        mainPanel.setBorder(BorderFactory.createLineBorder(ACCENT_GOLD, 3));
        
        JLabel title = new JLabel("Detailed Bill Report: " + month + " " + year, JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(ACCENT_GOLD);
        title.setBorder(BorderFactory.createEmptyBorder(15, 0, 10, 0));
        mainPanel.add(title, BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridLayout(0, 2, 20, 20));
        gridPanel.setBackground(CARD_BACKGROUND);
        gridPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        
        DecimalFormat df = new DecimalFormat("#,##0.00");
        String status = data.getOrDefault("status", "N/A");
        Color statusColor = "Paid".equalsIgnoreCase(status) ? BENCHMARK_GOOD : BENCHMARK_BAD;

        gridPanel.add(createReportLabel("Meter Number:", meterNumber, SECONDARY_ACCENT));
        gridPanel.add(createReportLabel("Billing Period:", month + " " + year, SECONDARY_ACCENT));
        gridPanel.add(createReportLabel("Rate Per Unit:", CURRENCY_SYMBOL + data.getOrDefault("rate_per_unit", "N/A"), TEXT_INFO));
        gridPanel.add(createReportLabel("Fixed Service Charge:", CURRENCY_SYMBOL + data.getOrDefault("fixed_charge", "N/A"), TEXT_INFO));
        gridPanel.add(createReportLabel("Units Consumed:", data.getOrDefault("units", "0"), TEXT_INFO));
        
        try {
            double billVal = Double.parseDouble(data.getOrDefault("total_bill", "0"));
            gridPanel.add(createReportLabel("Total Bill Amount:", CURRENCY_SYMBOL + df.format(billVal), ACCENT_GOLD));
        } catch(Exception e) { gridPanel.add(createReportLabel("Total Bill Amount:", "N/A", ACCENT_GOLD)); }

        gridPanel.add(createReportLabel("Status:", status.toUpperCase(), statusColor));
        gridPanel.add(createReportLabel("Billing Date:", data.getOrDefault("due_date", "N/A"), TEXT_INFO));
        gridPanel.add(createReportLabel("Category:", data.getOrDefault("category", "N/A"), TEXT_INFO));
        gridPanel.add(createReportLabel("Location:", data.getOrDefault("location", "N/A"), TEXT_INFO));

        mainPanel.add(gridPanel, BorderLayout.CENTER);
        mainPanel.setPreferredSize(new Dimension(800, 650));
        return mainPanel;
    }
    
    private JLabel createReportLabel(String key, String value, Color vColor) {
        String hex = toHex(vColor != null ? vColor : SECONDARY_ACCENT);
        JLabel label = new JLabel("<html><b>" + key + "</b><br><span style='font-size: 14pt; color: " + hex + ";'>" + value + "</span></html>");
        label.setForeground(SECONDARY_ACCENT);
        return label;
    }
    
    public static void main(String[] args) {
        new GenerateBillReportPage("testuser");
    }
}