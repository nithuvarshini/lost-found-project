package com.lostfound.ui;

import com.lostfound.dao.ClaimDAO;
import com.lostfound.model.Claim;
import com.lostfound.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ClaimsFrame extends JFrame {
    private User currentUser;
    private DashboardFrame parentFrame;
    private ClaimDAO claimDAO;
    private JTable claimsTable;
    private DefaultTableModel tableModel;
    
    public ClaimsFrame(User user, DashboardFrame parent) {
        this.currentUser = user;
        this.parentFrame = parent;
        this.claimDAO = new ClaimDAO();
        initializeComponents();
        loadClaims();
    }
    
    private void initializeComponents() {
        setTitle("My Claims");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(700, 400);
        setLocationRelativeTo(parentFrame);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Table
        String[] columnNames = {"Claim ID", "Lost Item ID", "Found Item ID", "Status", "Date", "Details"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        claimsTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(claimsTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Bottom panel
        JPanel bottomPanel = new JPanel(new FlowLayout());
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadClaims());
        bottomPanel.add(refreshButton);
        
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        bottomPanel.add(closeButton);
        
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void loadClaims() {
        tableModel.setRowCount(0);
        List<Claim> claims = claimDAO.getClaimsByUser(currentUser.getUserId());
        
        for (Claim claim : claims) {
            Object[] row = {
                claim.getClaimId(),
                claim.getLostItemId(),
                claim.getFoundItemId(),
                claim.getStatus(),
                claim.getClaimDate(),
                claim.getClaimDetails()
            };
            tableModel.addRow(row);
        }
    }
}