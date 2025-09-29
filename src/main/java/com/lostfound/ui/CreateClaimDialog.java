package com.lostfound.ui;

import com.lostfound.dao.ClaimDAO;
import com.lostfound.model.Claim;
import com.lostfound.model.LostItem;
import com.lostfound.model.FoundItem;
import com.lostfound.model.User;

import javax.swing.*;
import java.awt.*;

public class CreateClaimDialog extends JDialog {
    private User currentUser;
    private JFrame parentFrame;
    private ClaimDAO claimDAO;
    private LostItem lostItem;
    private FoundItem foundItem;
    
    private JTextArea claimDetailsArea;
    
    public CreateClaimDialog(JFrame parent, User user, LostItem lostItem, FoundItem foundItem) {
        super(parent, "Create Claim", true);
        this.parentFrame = parent;
        this.currentUser = user;
        this.lostItem = lostItem;
        this.foundItem = foundItem;
        this.claimDAO = new ClaimDAO();
        initializeComponents();
    }
    
    private void initializeComponents() {
        setSize(500, 300);
        setLocationRelativeTo(parentFrame);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Info panel
        JPanel infoPanel = new JPanel(new GridLayout(2, 1));
        if (lostItem != null) {
            infoPanel.add(new JLabel("Claiming Lost Item: " + lostItem.getItemName()));
        }
        if (foundItem != null) {
            infoPanel.add(new JLabel("Claiming Found Item: " + foundItem.getItemName()));
        }
        mainPanel.add(infoPanel, BorderLayout.NORTH);
        
        // Details panel
        JPanel detailsPanel = new JPanel(new BorderLayout());
        detailsPanel.add(new JLabel("Claim Details (explain why this item belongs to you):"), BorderLayout.NORTH);
        
        claimDetailsArea = new JTextArea(8, 40);
        claimDetailsArea.setLineWrap(true);
        claimDetailsArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(claimDetailsArea);
        detailsPanel.add(scrollPane, BorderLayout.CENTER);
        
        mainPanel.add(detailsPanel, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton submitButton = new JButton("Submit Claim");
        submitButton.addActionListener(e -> submitClaim());
        buttonPanel.add(submitButton);
        
        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());
        buttonPanel.add(cancelButton);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        getRootPane().setDefaultButton(submitButton);
    }
    
    private void submitClaim() {
        String claimDetails = claimDetailsArea.getText().trim();
        
        if (claimDetails.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please provide details for your claim.",
                "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Claim claim = new Claim(
            lostItem != null ? lostItem.getItemId() : null,
            foundItem != null ? foundItem.getFoundItemId() : null,
            currentUser.getUserId(),
            claimDetails
        );
        
        if (claimDAO.createClaim(claim)) {
            JOptionPane.showMessageDialog(this,
                "Claim submitted successfully! You will be notified when it's reviewed.",
                "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                "Failed to submit claim. Please try again.",
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}