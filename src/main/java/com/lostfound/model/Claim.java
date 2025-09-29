package com.lostfound.model;

import java.time.LocalDateTime;

public class Claim {
    private int claimId;
    private Integer lostItemId;
    private Integer foundItemId;
    private int claimerUserId;
    private String claimDetails;
    private LocalDateTime claimDate;
    private String status;
    
    public Claim() {}
    
    public Claim(Integer lostItemId, Integer foundItemId, int claimerUserId, String claimDetails) {
        this.lostItemId = lostItemId;
        this.foundItemId = foundItemId;
        this.claimerUserId = claimerUserId;
        this.claimDetails = claimDetails;
        this.status = "pending";
    }
    
    // Getters and Setters
    public int getClaimId() { return claimId; }
    public void setClaimId(int claimId) { this.claimId = claimId; }
    
    public Integer getLostItemId() { return lostItemId; }
    public void setLostItemId(Integer lostItemId) { this.lostItemId = lostItemId; }
    
    public Integer getFoundItemId() { return foundItemId; }
    public void setFoundItemId(Integer foundItemId) { this.foundItemId = foundItemId; }
    
    public int getClaimerUserId() { return claimerUserId; }
    public void setClaimerUserId(int claimerUserId) { this.claimerUserId = claimerUserId; }
    
    public String getClaimDetails() { return claimDetails; }
    public void setClaimDetails(String claimDetails) { this.claimDetails = claimDetails; }
    
    public LocalDateTime getClaimDate() { return claimDate; }
    public void setClaimDate(LocalDateTime claimDate) { this.claimDate = claimDate; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    @Override
    public String toString() {
        return "Claim{" +
                "claimId=" + claimId +
                ", lostItemId=" + lostItemId +
                ", foundItemId=" + foundItemId +
                ", status='" + status + '\'' +
                '}';
    }
}