package com.lostfound.ui;

import com.lostfound.dao.MatchDAO;
import com.lostfound.model.Match;
import com.lostfound.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AllMatchesFrame extends JFrame {
    private User currentUser;
    private DashboardFrame parentFrame;
    private MatchDAO matchDAO;
    private JTable matchesTable;
    private DefaultTableModel tableModel;
    
    public AllMatchesFrame(User user, DashboardFrame parent) {
        this.currentUser = user;
        this.parentFrame = parent;
        this.matchDAO = new MatchDAO();
        initializeComponents();
        loadAllMatches();
    }
    
    private void initializeComponents() {
        setTitle("All System Matches");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 500);
        setLocationRelativeTo(parentFrame);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Table
        String[] columnNames = {"Match ID", "Lost Item", "Found Item", "Lost By", "Found By", "Score", "Status"};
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
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadAllMatches());
        bottomPanel.add(refreshButton);
        
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        bottomPanel.add(closeButton);
        
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void loadAllMatches() {
        tableModel.setRowCount(0);
        List<Match> matches = matchDAO.getActiveMatches();
        
        for (Match match : matches) {
            Object[] row = {
                match.getMatchId(),
                match.getLostItemName(),
                match.getFoundItemName(),
                match.getLostByUser(),
                match.getFoundByUser(),
                match.getMatchScore(),
                match.getMatchStatus()
            };
            tableModel.addRow(row);
        }
    }
}