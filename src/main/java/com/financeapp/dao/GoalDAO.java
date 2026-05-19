package com.financeapp.dao;

import com.financeapp.models.Goal;
import com.financeapp.utils.DatabaseConfig;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GoalDAO {
    private final UserDAO userDAO;

    public GoalDAO() {
        this.userDAO = new UserDAO();
    }

    public boolean createGoal(Goal goal) {
        String sql = "INSERT INTO goals (user_id, name, description, target_amount, current_amount, target_date, created_date, completed) "
                +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Get user ID from username
            var userOpt = userDAO.findByUsername(goal.getUserId());
            if (userOpt.isEmpty()) {
                return false;
            }

            stmt.setLong(1, userOpt.get().getId());
            stmt.setString(2, goal.getName());
            stmt.setString(3, goal.getDescription());
            stmt.setBigDecimal(4, goal.getTargetAmount());
            stmt.setBigDecimal(5, goal.getCurrentAmount());
            stmt.setDate(6, java.sql.Date.valueOf(goal.getTargetDate()));
            stmt.setDate(7, java.sql.Date.valueOf(goal.getCreatedDate()));
            stmt.setBoolean(8, goal.isCompleted());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    goal.setId(generatedKeys.getLong(1));
                    return true;
                }
            }

        } catch (SQLException e) {
            System.err.println("Error creating goal: " + e.getMessage());
        }

        return false;
    }

    public List<Goal> getGoalsByUser(String username) {
        List<Goal> goals = new ArrayList<>();
        String sql = "SELECT g.* FROM goals g " +
                "JOIN users u ON g.user_id = u.id " +
                "WHERE u.username = ? " +
                "ORDER BY g.completed ASC, g.target_date ASC";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Goal goal = new Goal(
                        rs.getLong("id"),
                        username,
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getBigDecimal("target_amount"),
                        rs.getBigDecimal("current_amount"),
                        rs.getDate("target_date").toLocalDate(),
                        rs.getDate("created_date").toLocalDate(),
                        rs.getBoolean("completed"));
                goals.add(goal);
            }

        } catch (SQLException e) {
            System.err.println("Error getting goals: " + e.getMessage());
        }

        return goals;
    }

    public Optional<Goal> getGoalById(Long goalId, String username) {
        String sql = "SELECT g.* FROM goals g " +
                "JOIN users u ON g.user_id = u.id " +
                "WHERE g.id = ? AND u.username = ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, goalId);
            stmt.setString(2, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Goal goal = new Goal(
                        rs.getLong("id"),
                        username,
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getBigDecimal("target_amount"),
                        rs.getBigDecimal("current_amount"),
                        rs.getDate("target_date").toLocalDate(),
                        rs.getDate("created_date").toLocalDate(),
                        rs.getBoolean("completed"));
                return Optional.of(goal);
            }

        } catch (SQLException e) {
            System.err.println("Error getting goal by ID: " + e.getMessage());
        }

        return Optional.empty();
    }

    public boolean updateGoal(Goal goal) {
        String sql = "UPDATE goals g " +
                "JOIN users u ON g.user_id = u.id " +
                "SET g.name = ?, g.description = ?, g.target_amount = ?, g.current_amount = ?, " +
                "g.target_date = ?, g.completed = ? " +
                "WHERE g.id = ? AND u.username = ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, goal.getName());
            stmt.setString(2, goal.getDescription());
            stmt.setBigDecimal(3, goal.getTargetAmount());
            stmt.setBigDecimal(4, goal.getCurrentAmount());
            stmt.setDate(5, java.sql.Date.valueOf(goal.getTargetDate()));
            stmt.setBoolean(6, goal.isCompleted());
            stmt.setLong(7, goal.getId());
            stmt.setString(8, goal.getUserId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error updating goal: " + e.getMessage());
        }

        return false;
    }

    public boolean updateGoalAmount(Long goalId, BigDecimal newAmount, String username) {
        Optional<Goal> goalOpt = getGoalById(goalId, username);
        if (goalOpt.isEmpty()) {
            return false;
        }

        Goal goal = goalOpt.get();
        goal.setCurrentAmount(newAmount);
        return updateGoal(goal);
    }

    public boolean addToGoalAmount(Long goalId, BigDecimal amount, String username) {
        Optional<Goal> goalOpt = getGoalById(goalId, username);
        if (goalOpt.isEmpty()) {
            return false;
        }

        Goal goal = goalOpt.get();
        goal.addAmount(amount);
        return updateGoal(goal);
    }

    public boolean deleteGoal(Long goalId, String username) {
        String sql = "DELETE g FROM goals g " +
                "JOIN users u ON g.user_id = u.id " +
                "WHERE g.id = ? AND u.username = ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, goalId);
            stmt.setString(2, username);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting goal: " + e.getMessage());
        }

        return false;
    }

    // For the demo app, provide mock goals
    public List<Goal> getMockGoals(String username) {
        List<Goal> mockGoals = new ArrayList<>();

        // Current date
        LocalDate now = LocalDate.now();

        // Add a few mock goals with different progress states
        mockGoals.add(new Goal(
                1L, username, "Vacation Fund",
                "Trip to Japan next summer",
                new BigDecimal("3000.00"), new BigDecimal("1200.00"),
                now.plusMonths(8), now.minusMonths(3), false));

        mockGoals.add(new Goal(
                2L, username, "New Laptop",
                "MacBook Pro for work",
                new BigDecimal("1500.00"), new BigDecimal("750.00"),
                now.plusMonths(3), now.minusMonths(2), false));

        mockGoals.add(new Goal(
                3L, username, "Emergency Fund",
                "3 months of expenses",
                new BigDecimal("6000.00"), new BigDecimal("2500.00"),
                now.plusMonths(12), now.minusMonths(5), false));

        mockGoals.add(new Goal(
                4L, username, "New Phone",
                "iPhone 15 Pro",
                new BigDecimal("1000.00"), new BigDecimal("1000.00"),
                now.plusMonths(1), now.minusMonths(4), true));

        return mockGoals;
    }
}