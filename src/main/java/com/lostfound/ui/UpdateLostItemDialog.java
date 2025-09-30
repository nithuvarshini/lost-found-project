package com.lostfound.ui;

import com.lostfound.dao.LostItemDAO;
import com.lostfound.model.LostItem;
import com.lostfound.model.User;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class UpdateLostItemDialog extends JDialog {
    private User currentUser;
    private LostItemsFrame parentFrame;
    private LostItemDAO lostItemDAO;
    private LostItem item;
    
    private JTextField itemNameField;
    private JComboBox<String> categoryComboBox;
    private JTextField locationField;
    private JTextField dateLostField;
    
    public UpdateLostItemDialog(LostItemsFrame parent, User user, LostItem item) {
        super(parent, "Update Lost Item", true);
        this.parentFrame = parent;
        this.currentUser = user;
        this.item = item;
        this.lostItemDAO = new LostItemDAO();
        initializeComponents();
        populateFields();
    }
    
    private void initializeComponents() {
        setSize(400, 250);
        setLocationRelativeTo(parentFrame);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Item Name
        gbc.gridx = 0; gbc.gridy = 0;
        mainPanel.add(new JLabel("Item Name:*"), gbc);
        
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        itemNameField = new JTextField(20);
        mainPanel.add(itemNameField, gbc);
        
        // Category
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Category:"), gbc);
        
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        String[] categories = {"Electronics", "Jewelry", "Personal Items", "Bags", "Keys", "Documents", "Clothing", "Other"};
        categoryComboBox = new JComboBox<>(categories);
        categoryComboBox.setEditable(true);
        mainPanel.add(categoryComboBox, gbc);
        
        // Location
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Last Known Location:*"), gbc);
        
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        locationField = new JTextField(20);
        mainPanel.add(locationField, gbc);
        
        // Date Lost
        gbc.gridx = 0; gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Date Lost (YYYY-MM-DD):*"), gbc);
        
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        dateLostField = new JTextField(20);
        mainPanel.add(dateLostField, gbc);
        
        // Buttons
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.NONE;
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        JButton updateButton = new JButton("Update");
        updateButton.addActionListener(e -> updateItem());
        buttonPanel.add(updateButton);
        
        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());
        buttonPanel.add(cancelButton);
        
        mainPanel.add(buttonPanel, gbc);
        
        add(mainPanel);
        getRootPane().setDefaultButton(updateButton);
    }
    
    private void populateFields() {
        itemNameField.setText(item.getItemName());
        categoryComboBox.setSelectedItem(item.getCategory());
        locationField.setText(item.getLastKnownLocation());
        dateLostField.setText(item.getDateLost().toString());
    }
    
    private void updateItem() {
        String itemName = itemNameField.getText().trim();
        String category = (String) categoryComboBox.getSelectedItem();
        String location = locationField.getText().trim();
        String dateLostStr = dateLostField.getText().trim();
        
        // Validation
        if (itemName.isEmpty() || location.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Item name and location are required.",
                "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        LocalDate dateLost;
        try {
            dateLost = LocalDate.parse(dateLostStr);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                "Invalid date format. Please use YYYY-MM-DD format.",
                "Date Format Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (dateLost.isAfter(LocalDate.now())) {
            JOptionPane.showMessageDialog(this,
                "Date lost cannot be in the future.",
                "Date Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Update item
        item.setItemName(itemName);
        item.setCategory(category);
        item.setLastKnownLocation(location);
        item.setDateLost(dateLost);
        
        try {
            if (lostItemDAO.updateLostItem(item, currentUser.getUserId())) {
                JOptionPane.showMessageDialog(this,
                    "Lost item updated successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                
                parentFrame.refreshTable();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                    "Failed to update lost item. Please try again.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SecurityException e) {
            JOptionPane.showMessageDialog(this,
                e.getMessage(),
                "Authorization Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}