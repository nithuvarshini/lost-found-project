package com.lostfound.ui;

import com.lostfound.dao.FoundItemDAO;
import com.lostfound.model.FoundItem;
import com.lostfound.model.User;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class UpdateFoundItemDialog extends JDialog {
    private User currentUser;
    private FoundItemsFrame parentFrame;
    private FoundItemDAO foundItemDAO;
    private FoundItem item;
    
    private JTextField itemNameField;
    private JComboBox<String> categoryComboBox;
    private JTextField locationField;
    private JTextField dateFoundField;
    
    public UpdateFoundItemDialog(FoundItemsFrame parent, User user, FoundItem item) {
        super(parent, "Update Found Item", true);
        this.parentFrame = parent;
        this.currentUser = user;
        this.item = item;
        this.foundItemDAO = new FoundItemDAO();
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
        
        // Location Found
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Location Found:*"), gbc);
        
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        locationField = new JTextField(20);
        mainPanel.add(locationField, gbc);
        
        // Date Found
        gbc.gridx = 0; gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Date Found (YYYY-MM-DD):*"), gbc);
        
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        dateFoundField = new JTextField(20);
        mainPanel.add(dateFoundField, gbc);
        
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
        locationField.setText(item.getLocationFound());
        dateFoundField.setText(item.getDateFound().toString());
    }
    
    private void updateItem() {
        String itemName = itemNameField.getText().trim();
        String category = (String) categoryComboBox.getSelectedItem();
        String location = locationField.getText().trim();
        String dateFoundStr = dateFoundField.getText().trim();
        
        // Validation
        if (itemName.isEmpty() || location.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Item name and location are required.",
                "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        LocalDate dateFound;
        try {
            dateFound = LocalDate.parse(dateFoundStr);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                "Invalid date format. Please use YYYY-MM-DD format.",
                "Date Format Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (dateFound.isAfter(LocalDate.now())) {
            JOptionPane.showMessageDialog(this,
                "Date found cannot be in the future.",
                "Date Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Update item
        item.setItemName(itemName);
        item.setCategory(category);
        item.setLocationFound(location);
        item.setDateFound(dateFound);
        
        try {
            if (foundItemDAO.updateFoundItem(item, currentUser.getUserId())) {
                JOptionPane.showMessageDialog(this,
                    "Found item updated successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                
                parentFrame.refreshTable();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                    "Failed to update found item. Please try again.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SecurityException e) {
            JOptionPane.showMessageDialog(this,
                e.getMessage(),
                "Authorization Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}