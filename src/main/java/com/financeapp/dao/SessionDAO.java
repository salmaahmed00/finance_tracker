package com.financeapp.dao;

import com.financeapp.utils.DatabaseConfig;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public class SessionDAO {

    public String createSession(long userId) {
        String sql = "INSERT INTO sessions (user_id, session_token, expires_at) VALUES (?, ?, ?)";
        String sessionToken = UUID.randomUUID().toString();
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(24); // Sessions expire after 24 hours

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);
            stmt.setString(2, sessionToken);
            stmt.setTimestamp(3, Timestamp.valueOf(expiresAt));

            if (stmt.executeUpdate() > 0) {
                return sessionToken;
            }

        } catch (SQLException e) {
            System.err.println("Error creating session: " + e.getMessage());
        }

        return null;
    }

    public Optional<Long> getUserIdFromSession(String sessionToken) {
        String sql = "SELECT user_id FROM sessions WHERE session_token = ? AND expires_at > ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, sessionToken);
            stmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(rs.getLong("user_id"));
            }

        } catch (SQLException e) {
            System.err.println("Error getting user ID from session: " + e.getMessage());
        }

        return Optional.empty();
    }

    public boolean invalidateSession(String sessionToken) {
        String sql = "DELETE FROM sessions WHERE session_token = ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, sessionToken);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error invalidating session: " + e.getMessage());
        }

        return false;
    }

    public void cleanExpiredSessions() {
        String sql = "DELETE FROM sessions WHERE expires_at <= ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            int deletedCount = stmt.executeUpdate();

            if (deletedCount > 0) {
                System.out.println("Cleaned " + deletedCount + " expired sessions");
            }

        } catch (SQLException e) {
            System.err.println("Error cleaning expired sessions: " + e.getMessage());
        }
    }
}