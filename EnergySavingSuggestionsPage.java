package Electricity_Billing_System;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.border.LineBorder;
import java.awt.image.BufferedImage;

public class EnergySavingSuggestionsPage extends JFrame {

    // --- Design Constants (These match the Customerhp colors) ---
    private static final Color PRIMARY_DARK = new Color(25, 25, 25);
    private static final Color ACCENT_GOLD = new Color(255, 193, 7);
    private static final Color SECONDARY_ACCENT = new Color(255, 255, 255);
    private static final Color CARD_BACKGROUND = new Color(40, 40, 40);
    private static final Color BENCHMARK_GOOD = new Color(0, 200, 83);

    private JComboBox<String> cbCategory;
    private JEditorPane epSuggestions;
    private final String customerUsername;

    // Constructor
    public EnergySavingSuggestionsPage(String username) {
        this.customerUsername = username;
        
        setTitle("💡 Energy Saving Suggestions");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        
        // Create background panel with blurred energy-themed image
        JPanel backgroundPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                
                // Create energy-themed gradient background
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(25, 25, 25),
                    getWidth(), getHeight(), new Color(45, 45, 45)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // Draw subtle circuit/energy pattern (blurred effect)
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.08f));
                g2d.setColor(ACCENT_GOLD);
                
                // Draw energy saving themed patterns (lightbulbs, leaves, etc.)
                int spacing = 150;
                for (int x = 0; x < getWidth(); x += spacing) {
                    for (int y = 0; y < getHeight(); y += spacing) {
                        // Draw lightbulb shape
                        g2d.fillOval(x - 20, y - 30, 40, 50);
                        g2d.fillRect(x - 10, y + 20, 20, 15);
                        
                        // Draw leaf shape for eco-friendly theme
                        g2d.setColor(BENCHMARK_GOOD);
                        int[] xPoints = {x + 80, x + 100, x + 90};
                        int[] yPoints = {y, y + 20, y + 40};
                        g2d.fillPolygon(xPoints, yPoints, 3);
                        g2d.setColor(ACCENT_GOLD);
                    }
                }
                
                g2d.dispose();
            }
        };
        backgroundPanel.setOpaque(true);
        setContentPane(backgroundPanel);

        // --- Header ---
        JPanel headerContainer = new JPanel(new BorderLayout());
        headerContainer.setOpaque(false);
        headerContainer.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        // Create header with icon
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        headerPanel.setOpaque(false);
        
        JLabel iconLabel = new JLabel("💡");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        
        JLabel header = new JLabel("Category-Specific Energy Efficiency Tips");
        header.setFont(new Font("Segoe UI", Font.BOLD, 36));
        header.setForeground(ACCENT_GOLD);
        
        headerPanel.add(iconLabel);
        headerPanel.add(header);
        
        JLabel userLabel = new JLabel("Customer: " + username, JLabel.CENTER);
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        userLabel.setForeground(SECONDARY_ACCENT);
        
        headerContainer.add(headerPanel, BorderLayout.CENTER);
        headerContainer.add(userLabel, BorderLayout.SOUTH);
        backgroundPanel.add(headerContainer, BorderLayout.NORTH);

        // --- Control Panel (Category Selector) ---
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 20));
        controlPanel.setBackground(new Color(40, 40, 40, 230));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JLabel lblCategory = new JLabel("Select Billing Category:", JLabel.RIGHT);
        lblCategory.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblCategory.setForeground(SECONDARY_ACCENT);
        
        String[] categories = {"Select Category", "Domestic", "Religious", "Government", "Industrial", "Commercial"};
        cbCategory = new JComboBox<>(categories);
        cbCategory.setFont(new Font("Segoe UI", Font.BOLD, 16));
        cbCategory.setPreferredSize(new Dimension(250, 40));
        cbCategory.setBackground(PRIMARY_DARK.brighter());
        cbCategory.setForeground(SECONDARY_ACCENT);
        cbCategory.addActionListener(e -> updateSuggestions());
        
        controlPanel.add(lblCategory);
        controlPanel.add(cbCategory);
        
        // --- Suggestions Display Area (JEditorPane for HTML support) ---
        epSuggestions = new JEditorPane();
        epSuggestions.setContentType("text/html");
        epSuggestions.setEditable(false);
        epSuggestions.setBackground(CARD_BACKGROUND.darker());
        epSuggestions.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
        
        JScrollPane scrollPane = new JScrollPane(epSuggestions);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(ACCENT_GOLD, 3), 
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        // Initial instruction message
        epSuggestions.setText(getInitialHTML());
        
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        centerPanel.add(controlPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        
        backgroundPanel.add(centerPanel, BorderLayout.CENTER);
        
        // --- Footer / Back Button ---
        JButton btnBack = new JButton("◄ Back to Dashboard");
        btnBack.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnBack.setBackground(ACCENT_GOLD);
        btnBack.setForeground(PRIMARY_DARK);
        btnBack.setFocusPainted(false);
        
        // Use an anonymous inner class for the ActionListener
        btnBack.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                // Assumes Customerhp is in the same package and can be instantiated
                new Customerhp(username).setVisible(true);
            }
        });
        
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 25));
        footerPanel.setOpaque(false);
        footerPanel.add(btnBack);
        backgroundPanel.add(footerPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private String getInitialHTML() {
        return "<html><body style='font-family: Segoe UI; padding: 20px; color: #FFFFFF; background-color: #1a1a1a;'>" +
               "<h2 style='color: #FFC107; text-align: center;'>⚡ Welcome to Energy Savings Page! ⚡</h2>" +
               "<p style='font-size: 16px; text-align: center;'>" +
               "Please select your billing category from the dropdown above to view tailored energy efficiency tips." +
               "</p></body></html>";
    }

    private void updateSuggestions() {
        String selectedCategory = (String) cbCategory.getSelectedItem();
        String suggestions = getSuggestionsForCategory(selectedCategory);
        epSuggestions.setText(suggestions);
        epSuggestions.setCaretPosition(0); // Scroll to top
    }

    private String getSuggestionsForCategory(String category) {
        StringBuilder html = new StringBuilder();
        html.append("<html><body style='font-family: Segoe UI; padding: 20px; color: #FFFFFF; background-color: #1a1a1a;'>");
        
        // Category-specific header with icon
        String categoryIcon = getCategoryIcon(category);
        String categoryColor = getCategoryColor(category);
        
        html.append("<div style='background: linear-gradient(135deg, ").append(categoryColor).append(" 0%, #2a2a2a 100%); ")
            .append("border: 3px solid #FFC107; border-radius: 10px; padding: 20px; margin-bottom: 20px;'>")
            .append("<h1 style='color: #FFC107; text-align: center; margin: 0;'>")
            .append(categoryIcon).append(" ").append(category.toUpperCase()).append(" ").append(categoryIcon)
            .append("</h1>")
            .append("<p style='color: #00C853; text-align: center; font-size: 18px; font-weight: bold; margin: 10px 0 0 0;'>")
            .append("ENERGY SAVING SUGGESTIONS")
            .append("</p></div>");

        switch (category) {
            case "Domestic":
                addTipSection(html, "💡", "LIGHTING", "#FFD700",
                    "💡 Switch all bulbs to LEDs - uses up to 80% less energy",
                    "🔦 Turn off lights when leaving rooms",
                    "☀️ Use natural daylight whenever possible",
                    "⏰ Install timers on outdoor lights",
                    "<b style='color: #00C853;'>★ Potential Savings: 15-20% on lighting costs</b>");
                
                addTipSection(html, "❄️", "AIR CONDITIONING & FANS", "#00BFFF",
                    "🌀 Use ceiling fans with AC for better air circulation",
                    "🌡️ Set AC temperature to 25°C (77°F) minimum",
                    "🧹 Clean AC filters monthly for optimal performance",
                    "⏱️ Use programmable thermostats to control temperature",
                    "<b style='color: #00C853;'>★ Potential Savings: 20-30% on cooling costs</b>");
                
                addTipSection(html, "🔌", "APPLIANCES & ELECTRONICS", "#FF6347",
                    "🔋 Unplug chargers when not in use",
                    "📺 Eliminate 'phantom' power drain from TVs, computers",
                    "🔗 Use power strips to easily cut power to multiple devices",
                    "⭐ Choose ENERGY STAR certified appliances",
                    "<b style='color: #00C853;'>★ Potential Savings: 5-10% on overall consumption</b>");
                
                addTipSection(html, "🧊", "REFRIGERATION", "#87CEEB",
                    "🚪 Ensure tight door seals (check with paper test)",
                    "❄️ Defrost freezer regularly to maintain efficiency",
                    "🌡️ Keep fridge at 3-4°C and freezer at -18°C",
                    "📦 Don't overload or leave doors open unnecessarily",
                    "<b style='color: #00C853;'>★ Potential Savings: 10-15% on refrigeration costs</b>");
                
                addTipSection(html, "💧", "WATER HEATING", "#4682B4",
                    "🚿 Install low-flow showerheads and faucets",
                    "🧺 Use cold water for laundry when possible",
                    "🔥 Insulate water heater and pipes",
                    "🔧 Fix leaky faucets immediately",
                    "<b style='color: #00C853;'>★ Potential Savings: 15-25% on water heating costs</b>");
                
                addSummary(html, "15-25%", "Reduce your carbon footprint and save money!");
                break;
            
            case "Commercial":
                addTipSection(html, "💡", "SMART LIGHTING CONTROL", "#FFD700",
                    "👁️ Install motion/occupancy sensors in hallways & restrooms",
                    "💡 Use LED bulbs throughout the facility",
                    "🌅 Implement daylight harvesting systems",
                    "🗺️ Zone lighting for different areas",
                    "<b style='color: #00C853;'>★ Potential Savings: 25-40% on lighting costs</b>");
                
                addTipSection(html, "🌡️", "HVAC OPTIMIZATION", "#FF8C00",
                    "⏰ Programmable thermostats for off-hours adjustment",
                    "🎯 Zone-based temperature control",
                    "🔧 Regular maintenance and filter replacement",
                    "🛡️ Seal all air leaks and insulate properly",
                    "<b style='color: #00C853;'>★ Potential Savings: 20-30% on HVAC costs</b>");
                
                addTipSection(html, "💻", "OFFICE EQUIPMENT MANAGEMENT", "#4169E1",
                    "⚡ Enable power management on all computers",
                    "🔌 Use power strips for easy shutdown",
                    "💻 Prefer laptops over desktops (70% more efficient)",
                    "🖥️ Turn off monitors and printers at night",
                    "<b style='color: #00C853;'>★ Potential Savings: 10-15% on equipment costs</b>");
                
                addTipSection(html, "☀️", "DAYLIGHTING STRATEGY", "#FFD700",
                    "🪟 Reposition workstations near windows",
                    "🧽 Keep windows clean for maximum natural light",
                    "🎨 Use light-colored interior surfaces for reflection",
                    "☀️ Install solar tubes in interior spaces",
                    "<b style='color: #00C853;'>★ Potential Savings: 15-20% on daytime lighting</b>");
                
                addTipSection(html, "🔧", "PREVENTIVE MAINTENANCE", "#32CD32",
                    "🧊 Check refrigeration unit seals quarterly",
                    "🔍 Inspect HVAC ducts for leaks annually",
                    "📊 Monitor energy consumption patterns monthly",
                    "📅 Schedule regular equipment servicing",
                    "<b style='color: #00C853;'>★ Potential Savings: 10-20% through early detection</b>");
                
                addSummary(html, "20-35%", "Most measures pay back within 1-3 years!");
                break;
                
            case "Industrial":
                addTipSection(html, "💨", "COMPRESSED AIR SYSTEMS", "#87CEEB",
                    "🔍 Fix ALL air leaks immediately (ultrasonic detectors)",
                    "📉 Reduce system pressure where possible",
                    "⏸️ Turn off compressors during non-production hours",
                    "⚙️ Install high-efficiency compressed air equipment",
                    "<b style='color: #00C853;'>★ Potential Savings: 20-30% on compressed air costs</b>");
                
                addTipSection(html, "⚙️", "MOTOR EFFICIENCY UPGRADE", "#FF6347",
                    "🔄 Replace with high-efficiency motors (IE3/IE4)",
                    "📊 Install Variable Speed Drives (VSDs) on all motors",
                    "📐 Proper motor sizing to avoid oversizing",
                    "🛠️ Regular motor maintenance and lubrication",
                    "<b style='color: #00C853;'>★ Potential Savings: 15-25% on motor consumption</b>");
                
                addTipSection(html, "⏰", "DEMAND MANAGEMENT", "#FFD700",
                    "🌙 Shift energy-intensive processes to off-peak hours",
                    "⚡ Implement load shedding during peak demand",
                    "⏱️ Stagger start times for large equipment",
                    "📈 Monitor real-time demand and adjust operations",
                    "<b style='color: #00C853;'>★ Potential Savings: 10-20% on demand charges</b>");
                
                addTipSection(html, "🔥", "BOILER & FURNACE OPTIMIZATION", "#FF4500",
                    "🔧 Regular boiler tune-ups (quarterly recommended)",
                    "⚖️ Optimize fuel-to-air ratio for complete combustion",
                    "♻️ Recover waste heat for pre-heating processes",
                    "🧤 Insulate all steam pipes and heat distribution systems",
                    "<b style='color: #00C853;'>★ Potential Savings: 15-30% on heating costs</b>");
                
                addTipSection(html, "⏹️", "EQUIPMENT SHUTDOWN PROTOCOL", "#DC143C",
                    "🚫 Strict policy for turning off idle equipment",
                    "🤖 Automated shutdown systems where feasible",
                    "📋 Regular energy audits to identify waste",
                    "👷 Employee training on energy conservation",
                    "<b style='color: #00C853;'>★ Potential Savings: 10-15% on overall consumption</b>");
                
                addSummary(html, "25-40%", "Improved equipment lifespan & reduced maintenance!");
                break;
                
            case "Religious":
                addTipSection(html, "💡", "AUTOMATED LIGHTING CONTROL", "#FFD700",
                    "⏰ Install timers for exterior lighting",
                    "👁️ Motion sensors in large halls and washrooms",
                    "💡 LED bulbs throughout the facility",
                    "🎚️ Dimmers for adjustable lighting levels",
                    "<b style='color: #00C853;'>★ Potential Savings: 30-40% on lighting costs</b>");
                
                addTipSection(html, "❄️", "TARGETED COOLING STRATEGY", "#00BFFF",
                    "🎯 Focus cooling only on occupied areas",
                    "🌀 Use spot cooling (fans) for large spaces",
                    "🪟 Natural ventilation when weather permits",
                    "🌪️ Ceiling fans to improve air circulation",
                    "<b style='color: #00C853;'>★ Potential Savings: 20-30% on cooling costs</b>");
                
                addTipSection(html, "💧", "EFFICIENT WATER HEATING", "#4682B4",
                    "🚿 Tankless/on-demand water heaters for low-volume needs",
                    "🧤 Insulate large storage tanks properly",
                    "☀️ Solar water heating for daytime use",
                    "⏰ Timer switches for water heaters",
                    "<b style='color: #00C853;'>★ Potential Savings: 25-35% on water heating</b>");
                
                addTipSection(html, "🔊", "AUDIO-VISUAL EQUIPMENT", "#FF69B4",
                    "⏹️ Power off sound systems after services (not standby)",
                    "🔌 Unplug projectors and screens when not in use",
                    "🔗 Use power strips for easy complete shutdown",
                    "📢 Energy-efficient amplifiers and speakers",
                    "<b style='color: #00C853;'>★ Potential Savings: 5-10% on equipment costs</b>");
                
                addTipSection(html, "👥", "COMMUNITY ENGAGEMENT", "#32CD32",
                    "🛡️ Appoint an 'Energy Warden' for each area",
                    "📚 Education programs on energy conservation",
                    "🚨 Visible reminders to turn off lights/fans",
                    "📊 Monthly energy usage reports to congregation",
                    "<b style='color: #00C853;'>★ Potential Savings: 10-15% through behavior change</b>");
                
                addSummary(html, "20-30%", "Lead by example in environmental stewardship!");
                break;
                
            case "Government":
                addTipSection(html, "📋", "PROCUREMENT STANDARDS", "#4169E1",
                    "⭐ Mandate ENERGY STAR certification for all equipment",
                    "💰 Life-cycle cost analysis (not just upfront cost)",
                    "🌱 Green procurement policies strictly enforced",
                    "📦 Bulk purchasing of efficient equipment",
                    "<b style='color: #00C853;'>★ Potential Savings: 15-25% through efficient equipment</b>");
                
                addTipSection(html, "🏢", "BUILDING AUTOMATION (BMS)", "#FF8C00",
                    "🎛️ Centralized control of HVAC and lighting",
                    "🗺️ Zone-based occupancy detection",
                    "📊 Real-time energy monitoring and analytics",
                    "🤖 Automated scheduling for all systems",
                    "<b style='color: #00C853;'>★ Potential Savings: 25-40% on building operations</b>");
                
                addTipSection(html, "👨‍💼", "STAFF TRAINING & AWARENESS", "#32CD32",
                    "📚 Mandatory quarterly energy awareness sessions",
                    "🎁 Incentive programs for energy-saving suggestions",
                    "📈 Department-level energy performance tracking",
                    "🏆 Energy champions in each department",
                    "<b style='color: #00C853;'>★ Potential Savings: 10-20% through behavioral changes</b>");
                
                addTipSection(html, "🌡️", "HVAC SYSTEM UPGRADES", "#00BFFF",
                    "🛡️ Seal and insulate ALL ductwork (20-30% loss prevention)",
                    "❄️ High-efficiency chillers and boilers",
                    "🔧 Regular commissioning and maintenance",
                    "🌡️ Smart thermostats in all zones",
                    "<b style='color: #00C853;'>★ Potential Savings: 20-35% on HVAC costs</b>");
                
                addTipSection(html, "🔌", "STANDBY POWER ELIMINATION", "#DC143C",
                    "🔗 Smart power strips on all workstations",
                    "⏰ Automated shutdown of equipment after hours",
                    "🖥️ Centralized server rooms with efficient cooling",
                    "🌐 Network-controlled power management",
                    "<b style='color: #00C853;'>★ Potential Savings: 5-15% on plug load consumption</b>");
                
                addSummary(html, "25-40%", "Set national example for public sector efficiency!");
                break;
                
            default:
                html.append("<p style='font-size: 18px; text-align: center; padding: 50px;'>")
                    .append("Please select a specific billing category from the dropdown list above.")
                    .append("</p>");
                html.append("</body></html>");
                return html.toString();
        }
        
        // Implementation Tips Footer
        html.append("<div style='background-color: #2a2a2a; border: 2px solid #00C853; border-radius: 10px; ")
            .append("padding: 20px; margin-top: 30px;'>")
            .append("<h3 style='color: #FFC107; margin-top: 0;'>🎯 IMPLEMENTATION TIPS</h3>")
            .append("<p style='font-size: 16px; margin: 10px 0;'>")
            .append("✅ <b>Quick Wins:</b> Start with low/no cost measures for immediate impact<br>")
            .append("✅ <b>Monitoring:</b> Track your energy bills monthly to measure improvements<br>")
            .append("✅ <b>Commitment:</b> Consistent application yields maximum benefits<br>")
            .append("✅ <b>Professional Help:</b> Consider an energy audit for personalized recommendations")
            .append("</p></div>");
        
        html.append("</body></html>");
        return html.toString();
    }
    
    private void addTipSection(StringBuilder html, String icon, String title, String iconColor, String... tips) {
        html.append("<div style='background-color: #2a2a2a; border-left: 5px solid ").append(iconColor)
            .append("; padding: 15px; margin: 15px 0; border-radius: 5px;'>")
            .append("<h3 style='color: #FFC107; margin: 0 0 10px 0;'>")
            .append("<span style='font-size: 24px;'>").append(icon).append("</span> ")
            .append(title)
            .append("</h3>");
        
        for (String tip : tips) {
            html.append("<p style='margin: 8px 0; font-size: 16px; line-height: 1.6;'>").append(tip).append("</p>");
        }
        
        html.append("</div>");
    }
    
    private void addSummary(StringBuilder html, String savings, String note) {
        html.append("<div style='background: linear-gradient(135deg, #00C853 0%, #1B5E20 100%); ")
            .append("border: 3px solid #FFC107; border-radius: 10px; padding: 20px; margin: 30px 0; text-align: center;'>")
            .append("<h2 style='color: #FFFFFF; margin: 0 0 10px 0;'>")
            .append("💰 TOTAL POTENTIAL ANNUAL SAVINGS: ").append(savings).append(" 💰")
            .append("</h2>")
            .append("<p style='color: #FFFFFF; font-size: 18px; margin: 0;'>")
            .append("🌍 <b>Environmental Impact:</b> ").append(note)
            .append("</p></div>");
    }
    
    private String getCategoryIcon(String category) {
        switch (category) {
            case "Domestic": return "🏠";
            case "Commercial": return "🏢";
            case "Industrial": return "🏭";
            case "Religious": return "🕌";
            case "Government": return "🏛️";
            default: return "⚡";
        }
    }
    
    private String getCategoryColor(String category) {
        switch (category) {
            case "Domestic": return "#4CAF50";
            case "Commercial": return "#2196F3";
            case "Industrial": return "#FF5722";
            case "Religious": return "#9C27B0";
            case "Government": return "#3F51B5";
            default: return "#607D8B";
        }
    }
    
    // Optional main method for quick testing of this page alone
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EnergySavingSuggestionsPage("TEST_USER_A001"));
    }
}