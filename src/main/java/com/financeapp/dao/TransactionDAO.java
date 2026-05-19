package com.financeapp.dao;

import com.financeapp.models.Transaction;
import com.financeapp.enums.TransactionType;
import com.financeapp.enums.CategoryType;
import com.financeapp.utils.DatabaseConfig;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {
    private final UserDAO userDAO;

    public TransactionDAO() {
        this.userDAO = new UserDAO();
    }

    public boolean createTransaction(Transaction transaction) {
        String sql = "INSERT INTO transactions (user_id, amount, transaction_type, category, description, created_at) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Get user ID from username
            var userOpt = userDAO.findByUsername(transaction.getUser());
            if (userOpt.isEmpty()) {
                return false;
            }

            stmt.setLong(1, userOpt.get().getId());
            stmt.setBigDecimal(2, transaction.getAmount());
            stmt.setString(3, transaction.getType().name());
            stmt.setString(4, transaction.getCategory().name());
            stmt.setString(5, transaction.getDescription());
            stmt.setTimestamp(6, Timestamp.valueOf(transaction.getDate()));

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    transaction.setId(generatedKeys.getLong(1));
                    return true;
                }
            }

        } catch (SQLException e) {
            System.err.println("Error creating transaction: " + e.getMessage());
        }

        return false;
    }

    public List<Transaction> getTransactionsByUser(String username) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT t.* FROM transactions t " +
                "JOIN users u ON t.user_id = u.id " +
                "WHERE u.username = ? " +
                "ORDER BY t.created_at DESC";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Transaction transaction = new Transaction(
                        rs.getLong("id"),
                        username,
                        rs.getBigDecimal("amount"),
                        TransactionType.valueOf(rs.getString("transaction_type")),
                        CategoryType.valueOf(rs.getString("category")),
                        rs.getString("description"),
                        rs.getTimestamp("created_at").toLocalDateTime());
                transactions.add(transaction);
            }

        } catch (SQLException e) {
            System.err.println("Error getting transactions: " + e.getMessage());
        }

        return transactions;
    }

    public boolean deleteTransaction(long transactionId, String username) {
        String sql = "DELETE t FROM transactions t " +
                "JOIN users u ON t.user_id = u.id " +
                "WHERE t.id = ? AND u.username = ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, transactionId);
            stmt.setString(2, username);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting transaction: " + e.getMessage());
        }

        return false;
    }

    public List<Transaction> getTransactionsByDateRange(String username, LocalDateTime start, LocalDateTime end) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT t.* FROM transactions t " +
                "JOIN users u ON t.user_id = u.id " +
                "WHERE u.username = ? AND t.created_at BETWEEN ? AND ? " +
                "ORDER BY t.created_at DESC";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setTimestamp(2, Timestamp.valueOf(start));
            stmt.setTimestamp(3, Timestamp.valueOf(end));

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Transaction transaction = new Transaction(
                        rs.getLong("id"),
                        username,
                        rs.getBigDecimal("amount"),
                        TransactionType.valueOf(rs.getString("transaction_type")),
                        CategoryType.valueOf(rs.getString("category")),
                        rs.getString("description"),
                        rs.getTimestamp("created_at").toLocalDateTime());
                transactions.add(transaction);
            }

        } catch (SQLException e) {
            System.err.println("Error getting transactions by date range: " + e.getMessage());
        }

        return transactions;
    }

    public List<Transaction> getTransactionsByUser(Long userId) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE user_id = ? ORDER BY created_at DESC";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Transaction transaction = new Transaction(
                        rs.getLong("id"),
                        userId.toString(), // Assuming user ID is converted to username elsewhere
                        rs.getBigDecimal("amount"),
                        TransactionType.valueOf(rs.getString("transaction_type")),
                        CategoryType.valueOf(rs.getString("category")),
                        rs.getString("description"),
                        rs.getTimestamp("created_at").toLocalDateTime());
                transactions.add(transaction);
            }

        } catch (SQLException e) {
            System.err.println("Error getting transactions by user ID: " + e.getMessage());
        }

        return transactions;
    }
}