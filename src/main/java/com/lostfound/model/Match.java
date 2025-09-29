package com.lostfound.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Match {
    private int matchId;
    private int lostId;
    private int foundId;
    private BigDecimal matchScore;
    private String matchStatus;
    private LocalDateTime matchedAt;
    
    // Additional fields for display
    private String lostItemName;
    private String foundItemName;
    private String lostByUser;
    private String foundByUser;
    
    public Match() {}
    
    public Match(int lostId, int foundId, BigDecimal matchScore) {
        this.lostId = lostId;
        this.foundId = foundId;
        this.matchScore = matchScore;
        this.matchStatus = "pending";
    }
    
    // Getters and Setters
    public int getMatchId() { return matchId; }
    public void setMatchId(int matchId) { this.matchId = matchId; }
    
    public int getLostId() { return lostId; }
    public void setLostId(int lostId) { this.lostId = lostId; }
    
    public int getFoundId() { return foundId; }
    public void setFoundId(int foundId) { this.foundId = foundId; }
    
    public BigDecimal getMatchScore() { return matchScore; }
    public void setMatchScore(BigDecimal matchScore) { this.matchScore = matchScore; }
    
    public String getMatchStatus() { return matchStatus; }
    public void setMatchStatus(String matchStatus) { this.matchStatus = matchStatus; }
    
    public LocalDateTime getMatchedAt() { return matchedAt; }
    public void setMatchedAt(LocalDateTime matchedAt) { this.matchedAt = matchedAt; }
    
    public String getLostItemName() { return lostItemName; }
    public void setLostItemName(String lostItemName) { this.lostItemName = lostItemName; }
    
    public String getFoundItemName() { return foundItemName; }
    public void setFoundItemName(String foundItemName) { this.foundItemName = foundItemName; }
    
    public String getLostByUser() { return lostByUser; }
    public void setLostByUser(String lostByUser) { this.lostByUser = lostByUser; }
    
    public String getFoundByUser() { return foundByUser; }
    public void setFoundByUser(String foundByUser) { this.foundByUser = foundByUser; }
    
    @Override
    public String toString() {
        return "Match{" +
                "matchId=" + matchId +
                ", lostItemName='" + lostItemName + '\'' +
                ", foundItemName='" + foundItemName + '\'' +
                ", matchScore=" + matchScore +
                ", matchStatus='" + matchStatus + '\'' +
                '}';
    }
}