package com.lostfound.ui;

import com.lostfound.model.User;
import javax.swing.*;
import java.awt.*;

public class AdminFrame extends JFrame {
    private User currentUser;
    private DashboardFrame parentFrame;
    
    public AdminFrame(User user, DashboardFrame parent) {
        this.currentUser = user;
        this.parentFrame = parent;
        initializeComponents();
    }
    
    private void initializeComponents() {
        setTitle("Admin Panel");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(parentFrame);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        JLabel titleLabel = new JLabel("Admin Panel - System Logs and Management", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        
        JTextArea logArea = new JTextArea("Admin functionality - View system logs, manage users, and monitor system activity.");
        logArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(logArea);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
}