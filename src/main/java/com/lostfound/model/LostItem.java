package com.lostfound.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class LostItem {
    private int itemId;
    private int userId;
    private String itemName;
    private String description;
    private String category;
    private String lastKnownLocation;
    private LocalDate dateLost;
    private String status;
    private String imageUrl;
    private LocalDateTime createdAt;
    
    public LostItem() {}
    
    public LostItem(int userId, String itemName, String description, String category, 
                   String lastKnownLocation, LocalDate dateLost, String imageUrl) {
        this.userId = userId;
        this.itemName = itemName;
        this.description = description;
        this.category = category;
        this.lastKnownLocation = lastKnownLocation;
        this.dateLost = dateLost;
        this.imageUrl = imageUrl;
        this.status = "lost";
    }
    
    // Getters and Setters
    public int getItemId() { return itemId; }
    public void setItemId(int itemId) { this.itemId = itemId; }
    
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public String getLastKnownLocation() { return lastKnownLocation; }
    public void setLastKnownLocation(String lastKnownLocation) { this.lastKnownLocation = lastKnownLocation; }
    
    public LocalDate getDateLost() { return dateLost; }
    public void setDateLost(LocalDate dateLost) { this.dateLost = dateLost; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    @Override
    public String toString() {
        return "LostItem{" +
                "itemId=" + itemId +
                ", itemName='" + itemName + '\'' +
                ", category='" + category + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}