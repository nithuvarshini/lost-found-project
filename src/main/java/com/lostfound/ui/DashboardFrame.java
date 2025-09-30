package com.lostfound.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import com.lostfound.dao.NotificationDAO;
import com.lostfound.model.User;

public class DashboardFrame extends JFrame {

    private User currentUser;
    private NotificationDAO notificationDAO;
    private JLabel notificationCountLabel;

    public DashboardFrame(User user) {
        this.currentUser = user;
        this.notificationDAO = new NotificationDAO();
        initializeComponents();
        updateNotificationCount();
    }

    private void initializeComponents() {
        setTitle("Lost & Found Tracker - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        // Menu bar
        JMenuBar menuBar = new JMenuBar();

        JMenu userMenu = new JMenu("User");
        JMenuItem profileItem = new JMenuItem("Profile");
        profileItem.addActionListener(e -> showProfile());
        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.addActionListener(e -> logout());
        userMenu.add(profileItem);
        userMenu.addSeparator();
        userMenu.add(logoutItem);

        JMenu notificationMenu = new JMenu("Notifications");
        notificationCountLabel = new JLabel("0");
        notificationCountLabel.setForeground(Color.RED);
        notificationMenu.add(notificationCountLabel);
        JMenuItem viewNotificationsItem = new JMenuItem("View All");
        viewNotificationsItem.addActionListener(e -> showNotifications());
        notificationMenu.add(viewNotificationsItem);

        menuBar.add(userMenu);
        menuBar.add(notificationMenu);

        if ("admin".equals(currentUser.getRole())) {
            JMenu adminMenu = new JMenu("Admin");
            JMenuItem viewLogsItem = new JMenuItem("View Logs");
            viewLogsItem.addActionListener(e -> showAdminPanel());
            JMenuItem viewMatchesItem = new JMenuItem("View All Matches");
            viewMatchesItem.addActionListener(e -> showAllMatches());
            adminMenu.add(viewLogsItem);
            adminMenu.add(viewMatchesItem);
            menuBar.add(adminMenu);
        }

        setJMenuBar(menuBar);

        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout());

        // Welcome panel
        JPanel welcomePanel = new JPanel();
        welcomePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel welcomeLabel = new JLabel("Welcome, " + currentUser.getUsername() + "!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
        welcomePanel.add(welcomeLabel);
        mainPanel.add(welcomePanel, BorderLayout.NORTH);

        // Button panel
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(50, 100, 50, 100));

        JButton lostItemsButton = new JButton("Lost Items");
        lostItemsButton.setFont(new Font("Arial", Font.BOLD, 16));
        lostItemsButton.setPreferredSize(new Dimension(200, 100));
        lostItemsButton.addActionListener(e -> openLostItemsPanel());

        JButton foundItemsButton = new JButton("Found Items");
        foundItemsButton.setFont(new Font("Arial", Font.BOLD, 16));
        foundItemsButton.setPreferredSize(new Dimension(200, 100));
        foundItemsButton.addActionListener(e -> openFoundItemsPanel());

        JButton matchesButton = new JButton("View Matches");
        matchesButton.setFont(new Font("Arial", Font.BOLD, 16));
        matchesButton.setPreferredSize(new Dimension(200, 100));
        matchesButton.addActionListener(e -> openMatchesPanel());

        JButton claimsButton = new JButton("My Claims");
        claimsButton.setFont(new Font("Arial", Font.BOLD, 16));
        claimsButton.setPreferredSize(new Dimension(200, 100));
        claimsButton.addActionListener(e -> openClaimsPanel());

        buttonPanel.add(lostItemsButton);
        buttonPanel.add(foundItemsButton);
        buttonPanel.add(matchesButton);
        buttonPanel.add(claimsButton);

        mainPanel.add(buttonPanel, BorderLayout.CENTER);

        // Status panel
        JPanel statusPanel = new JPanel();
        statusPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel statusLabel = new JLabel("Role: " + currentUser.getRole().toUpperCase());
        statusPanel.add(statusLabel);
        mainPanel.add(statusPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void updateNotificationCount() {
        int count = notificationDAO.getUnreadCount(currentUser.getUserId());
        notificationCountLabel.setText(String.valueOf(count));
    }

    private void openLostItemsPanel() {
        new LostItemsFrame(currentUser, this).setVisible(true);
    }

    private void openFoundItemsPanel() {
        new FoundItemsFrame(currentUser, this).setVisible(true);
    }

    private void openMatchesPanel() {
        new MatchesFrame(currentUser, this).setVisible(true);
    }

    private void openClaimsPanel() {
        new ClaimsFrame(currentUser, this).setVisible(true);
    }

    private void showProfile() {
        String message = String.format(
                "User Profile\n\n"
                + "Username: %s\n"
                + "Email: %s\n"
                + "Phone: %s\n"
                + "Role: %s\n"
                + "Registration Date: %s",
                currentUser.getUsername(),
                currentUser.getEmail(),
                currentUser.getPhoneNumber(),
                currentUser.getRole(),
                currentUser.getRegistrationDate() != null
                ? currentUser.getRegistrationDate().toString() : "N/A"
        );

        JOptionPane.showMessageDialog(this, message, "User Profile", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showNotifications() {
        new NotificationsFrame(currentUser, this).setVisible(true);
    }

    private void showAdminPanel() {
        new AdminFrame(currentUser, this).setVisible(true);
    }

    private void showAllMatches() {
        new AllMatchesFrame(currentUser, this).setVisible(true);
    }

    private void logout() {
        int result = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION);

        if (result == JOptionPane.YES_OPTION) {
            new LoginFrame().setVisible(true);
            dispose();
        }
    }

    public void refreshNotifications() {
        updateNotificationCount();
    }
}
