package com.lostfound.ui;

import com.lostfound.model.LostItem;
import javax.swing.*;
import java.awt.*;

public class ItemDetailsDialog extends JDialog {
    private LostItem item;
    
    public ItemDetailsDialog(JFrame parent, LostItem item) {
        super(parent, "Lost Item Details", true);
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
            "Item Details\n\n" +
            "ID: %d\n" +
            "Name: %s\n" +
            "Category: %s\n" +
            "Description: %s\n" +
            "Last Known Location: %s\n" +
            "Date Lost: %s\n" +
            "Status: %s\n" +
            "Image URL: %s\n" +
            "Created: %s",
            item.getItemId(),
            item.getItemName(),
            item.getCategory(),
            item.getDescription(),
            item.getLastKnownLocation(),
            item.getDateLost(),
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