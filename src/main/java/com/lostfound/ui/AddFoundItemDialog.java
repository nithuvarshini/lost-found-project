package com.lostfound.ui;

import com.lostfound.dao.FoundItemDAO;
import com.lostfound.model.FoundItem;
import com.lostfound.model.User;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class AddFoundItemDialog extends JDialog {
    private User currentUser;
    private FoundItemsFrame parentFrame;
    private FoundItemDAO foundItemDAO;
    
    private JTextField itemNameField;
    private JTextArea descriptionArea;
    private JComboBox<String> categoryComboBox;
    private JTextField locationField;
    private JTextField dateFoundField;
    private JTextField imageUrlField;
    
    public AddFoundItemDialog(FoundItemsFrame parent, User user) {
        super(parent, "Add Found Item", true);
        this.parentFrame = parent;
        this.currentUser = user;
        this.foundItemDAO = new FoundItemDAO();
        initializeComponents();
    }
    
    private void initializeComponents() {
        setSize(500, 400);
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
        
        // Description
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Description:"), gbc);
        
        gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH;
        descriptionArea = new JTextArea(4, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane descScrollPane = new JScrollPane(descriptionArea);
        mainPanel.add(descScrollPane, gbc);
        
        // Category
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Category:"), gbc);
        
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        String[] categories = {"Electronics", "Jewelry", "Personal Items", "Bags", "Keys", "Documents", "Clothing", "Other"};
        categoryComboBox = new JComboBox<>(categories);
        categoryComboBox.setEditable(true);
        mainPanel.add(categoryComboBox, gbc);
        
        // Location Found
        gbc.gridx = 0; gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Location Found:*"), gbc);
        
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        locationField = new JTextField(20);
        mainPanel.add(locationField, gbc);
        
        // Date Found
        gbc.gridx = 0; gbc.gridy = 4; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Date Found (YYYY-MM-DD):*"), gbc);
        
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        dateFoundField = new JTextField(20);
        dateFoundField.setText(LocalDate.now().toString());
        mainPanel.add(dateFoundField, gbc);
        
        // Image URL
        gbc.gridx = 0; gbc.gridy = 5; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Image URL:"), gbc);
        
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        imageUrlField = new JTextField(20);
        mainPanel.add(imageUrlField, gbc);
        
        // Buttons
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.NONE;
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(e -> saveFoundItem());
        buttonPanel.add(saveButton);
        
        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());
        buttonPanel.add(cancelButton);
        
        mainPanel.add(buttonPanel, gbc);
        
        add(mainPanel);
        getRootPane().setDefaultButton(saveButton);
    }
    
    private void saveFoundItem() {
        String itemName = itemNameField.getText().trim();
        String description = descriptionArea.getText().trim();
        String category = (String) categoryComboBox.getSelectedItem();
        String location = locationField.getText().trim();
        String dateFoundStr = dateFoundField.getText().trim();
        String imageUrl = imageUrlField.getText().trim();
        
        if (itemName.isEmpty() || location.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Item name and location are required.");
            return;
        }
        
        try {
            LocalDate dateFound = LocalDate.parse(dateFoundStr);
            
            FoundItem foundItem = new FoundItem(
                currentUser.getUserId(),
                itemName,
                description.isEmpty() ? null : description,
                category,
                location,
                dateFound,
                imageUrl.isEmpty() ? null : imageUrl
            );
            
            if (foundItemDAO.addFoundItem(foundItem)) {
                JOptionPane.showMessageDialog(this, "Found item added successfully!");
                parentFrame.refreshTable();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add found item.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Please use YYYY-MM-DD.");
        }
    }
}