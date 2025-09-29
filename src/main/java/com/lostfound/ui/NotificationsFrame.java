package com.lostfound.ui;

import com.lostfound.dao.NotificationDAO;
import com.lostfound.model.Notification;
import com.lostfound.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class NotificationsFrame extends JFrame {
    private User currentUser;
    private DashboardFrame parentFrame;
    private NotificationDAO notificationDAO;
    private JTable notificationsTable;
    private DefaultTableModel tableModel;
    
    public NotificationsFrame(User user, DashboardFrame parent) {
        this.currentUser = user;
        this.parentFrame = parent;
        this.notificationDAO = new NotificationDAO();
        initializeComponents();
        loadNotifications();
    }
    
    private void initializeComponents() {
        setTitle("Notifications");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(700, 400);
        setLocationRelativeTo(parentFrame);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Top panel with buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton markAllReadButton = new JButton("Mark All Read");
        markAllReadButton.addActionListener(e -> markAllRead());
        buttonPanel.add(markAllReadButton);
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadNotifications());
        buttonPanel.add(refreshButton);
        
        mainPanel.add(buttonPanel, BorderLayout.NORTH);
        
        // Table
        String[] columnNames = {"ID", "Message", "Type", "Read", "Date"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        notificationsTable = new JTable(tableModel);
        notificationsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        notificationsTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    markAsRead();
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(notificationsTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Bottom panel
        JPanel bottomPanel = new JPanel(new FlowLayout());
        JButton markReadButton = new JButton("Mark Selected Read");
        markReadButton.addActionListener(e -> markAsRead());
        bottomPanel.add(markReadButton);
        
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> {
            parentFrame.refreshNotifications();
            dispose();
        });
        bottomPanel.add(closeButton);
        
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void loadNotifications() {
        tableModel.setRowCount(0);
        List<Notification> notifications = notificationDAO.getNotificationsByUser(currentUser.getUserId());
        
        for (Notification notification : notifications) {
            Object[] row = {
                notification.getNotificationId(),
                notification.getMessage(),
                notification.getNotificationType(),
                notification.isRead() ? "Yes" : "No",
                notification.getCreatedAt()
            };
            tableModel.addRow(row);
        }
    }
    
    private void markAsRead() {
        int selectedRow = notificationsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a notification to mark as read.",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int notificationId = (Integer) tableModel.getValueAt(selectedRow, 0);
        
        if (notificationDAO.markAsRead(notificationId)) {
            loadNotifications();
        }
    }
    
    private void markAllRead() {
        if (notificationDAO.markAllAsRead(currentUser.getUserId())) {
            loadNotifications();
            JOptionPane.showMessageDialog(this,
                "All notifications marked as read.",
                "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}