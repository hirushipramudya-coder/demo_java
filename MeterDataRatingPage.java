package Electricity_Billing_System;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.Date;


public class MeterDataRatingPage extends JFrame {

 
    private static final Color PRIMARY_DARK = new Color(25, 25, 25);
    private static final Color ACCENT_GOLD = new Color(255, 193, 7);
    private static final Color SECONDARY_ACCENT = new Color(255, 255, 255);
    private static final Color CARD_BACKGROUND = new Color(40, 40, 40);
    
    // --- MODIFIED STAR COLORS FOR BETTER VISIBILITY ---
    private static final Color STAR_FILLED = new Color(255, 215, 0); // Pure Gold/Yellow for filled state
    private static final Color STAR_EMPTY = new Color(150, 150, 150); // Light Gray for empty state
    // --------------------------------------------------

   
    private static final String DB_URL = "jdbc:mysql://localhost:3306/electricity?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    private String customerUsername;
    private int currentRating = 0;
    private JLabel[] starLabels = new JLabel[5];
    private JTextArea commentArea;

    /**
     * @param username The username of the customer submitting the rating.
     */
    public MeterDataRatingPage(String username) {
        this.customerUsername = username;
        setTitle("Rate Meter Data Quality");
        
        // 🌟 CHANGE 1: Set the window to full screen (maximized) 🌟
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        
        // setSize(700, 550); // Removed, as MAXIMIZED_BOTH overrides this
        // setLocationRelativeTo(null); // Removed, as MAXIMIZED_BOTH overrides this
        
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(PRIMARY_DARK);
        
        // Ensure the dashboard doesn't re-open if this window is closed
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
               
            }
        });

        // --- Header Panel ---
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(PRIMARY_DARK.darker());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
        
        JLabel headerLabel = new JLabel("Meter Data Quality Feedback", JLabel.CENTER);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        headerLabel.setForeground(ACCENT_GOLD);
        headerPanel.add(headerLabel);
        add(headerPanel, BorderLayout.NORTH);

        // --- Main Content Panel ---
        // Using a central JScrollPane ensures content remains centered and scrollable if needed
        JPanel innerContentPanel = new JPanel();
        innerContentPanel.setLayout(new BoxLayout(innerContentPanel, BoxLayout.Y_AXIS));
        innerContentPanel.setBackground(PRIMARY_DARK);
        innerContentPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        
        // 1. Rating Prompt
        JLabel promptLabel = new JLabel("How would you rate the accuracy and clarity of your Meter Data?", JLabel.CENTER);
        promptLabel.setFont(new Font("Segoe UI", Font.PLAIN, 24)); // Slightly larger font for full screen
        promptLabel.setForeground(SECONDARY_ACCENT);
        promptLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        innerContentPanel.add(promptLabel);
        innerContentPanel.add(Box.createVerticalStrut(40)); // Increased strut for spacing

        // 2. Interactive Star Panel
        JPanel starPanel = createStarRatingPanel();
        starPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        innerContentPanel.add(starPanel);
        innerContentPanel.add(Box.createVerticalStrut(50));
        
        // 3. Comment Box
        JLabel commentLabel = new JLabel("Optional: Add a comment or suggestion (Max 255 chars)", JLabel.LEFT);
        commentLabel.setFont(new Font("Segoe UI", Font.BOLD, 18)); // Slightly larger font
        commentLabel.setForeground(ACCENT_GOLD);
        commentLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JPanel commentLabelContainer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        commentLabelContainer.setBackground(PRIMARY_DARK);
        commentLabelContainer.add(commentLabel);
        commentLabelContainer.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 0));
        commentLabelContainer.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        commentArea = new JTextArea(8, 60); // Made text area slightly larger
        commentArea.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        commentArea.setBorder(BorderFactory.createLineBorder(ACCENT_GOLD, 1));
        commentArea.setBackground(CARD_BACKGROUND);
        commentArea.setForeground(SECONDARY_ACCENT);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        
        JScrollPane scrollPane = new JScrollPane(commentArea);
        scrollPane.setMaximumSize(new Dimension(800, 150)); // Set max size for central appearance
        scrollPane.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        innerContentPanel.add(commentLabelContainer);
        innerContentPanel.add(Box.createVerticalStrut(10));
        innerContentPanel.add(scrollPane);
        innerContentPanel.add(Box.createVerticalStrut(50));

        // 4. Submit Button
        JButton submitButton = createSubmitButton();
        submitButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        innerContentPanel.add(submitButton);

        // Wrap the inner content panel in a container to center it vertically
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(PRIMARY_DARK);
        centerWrapper.add(innerContentPanel);
        
        add(centerWrapper, BorderLayout.CENTER);
        setVisible(true);
    }
    
    /** Creates the 5-star interactive panel. */
    private JPanel createStarRatingPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 0)); // Increased gap between stars
        panel.setBackground(PRIMARY_DARK);
        
        // Unicode Star Character
        String STAR_CHAR = "★"; 

        for (int i = 0; i < 5; i++) {
            final int starValue = i + 1;
            JLabel star = new JLabel(STAR_CHAR);
            star.setFont(new Font("Segoe UI Symbol", Font.BOLD, 80)); // Larger font for full screen
            star.setForeground(STAR_EMPTY);
            star.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            
            star.addMouseListener(new MouseAdapter() {
                // Handle click to set rating
                @Override
                public void mouseClicked(MouseEvent e) {
                    setCurrentRating(starValue);
                }

                // Handle hover for visual feedback (temporary highlight)
                @Override
                public void mouseEntered(MouseEvent e) {
                    highlightStars(starValue, true);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    // Revert to current official rating on exit
                    highlightStars(currentRating, false);
                }
            });
            
            starLabels[i] = star;
            panel.add(star);
        }
        return panel;
    }
    
    /** Updates the visual state of the stars based on the given rating. */
    private void setCurrentRating(int rating) {
        currentRating = rating;
        highlightStars(rating, false);
    }
    
    /** Highlights stars up to 'rating'. If 'isHover' is true, colors are temporary. */
    private void highlightStars(int rating, boolean isHover) {
        // Use a slightly brighter color for hover to create visual feedback
        Color activeColor = isHover ? STAR_FILLED.brighter() : STAR_FILLED;
        
        for (int i = 0; i < 5; i++) {
            if (i < rating) {
                starLabels[i].setForeground(activeColor);
            } else {
                starLabels[i].setForeground(STAR_EMPTY);
            }
        }
    }

    /** Creates and styles the Submit button. */
    private JButton createSubmitButton() {
        JButton button = new JButton("Submit Rating & Logout");
        button.setFont(new Font("Segoe UI", Font.BOLD, 20)); // Larger font
        button.setBackground(ACCENT_GOLD);
        button.setForeground(PRIMARY_DARK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(15, 40, 15, 40)); // Larger padding
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> submitRating());
        return button;
    }

    /** Handles the database insertion for the rating. */
    private void submitRating() {
        if (currentRating == 0) {
            JOptionPane.showMessageDialog(this, "Please select a star rating before submitting.", "Missing Rating", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String comment = commentArea.getText().trim();
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
                
                // Assuming you have a table named 'data_quality_ratings'
                String sql = "INSERT INTO data_quality_ratings (username, rating_score, comments, submission_time) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, customerUsername);
                    ps.setInt(2, currentRating);
                    ps.setString(3, comment.isEmpty() ? null : comment);
                    ps.setTimestamp(4, new Timestamp(new Date().getTime()));
                    
                    int rowsAffected = ps.executeUpdate();
                    
                    if (rowsAffected > 0) {
                        JOptionPane.showMessageDialog(this, 
                            "Thank you for your feedback (Rating: " + currentRating + "/5)! Logging out now.", 
                            "Rating Submitted", 
                            JOptionPane.INFORMATION_MESSAGE);
                        dispose(); // Close the rating window
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to record rating.", "DB Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database connection error or table issue: " + ex.getMessage(), "System Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}