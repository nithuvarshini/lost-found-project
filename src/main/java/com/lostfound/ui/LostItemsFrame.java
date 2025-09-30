package com.lostfound.ui;

import com.lostfound.dao.LostItemDAO;
import com.lostfound.model.LostItem;
import com.lostfound.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class LostItemsFrame extends JFrame {
    private User currentUser;
    private DashboardFrame parentFrame;
    private LostItemDAO lostItemDAO;
    private JTable itemsTable;
    private DefaultTableModel tableModel;
    private JTextField categoryFilter;
    private JTextField locationFilter;
    private JTextField startDateFilter;
    private JTextField endDateFilter;
    
    public LostItemsFrame(User user, DashboardFrame parent) {
        this.currentUser = user;
        this.parentFrame = parent;
        this.lostItemDAO = new LostItemDAO();
        initializeComponents();
        loadLostItems();
    }
    
    private void initializeComponents() {
        setTitle("Lost Items Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(parentFrame);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Top panel with filters and add button
        JPanel topPanel = new JPanel(new BorderLayout());
        
        // Filter panel
        JPanel filterPanel = new JPanel(new FlowLayout());
        filterPanel.add(new JLabel("Category:"));
        categoryFilter = new JTextField(10);
        filterPanel.add(categoryFilter);
        
        filterPanel.add(new JLabel("Location:"));
        locationFilter = new JTextField(10);
        filterPanel.add(locationFilter);
        
        filterPanel.add(new JLabel("Start Date (YYYY-MM-DD):"));
        startDateFilter = new JTextField(10);
        filterPanel.add(startDateFilter);
        
        filterPanel.add(new JLabel("End Date (YYYY-MM-DD):"));
        endDateFilter = new JTextField(10);
        filterPanel.add(endDateFilter);
        
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> searchItems());
        filterPanel.add(searchButton);
        
        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> clearFilters());
        filterPanel.add(clearButton);
        
        topPanel.add(filterPanel, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("Add Lost Item");
        addButton.addActionListener(e -> addLostItem());
        buttonPanel.add(addButton);
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadLostItems());
        buttonPanel.add(refreshButton);
        
        JButton viewDetailsButton = new JButton("View Details");
        viewDetailsButton.addActionListener(e -> viewItemDetails());
        buttonPanel.add(viewDetailsButton);
        
        JButton updateButton = new JButton("Update Item");
        updateButton.addActionListener(e -> updateItem());
        buttonPanel.add(updateButton);
        
        topPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        mainPanel.add(topPanel, BorderLayout.NORTH);
        
        // Table
        String[] columnNames = {"ID", "Item Name", "Category", "Location", "Date Lost", "Status", "Owner"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        itemsTable = new JTable(tableModel);
        itemsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(itemsTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Bottom panel
        JPanel bottomPanel = new JPanel(new FlowLayout());
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        bottomPanel.add(closeButton);
        
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void loadLostItems() {
        tableModel.setRowCount(0);
        List<LostItem> items = lostItemDAO.getAllLostItems();
        
        for (LostItem item : items) {
            Object[] row = {
                item.getItemId(),
                item.getItemName(),
                item.getCategory(),
                item.getLastKnownLocation(),
                item.getDateLost(),
                item.getStatus(),
                "User " + item.getUserId()
            };
            tableModel.addRow(row);
        }
    }
    
    private void searchItems() {
        String category = categoryFilter.getText().trim();
        String location = locationFilter.getText().trim();
        String startDateStr = startDateFilter.getText().trim();
        String endDateStr = endDateFilter.getText().trim();
        
        LocalDate startDate = null;
        LocalDate endDate = null;
        
        try {
            if (!startDateStr.isEmpty()) {
                startDate = LocalDate.parse(startDateStr);
            }
            if (!endDateStr.isEmpty()) {
                endDate = LocalDate.parse(endDateStr);
            }
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this,
                "Invalid date format. Please use YYYY-MM-DD format.",
                "Date Format Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        tableModel.setRowCount(0);
        List<LostItem> items = lostItemDAO.searchLostItems(
            category.isEmpty() ? null : category,
            location.isEmpty() ? null : location,
            startDate,
            endDate
        );
        
        for (LostItem item : items) {
            Object[] row = {
                item.getItemId(),
                item.getItemName(),
                item.getCategory(),
                item.getLastKnownLocation(),
                item.getDateLost(),
                item.getStatus(),
                "User " + item.getUserId()
            };
            tableModel.addRow(row);
        }
    }
    
    private void clearFilters() {
        categoryFilter.setText("");
        locationFilter.setText("");
        startDateFilter.setText("");
        endDateFilter.setText("");
        loadLostItems();
    }
    
    private void addLostItem() {
        new AddLostItemDialog(this, currentUser).setVisible(true);
    }
    
    private void viewItemDetails() {
        int selectedRow = itemsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select an item to view details.",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int itemId = (Integer) tableModel.getValueAt(selectedRow, 0);
        LostItem item = lostItemDAO.getLostItemById(itemId);
        
        if (item != null) {
            new ItemDetailsDialog(this, item).setVisible(true);
        }
    }
    
    private void updateItem() {
        int selectedRow = itemsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select an item to update.",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int itemId = (Integer) tableModel.getValueAt(selectedRow, 0);
        LostItem item = lostItemDAO.getLostItemById(itemId);
        
        if (item != null) {
            if (item.getUserId() != currentUser.getUserId()) {
                JOptionPane.showMessageDialog(this,
                    "You are not authorized to update this item.",
                    "Authorization Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            new UpdateLostItemDialog(this, currentUser, item).setVisible(true);
        }
    }
    
    public void refreshTable() {
        loadLostItems();
    }
}