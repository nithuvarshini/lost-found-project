package com.lostfound.ui;

import com.lostfound.dao.MatchDAO;
import com.lostfound.model.Match;
import com.lostfound.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MatchesFrame extends JFrame {
    private User currentUser;
    private DashboardFrame parentFrame;
    private MatchDAO matchDAO;
    private JTable matchesTable;
    private DefaultTableModel tableModel;
    
    public MatchesFrame(User user, DashboardFrame parent) {
        this.currentUser = user;
        this.parentFrame = parent;
        this.matchDAO = new MatchDAO();
        initializeComponents();
        loadMatches();
    }
    
    private void initializeComponents() {
        setTitle("Item Matches");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(parentFrame);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Table
        String[] columnNames = {"Match ID", "Lost Item", "Found Item", "Score", "Status", "Date"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        matchesTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(matchesTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Bottom panel
        JPanel bottomPanel = new JPanel(new FlowLayout());
        JButton confirmButton = new JButton("Confirm Match");
        confirmButton.addActionListener(e -> confirmMatch());
        bottomPanel.add(confirmButton);
        
        JButton rejectButton = new JButton("Reject Match");
        rejectButton.addActionListener(e -> rejectMatch());
        bottomPanel.add(rejectButton);
        
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        bottomPanel.add(closeButton);
        
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void loadMatches() {
        tableModel.setRowCount(0);
        List<Match> matches = matchDAO.getMatchesForUser(currentUser.getUserId());
        
        for (Match match : matches) {
            Object[] row = {
                match.getMatchId(),
                match.getLostItemName(),
                match.getFoundItemName(),
                match.getMatchScore(),
                match.getMatchStatus(),
                match.getMatchedAt()
            };
            tableModel.addRow(row);
        }
    }
    
    private void confirmMatch() {
        int selectedRow = matchesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a match to confirm.");
            return;
        }
        
        int matchId = (Integer) tableModel.getValueAt(selectedRow, 0);
        if (matchDAO.updateMatchStatus(matchId, "confirmed")) {
            loadMatches();
            JOptionPane.showMessageDialog(this, "Match confirmed successfully!");
        }
    }
    
    private void rejectMatch() {
        int selectedRow = matchesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a match to reject.");
            return;
        }
        
        int matchId = (Integer) tableModel.getValueAt(selectedRow, 0);
        if (matchDAO.updateMatchStatus(matchId, "rejected")) {
            loadMatches();
            JOptionPane.showMessageDialog(this, "Match rejected successfully!");
        }
    }
}