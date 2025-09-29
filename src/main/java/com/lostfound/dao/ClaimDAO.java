package com.lostfound.dao;

import com.lostfound.model.Claim;
import com.lostfound.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClaimDAO {
    
    public boolean createClaim(Claim claim) {
        String sql = "INSERT INTO Claims (lost_item_id, found_item_id, claimer_user_id, claim_details) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            if (claim.getLostItemId() != null) {
                stmt.setInt(1, claim.getLostItemId());
            } else {
                stmt.setNull(1, Types.INTEGER);
            }
            
            if (claim.getFoundItemId() != null) {
                stmt.setInt(2, claim.getFoundItemId());
            } else {
                stmt.setNull(2, Types.INTEGER);
            }
            
            stmt.setInt(3, claim.getClaimerUserId());
            stmt.setString(4, claim.getClaimDetails());
            
            int result = stmt.executeUpdate();
            
            if (result > 0) {
                ResultSet keys = stmt.getGeneratedKeys();
                if (keys.next()) {
                    claim.setClaimId(keys.getInt(1));
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error creating claim: " + e.getMessage());
        }
        
        return false;
    }
    
    public List<Claim> getAllClaims() {
        List<Claim> claims = new ArrayList<>();
        String sql = "SELECT * FROM Claims ORDER BY claim_date DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Claim claim = mapResultSetToClaim(rs);
                claims.add(claim);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting all claims: " + e.getMessage());
        }
        
        return claims;
    }
    
    public List<Claim> getClaimsByUser(int userId) {
        List<Claim> claims = new ArrayList<>();
        String sql = "SELECT * FROM Claims WHERE claimer_user_id = ? ORDER BY claim_date DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Claim claim = mapResultSetToClaim(rs);
                claims.add(claim);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting claims by user: " + e.getMessage());
        }
        
        return claims;
    }
    
    public List<Claim> getPendingClaims() {
        List<Claim> claims = new ArrayList<>();
        String sql = "SELECT * FROM Claims WHERE status = 'pending' ORDER BY claim_date ASC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Claim claim = mapResultSetToClaim(rs);
                claims.add(claim);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting pending claims: " + e.getMessage());
        }
        
        return claims;
    }
    
    public boolean updateClaimStatus(int claimId, String status) {
        String sql = "UPDATE Claims SET status = ? WHERE claim_id = ?";
        
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, status);
                stmt.setInt(2, claimId);
                
                int result = stmt.executeUpdate();
                
                if (result > 0 && "approved".equals(status)) {
                    // Update item statuses when claim is approved
                    updateItemStatusesForApprovedClaim(conn, claimId);
                }
                
                conn.commit();
                return result > 0;
                
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
            
        } catch (SQLException e) {
            System.err.println("Error updating claim status: " + e.getMessage());
        }
        
        return false;
    }
    
    private void updateItemStatusesForApprovedClaim(Connection conn, int claimId) throws SQLException {
        String getClaimSql = "SELECT lost_item_id, found_item_id FROM Claims WHERE claim_id = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(getClaimSql)) {
            stmt.setInt(1, claimId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Integer lostItemId = rs.getObject("lost_item_id", Integer.class);
                Integer foundItemId = rs.getObject("found_item_id", Integer.class);
                
                if (lostItemId != null) {
                    String updateLostSql = "UPDATE LostItems SET status = 'returned' WHERE item_id = ?";
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateLostSql)) {
                        updateStmt.setInt(1, lostItemId);
                        updateStmt.executeUpdate();
                    }
                }
                
                if (foundItemId != null) {
                    String updateFoundSql = "UPDATE FoundItems SET status = 'returned' WHERE found_item_id = ?";
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateFoundSql)) {
                        updateStmt.setInt(1, foundItemId);
                        updateStmt.executeUpdate();
                    }
                }
            }
        }
    }
    
    public Claim getClaimById(int claimId) {
        String sql = "SELECT * FROM Claims WHERE claim_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, claimId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToClaim(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting claim by ID: " + e.getMessage());
        }
        
        return null;
    }
    
    private Claim mapResultSetToClaim(ResultSet rs) throws SQLException {
        Claim claim = new Claim();
        claim.setClaimId(rs.getInt("claim_id"));
        
        Integer lostItemId = rs.getObject("lost_item_id", Integer.class);
        claim.setLostItemId(lostItemId);
        
        Integer foundItemId = rs.getObject("found_item_id", Integer.class);
        claim.setFoundItemId(foundItemId);
        
        claim.setClaimerUserId(rs.getInt("claimer_user_id"));
        claim.setClaimDetails(rs.getString("claim_details"));
        claim.setStatus(rs.getString("status"));
        
        Timestamp claimDate = rs.getTimestamp("claim_date");
        if (claimDate != null) {
            claim.setClaimDate(claimDate.toLocalDateTime());
        }
        
        return claim;
    }
}