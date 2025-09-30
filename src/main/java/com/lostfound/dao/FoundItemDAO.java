package com.lostfound.dao;

import com.lostfound.model.FoundItem;
import com.lostfound.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FoundItemDAO {
    
    public boolean addFoundItem(FoundItem item) {
        String sql = "CALL AddFoundItem(?, ?, ?, ?, ?, ?, ?, @found_item_id, @result)";
        
        try (Connection conn = DBConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {
            
            stmt.setInt(1, item.getUserId());
            stmt.setString(2, item.getItemName());
            stmt.setString(3, item.getDescription());
            stmt.setString(4, item.getCategory());
            stmt.setString(5, item.getLocationFound());
            stmt.setDate(6, Date.valueOf(item.getDateFound()));
            stmt.setString(7, item.getImageUrl());
            
            stmt.execute();
            
            // Get the output parameters
            try (PreparedStatement getResult = conn.prepareStatement("SELECT @found_item_id, @result")) {
                ResultSet rs = getResult.executeQuery();
                if (rs.next()) {
                    int foundItemId = rs.getInt(1);
                    String result = rs.getString(2);
                    
                    if (result.startsWith("SUCCESS")) {
                        item.setFoundItemId(foundItemId);
                        return true;
                    } else {
                        System.err.println("Error adding found item: " + result);
                    }
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error adding found item: " + e.getMessage());
        }
        
        return false;
    }
    
    public List<FoundItem> getAllFoundItems() {
        List<FoundItem> items = new ArrayList<>();
        String sql = "SELECT * FROM FoundItems ORDER BY created_at DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                FoundItem item = mapResultSetToFoundItem(rs);
                items.add(item);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting all found items: " + e.getMessage());
        }
        
        return items;
    }
    
    public List<FoundItem> getFoundItemsByUser(int userId) {
        List<FoundItem> items = new ArrayList<>();
        String sql = "SELECT * FROM FoundItems WHERE user_id = ? ORDER BY created_at DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                FoundItem item = mapResultSetToFoundItem(rs);
                items.add(item);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting found items by user: " + e.getMessage());
        }
        
        return items;
    }
    
    public List<FoundItem> searchFoundItems(String category, String location, LocalDate startDate, LocalDate endDate) {
        List<FoundItem> items = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM FoundItems WHERE 1=1");
        List<Object> params = new ArrayList<>();
        
        if (category != null && !category.trim().isEmpty()) {
            sql.append(" AND category = ?");
            params.add(category);
        }
        
        if (location != null && !location.trim().isEmpty()) {
            sql.append(" AND location_found LIKE ?");
            params.add("%" + location + "%");
        }
        
        if (startDate != null) {
            sql.append(" AND date_found >= ?");
            params.add(Date.valueOf(startDate));
        }
        
        if (endDate != null) {
            sql.append(" AND date_found <= ?");
            params.add(Date.valueOf(endDate));
        }
        
        sql.append(" ORDER BY created_at DESC");
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                FoundItem item = mapResultSetToFoundItem(rs);
                items.add(item);
            }
            
        } catch (SQLException e) {
            System.err.println("Error searching found items: " + e.getMessage());
        }
        
        return items;
    }
    
    public FoundItem getFoundItemById(int foundItemId) {
        String sql = "SELECT * FROM FoundItems WHERE found_item_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, foundItemId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToFoundItem(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting found item by ID: " + e.getMessage());
        }
        
        return null;
    }
    
    public boolean updateFoundItem(FoundItem item, int currentUserId) {
        String sql = "UPDATE FoundItems SET item_name = ?, category = ?, location_found = ?, date_found = ? WHERE found_item_id = ? AND user_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, item.getItemName());
            stmt.setString(2, item.getCategory());
            stmt.setString(3, item.getLocationFound());
            stmt.setDate(4, Date.valueOf(item.getDateFound()));
            stmt.setInt(5, item.getFoundItemId());
            stmt.setInt(6, currentUserId);
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected == 0) {
                throw new SecurityException("You are not authorized to update this item.");
            }
            
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating found item: " + e.getMessage());
        }
        
        return false;
    }
    
    public boolean updateItemStatus(int foundItemId, String status, int userId) {
        String sql = "CALL UpdateItemStatus('FoundItems', ?, ?, ?, @result)";
        
        try (Connection conn = DBConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {
            
            stmt.setInt(1, foundItemId);
            stmt.setString(2, status);
            stmt.setInt(3, userId);
            
            stmt.execute();
            
            try (PreparedStatement getResult = conn.prepareStatement("SELECT @result")) {
                ResultSet rs = getResult.executeQuery();
                if (rs.next()) {
                    String result = rs.getString(1);
                    return result.startsWith("SUCCESS");
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error updating item status: " + e.getMessage());
        }
        
        return false;
    }
    
    private FoundItem mapResultSetToFoundItem(ResultSet rs) throws SQLException {
        FoundItem item = new FoundItem();
        item.setFoundItemId(rs.getInt("found_item_id"));
        item.setUserId(rs.getInt("user_id"));
        item.setItemName(rs.getString("item_name"));
        item.setDescription(rs.getString("description"));
        item.setCategory(rs.getString("category"));
        item.setLocationFound(rs.getString("location_found"));
        
        Date dateFound = rs.getDate("date_found");
        if (dateFound != null) {
            item.setDateFound(dateFound.toLocalDate());
        }
        
        item.setStatus(rs.getString("status"));
        item.setImageUrl(rs.getString("image_url"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            item.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        return item;
    }
}