package Electricity_Billing_System;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BillAnalysis {

    // --- Database Constants (MUST MATCH YOUR SETUP) ---
    private static final String DB_URL = "jdbc:mysql://localhost:3306/electricity?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = ""; 
    
    // Thresholds
    private static final int USAGE_INCREASE_THRESHOLD = 50; 
    private static final int SMS_ALERT_THRESHOLD = 50; 

    // =================================================================
    // CORE METHOD: Dashboard Risk Flag & SMS Alert Trigger
    // =================================================================

    public static String getOverLimitUsageRiskFlag(String meterNo) {
        
        String sql = "SELECT units_consumed FROM bill WHERE meter_no = ? ORDER BY created_date DESC LIMIT 2";
        List<Integer> recentUnits = new ArrayList<>();
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                
                ps.setString(1, meterNo);
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    recentUnits.add(rs.getInt("units_consumed"));
                }
            }

        } catch (Exception e) {
            System.err.println("Error during bill analysis: " + e.getMessage());
            return "Analysis Error: Database Check Failed.";
        }

        // Must have at least two bills to compare
        if (recentUnits.size() < 2) {
            System.out.println("DEBUG: Not enough bill data for comparison (less than 2 bills).");
            return "No Risk: Insufficient data for usage comparison.";
        }

        int latestUnits = recentUnits.get(0);
        int previousUnits = recentUnits.get(1);
        int increase = latestUnits - previousUnits;
        
        // Check if the increase exceeds the 50 unit threshold
        if (increase > USAGE_INCREASE_THRESHOLD) {
            
            // --- SMS ALERT TRIGGER ---
            if (increase > SMS_ALERT_THRESHOLD) {
                String customerPhone = getCustomerPhone(meterNo);
                if (customerPhone != null) {
                    String message = String.format(
                        "High Usage Alert! Your latest bill (%d KWH) is %d KWH higher than your previous bill (%d KWH). -EBS",
                        latestUnits, increase, previousUnits
                    );
                    sendSms(customerPhone, message);
                } else {
                    System.out.println("DEBUG: Phone number not found for meter " + meterNo + ". SMS not sent.");
                }
            }
            // -------------------------
            
            // Return Dashboard Alert HTML
            return "<html><span style='color: #FF2344; font-weight: bold;'>⚡ HIGH USAGE ALERT:</span> Your usage increased by " + increase + " KWH (Over " + USAGE_INCREASE_THRESHOLD + " limit).</html>";
        } else {
            return "No Risk: Usage is stable or within limit (+ " + increase + " KWH).";
        }
    }

    // =================================================================
    // HELPER: Fetch Customer Phone Number
    // =================================================================
    
    private static String getCustomerPhone(String meterNo) {
        String phone = null;
        String sql = "SELECT phone FROM customer_details WHERE meter_no = ?";
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                
                ps.setString(1, meterNo);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    phone = rs.getString("phone");
                }
            }
        } catch (Exception e) {
            System.err.println("Error fetching customer phone number: " + e.getMessage());
        }
        return phone;
    }


    // =================================================================
    // MOCK FUNCTION: Simulate SMS Sending
    // =================================================================

    private static void sendSms(String mobileNumber, String message) {
        System.out.println("\n---------------------------------------------------------");
        System.out.println("🚨 MOCK SMS SENT (High Usage Alert):");
        System.out.println("To: " + mobileNumber);
        System.out.println("Message: " + message);
        System.out.println("---------------------------------------------------------\n");
    }

	public static void checkForProactiveAlert(String meterNumber) {
		// TODO Auto-generated method stub
		
	}
}