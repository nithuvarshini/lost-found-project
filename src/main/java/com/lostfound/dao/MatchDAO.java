package com.lostfound.dao;

import com.lostfound.model.Match;
import com.lostfound.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MatchDAO {
    
    public List<Match> getActiveMatches() {
        List<Match> matches = new ArrayList<>();
        String sql = "SELECT * FROM ActiveMatches ORDER BY match_score DESC, matched_at DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Match match = mapActiveMatchResultSet(rs);
                matches.add(match);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting active matches: " + e.getMessage());
        }
        
        return matches;
    }
    
    public List<Match> getMatchesForUser(int userId) {
        List<Match> matches = new ArrayList<>();
        String sql = """
            SELECT m.*, l.item_name as lost_item_name, f.item_name as found_item_name,
                   lu.username as lost_by_user, fu.username as found_by_user
            FROM Matches m
            JOIN LostItems l ON m.lost_id = l.item_id
            JOIN FoundItems f ON m.found_id = f.found_item_id
            JOIN Users lu ON l.user_id = lu.user_id
            JOIN Users fu ON f.user_id = fu.user_id
            WHERE l.user_id = ? OR f.user_id = ?
            ORDER BY m.match_score DESC, m.matched_at DESC
            """;
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.setInt(2, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Match match = mapMatchResultSet(rs);
                matches.add(match);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting matches for user: " + e.getMessage());
        }
        
        return matches;
    }
    
    public boolean updateMatchStatus(int matchId, String status) {
        String sql = "UPDATE Matches SET match_status = ? WHERE match_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setInt(2, matchId);
            
            int result = stmt.executeUpdate();
            return result > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating match status: " + e.getMessage());
        }
        
        return false;
    }
    
    public Match getMatchById(int matchId) {
        String sql = """
            SELECT m.*, l.item_name as lost_item_name, f.item_name as found_item_name,
                   lu.username as lost_by_user, fu.username as found_by_user
            FROM Matches m
            JOIN LostItems l ON m.lost_id = l.item_id
            JOIN FoundItems f ON m.found_id = f.found_item_id
            JOIN Users lu ON l.user_id = lu.user_id
            JOIN Users fu ON f.user_id = fu.user_id
            WHERE m.match_id = ?
            """;
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, matchId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapMatchResultSet(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting match by ID: " + e.getMessage());
        }
        
        return null;
    }
    
    public List<Match> getHighScoreMatches(double minScore) {
        List<Match> matches = new ArrayList<>();
        String sql = """
            SELECT m.*, l.item_name as lost_item_name, f.item_name as found_item_name,
                   lu.username as lost_by_user, fu.username as found_by_user
            FROM Matches m
            JOIN LostItems l ON m.lost_id = l.item_id
            JOIN FoundItems f ON m.found_id = f.found_item_id
            JOIN Users lu ON l.user_id = lu.user_id
            JOIN Users fu ON f.user_id = fu.user_id
            WHERE m.match_score >= ? AND m.match_status = 'pending'
            ORDER BY m.match_score DESC
            """;
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDouble(1, minScore);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Match match = mapMatchResultSet(rs);
                matches.add(match);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting high score matches: " + e.getMessage());
        }
        
        return matches;
    }
    
    private Match mapActiveMatchResultSet(ResultSet rs) throws SQLException {
        Match match = new Match();
        match.setMatchId(rs.getInt("match_id"));
        match.setLostId(rs.getInt("lost_item_id"));
        match.setFoundId(rs.getInt("found_item_id"));
        match.setMatchScore(rs.getBigDecimal("match_score"));
        match.setMatchStatus(rs.getString("match_status"));
        
        Timestamp matchedAt = rs.getTimestamp("matched_at");
        if (matchedAt != null) {
            match.setMatchedAt(matchedAt.toLocalDateTime());
        }
        
        match.setLostItemName(rs.getString("lost_item_name"));
        match.setFoundItemName(rs.getString("found_item_name"));
        match.setLostByUser(rs.getString("lost_by_user"));
        match.setFoundByUser(rs.getString("found_by_user"));
        
        return match;
    }
    
    private Match mapMatchResultSet(ResultSet rs) throws SQLException {
        Match match = new Match();
        match.setMatchId(rs.getInt("match_id"));
        match.setLostId(rs.getInt("lost_id"));
        match.setFoundId(rs.getInt("found_id"));
        match.setMatchScore(rs.getBigDecimal("match_score"));
        match.setMatchStatus(rs.getString("match_status"));
        
        Timestamp matchedAt = rs.getTimestamp("matched_at");
        if (matchedAt != null) {
            match.setMatchedAt(matchedAt.toLocalDateTime());
        }
        
        match.setLostItemName(rs.getString("lost_item_name"));
        match.setFoundItemName(rs.getString("found_item_name"));
        match.setLostByUser(rs.getString("lost_by_user"));
        match.setFoundByUser(rs.getString("found_by_user"));
        
        return match;
    }
}