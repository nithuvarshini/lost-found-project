package com.lostfound.dao;

import com.lostfound.model.LostItem;
import com.lostfound.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LostItemDAO {
    
    public boolean addLostItem(LostItem item) {
        String sql = "CALL AddLostItem(?, ?, ?, ?, ?, ?, ?, @item_id, @result)";
        
        try (Connection conn = DBConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {
            
            stmt.setInt(1, item.getUserId());
            stmt.setString(2, item.getItemName());
            stmt.setString(3, item.getDescription());
            stmt.setString(4, item.getCategory());
            stmt.setString(5, item.getLastKnownLocation());
            stmt.setDate(6, Date.valueOf(item.getDateLost()));
            stmt.setString(7, item.getImageUrl());
            
            stmt.execute();
            
            // Get the output parameters
            try (PreparedStatement getResult = conn.prepareStatement("SELECT @item_id, @result")) {
                ResultSet rs = getResult.executeQuery();
                if (rs.next()) {
                    int itemId = rs.getInt(1);
                    String result = rs.getString(2);
                    
                    if (result.startsWith("SUCCESS")) {
                        item.setItemId(itemId);
                        return true;
                    } else {
                        System.err.println("Error adding lost item: " + result);
                    }
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error adding lost item: " + e.getMessage());
        }
        
        return false;
    }
    
    public List<LostItem> getAllLostItems() {
        List<LostItem> items = new ArrayList<>();
        String sql = "SELECT * FROM LostItems ORDER BY created_at DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                LostItem item = mapResultSetToLostItem(rs);
                items.add(item);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting all lost items: " + e.getMessage());
        }
        
        return items;
    }
    
    public List<LostItem> getLostItemsByUser(int userId) {
        List<LostItem> items = new ArrayList<>();
        String sql = "SELECT * FROM LostItems WHERE user_id = ? ORDER BY created_at DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                LostItem item = mapResultSetToLostItem(rs);
                items.add(item);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting lost items by user: " + e.getMessage());
        }
        
        return items;
    }
    
    public List<LostItem> searchLostItems(String category, String location, LocalDate startDate, LocalDate endDate) {
        List<LostItem> items = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM LostItems WHERE 1=1");
        List<Object> params = new ArrayList<>();
        
        if (category != null && !category.trim().isEmpty()) {
            sql.append(" AND category = ?");
            params.add(category);
        }
        
        if (location != null && !location.trim().isEmpty()) {
            sql.append(" AND last_known_location LIKE ?");
            params.add("%" + location + "%");
        }
        
        if (startDate != null) {
            sql.append(" AND date_lost >= ?");
            params.add(Date.valueOf(startDate));
        }
        
        if (endDate != null) {
            sql.append(" AND date_lost <= ?");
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
                LostItem item = mapResultSetToLostItem(rs);
                items.add(item);
            }
            
        } catch (SQLException e) {
            System.err.println("Error searching lost items: " + e.getMessage());
        }
        
        return items;
    }
    
    public LostItem getLostItemById(int itemId) {
        String sql = "SELECT * FROM LostItems WHERE item_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, itemId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToLostItem(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting lost item by ID: " + e.getMessage());
        }
        
        return null;
    }
    
    public boolean updateLostItem(LostItem item, int currentUserId) {
        String sql = "UPDATE LostItems SET item_name = ?, category = ?, last_known_location = ?, date_lost = ? WHERE item_id = ? AND user_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, item.getItemName());
            stmt.setString(2, item.getCategory());
            stmt.setString(3, item.getLastKnownLocation());
            stmt.setDate(4, Date.valueOf(item.getDateLost()));
            stmt.setInt(5, item.getItemId());
            stmt.setInt(6, currentUserId);
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected == 0) {
                throw new SecurityException("You are not authorized to update this item.");
            }
            
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating lost item: " + e.getMessage());
        }
        
        return false;
    }
    
    public boolean updateItemStatus(int itemId, String status, int userId) {
        String sql = "CALL UpdateItemStatus('LostItems', ?, ?, ?, @result)";
        
        try (Connection conn = DBConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {
            
            stmt.setInt(1, itemId);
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
    
    private LostItem mapResultSetToLostItem(ResultSet rs) throws SQLException {
        LostItem item = new LostItem();
        item.setItemId(rs.getInt("item_id"));
        item.setUserId(rs.getInt("user_id"));
        item.setItemName(rs.getString("item_name"));
        item.setDescription(rs.getString("description"));
        item.setCategory(rs.getString("category"));
        item.setLastKnownLocation(rs.getString("last_known_location"));
        
        Date dateLost = rs.getDate("date_lost");
        if (dateLost != null) {
            item.setDateLost(dateLost.toLocalDate());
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