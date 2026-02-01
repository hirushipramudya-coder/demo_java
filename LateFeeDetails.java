package Electricity_Billing_System;

import javax.swing.*;

public class LateFeeDetails extends JFrame {
    
    // This class acts as a simple bridge/placeholder to the main application page.
    public LateFeeDetails(String username) {
        // Immediately launch the main application
        new LateFeeApplication(username).setVisible(true);
        dispose(); // Close this placeholder frame
    }
}