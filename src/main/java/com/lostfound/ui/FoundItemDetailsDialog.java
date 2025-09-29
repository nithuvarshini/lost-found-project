package com.lostfound.ui;

import com.lostfound.model.FoundItem;
import javax.swing.*;
import java.awt.*;

public class FoundItemDetailsDialog extends JDialog {
    private FoundItem item;
    
    public FoundItemDetailsDialog(JFrame parent, FoundItem item) {
        super(parent, "Found Item Details", true);
        this.item = item;
        initializeComponents();
    }
    
    private void initializeComponents() {
        setSize(400, 300);
        setLocationRelativeTo(getParent());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        JTextArea detailsArea = new JTextArea();
        detailsArea.setEditable(false);
        detailsArea.setText(String.format(
            "Found Item Details\n\n" +
            "ID: %d\n" +
            "Name: %s\n" +
            "Category: %s\n" +
            "Description: %s\n" +
            "Location Found: %s\n" +
            "Date Found: %s\n" +
            "Status: %s\n" +
            "Image URL: %s\n" +
            "Created: %s",
            item.getFoundItemId(),
            item.getItemName(),
            item.getCategory(),
            item.getDescription(),
            item.getLocationFound(),
            item.getDateFound(),
            item.getStatus(),
            item.getImageUrl(),
            item.getCreatedAt()
        ));
        
        JScrollPane scrollPane = new JScrollPane(detailsArea);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
}