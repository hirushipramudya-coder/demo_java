package Electricity_Billing_System;

import javax.swing.*;
import java.awt.*;

public class Splash extends JFrame implements Runnable {
    Thread t;
    JProgressBar progressBar;
    JLabel lblSystemName; 
    Splash() {
        // Set the frame to full screen
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        
        setUndecorated(true); 
        setLayout(null);
        
        getContentPane().setBackground(Color.BLACK);

   
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int screenWidth = (int) screenSize.getWidth();
        int screenHeight = (int) screenSize.getHeight();

 
        int imgWidth = 800;
        int imgHeight = 450;
        int labelHeight = 60;
        
      
        int imageY = (screenHeight - imgHeight) / 2;
        
 
        int labelY = imageY - labelHeight - 30; 

       
        lblSystemName = new JLabel("Electricity Billing System", JLabel.CENTER);
        lblSystemName.setFont(new Font("Segoe UI", Font.BOLD, 50)); 
       
        lblSystemName.setForeground(Color.WHITE); 
        
        lblSystemName.setBounds(0, labelY, screenWidth, labelHeight); 
        add(lblSystemName);
        
        
        ImageIcon i1 = new ImageIcon("/ICT414/src/iconn/WhatsApp Image 2025-09-21 at 16.03.07 (1).jpeg");
        Image i2 = i1.getImage().getScaledInstance(imgWidth, imgHeight, Image.SCALE_SMOOTH);
        ImageIcon i3 = new ImageIcon(i2);
        JLabel image = new JLabel(i3);
       
        image.setBounds((screenWidth - imgWidth) / 2, imageY, imgWidth, imgHeight); 
        add(image);

  
        int barWidth = 600;
        int barHeight = 30;
        
        // Progress bar
        progressBar = new JProgressBar();
        progressBar.setBounds((screenWidth - barWidth) / 2, screenHeight - 100, barWidth, barHeight); 
        progressBar.setStringPainted(true);
        progressBar.setForeground(Color.YELLOW);
        progressBar.setBackground(Color.DARK_GRAY);
        add(progressBar);

        setVisible(true);

        // Start thread
        t = new Thread(this);
        t.start();
    }

    public void run() {
        try {
            int i = 0;
            while (i <= 100) {
                progressBar.setValue(i);
                Thread.sleep(20); 
                i++;
            }
            
            // --- KEY IMPLEMENTATION: Open Login Page ---
            dispose(); // Close the splash screen
            new Login(); // **Instantiate and open your Login frame**
            // ---------------------------------------------
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Splash());
    }
}