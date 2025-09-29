package com.lostfound.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class FoundItem {
    private int foundItemId;
    private int userId;
    private String itemName;
    private String description;
    private String category;
    private String locationFound;
    private LocalDate dateFound;
    private String status;
    private String imageUrl;
    private LocalDateTime createdAt;
    
    public FoundItem() {}
    
    public FoundItem(int userId, String itemName, String description, String category,
                    String locationFound, LocalDate dateFound, String imageUrl) {
        this.userId = userId;
        this.itemName = itemName;
        this.description = description;
        this.category = category;
        this.locationFound = locationFound;
        this.dateFound = dateFound;
        this.imageUrl = imageUrl;
        this.status = "found";
    }
    
    // Getters and Setters
    public int getFoundItemId() { return foundItemId; }
    public void setFoundItemId(int foundItemId) { this.foundItemId = foundItemId; }
    
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public String getLocationFound() { return locationFound; }
    public void setLocationFound(String locationFound) { this.locationFound = locationFound; }
    
    public LocalDate getDateFound() { return dateFound; }
    public void setDateFound(LocalDate dateFound) { this.dateFound = dateFound; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    @Override
    public String toString() {
        return "FoundItem{" +
                "foundItemId=" + foundItemId +
                ", itemName='" + itemName + '\'' +
                ", category='" + category + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}