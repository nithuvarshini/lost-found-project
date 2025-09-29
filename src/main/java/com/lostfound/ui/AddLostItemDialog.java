package com.lostfound.ui;

import com.lostfound.dao.LostItemDAO;
import com.lostfound.model.LostItem;
import com.lostfound.model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class AddLostItemDialog extends JDialog {
    private User currentUser;
    private LostItemsFrame parentFrame;
    private LostItemDAO lostItemDAO;
    
    private JTextField itemNameField;
    private JTextArea descriptionArea;
    private JComboBox<String> categoryComboBox;
    private JTextField locationField;
    private JTextField dateLostField;
    private JTextField imageUrlField;
    
    public AddLostItemDialog(LostItemsFrame parent, User user) {
        super(parent, "Add Lost Item", true);
        this.parentFrame = parent;
        this.currentUser = user;
        this.lostItemDAO = new LostItemDAO();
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
        
        // Location
        gbc.gridx = 0; gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Last Known Location:*"), gbc);
        
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        locationField = new JTextField(20);
        mainPanel.add(locationField, gbc);
        
        // Date Lost
        gbc.gridx = 0; gbc.gridy = 4; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Date Lost (YYYY-MM-DD):*"), gbc);
        
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        dateLostField = new JTextField(20);
        dateLostField.setText(LocalDate.now().toString());
        mainPanel.add(dateLostField, gbc);
        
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
        saveButton.addActionListener(new SaveActionListener());
        buttonPanel.add(saveButton);
        
        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());
        buttonPanel.add(cancelButton);
        
        mainPanel.add(buttonPanel, gbc);
        
        add(mainPanel);
        
        // Set default button
        getRootPane().setDefaultButton(saveButton);
    }
    
    private class SaveActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String itemName = itemNameField.getText().trim();
            String description = descriptionArea.getText().trim();
            String category = (String) categoryComboBox.getSelectedItem();
            String location = locationField.getText().trim();
            String dateLostStr = dateLostField.getText().trim();
            String imageUrl = imageUrlField.getText().trim();
            
            // Validation
            if (itemName.isEmpty()) {
                JOptionPane.showMessageDialog(AddLostItemDialog.this,
                    "Item name is required.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (location.isEmpty()) {
                JOptionPane.showMessageDialog(AddLostItemDialog.this,
                    "Last known location is required.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            LocalDate dateLost;
            try {
                dateLost = LocalDate.parse(dateLostStr);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(AddLostItemDialog.this,
                    "Invalid date format. Please use YYYY-MM-DD format.",
                    "Date Format Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (dateLost.isAfter(LocalDate.now())) {
                JOptionPane.showMessageDialog(AddLostItemDialog.this,
                    "Date lost cannot be in the future.",
                    "Date Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Create lost item
            LostItem lostItem = new LostItem(
                currentUser.getUserId(),
                itemName,
                description.isEmpty() ? null : description,
                category,
                location,
                dateLost,
                imageUrl.isEmpty() ? null : imageUrl
            );
            
            if (lostItemDAO.addLostItem(lostItem)) {
                JOptionPane.showMessageDialog(AddLostItemDialog.this,
                    "Lost item added successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                
                parentFrame.refreshTable();
                dispose();
            } else {
                JOptionPane.showMessageDialog(AddLostItemDialog.this,
                    "Failed to add lost item. Please try again.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}