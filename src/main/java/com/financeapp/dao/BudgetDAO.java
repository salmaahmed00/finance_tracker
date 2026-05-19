package com.financeapp.dao;

import com.financeapp.enums.CategoryType;
import com.financeapp.models.Budget;
import com.financeapp.utils.DatabaseConfig;

import java.math.BigDecimal;
import java.sql.*;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BudgetDAO {
    private final UserDAO userDAO;

    public BudgetDAO() {
        this.userDAO = new UserDAO();
    }

    public boolean createBudget(Budget budget) {
        String sql = "INSERT INTO budgets (user_id, category, amount, year_month) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Get user ID from username
            var userOpt = userDAO.findByUsername(budget.getUserId());
            if (userOpt.isEmpty()) {
                return false;
            }

            stmt.setLong(1, userOpt.get().getId());
            stmt.setString(2, budget.getCategory().name());
            stmt.setBigDecimal(3, budget.getAmount());
            stmt.setString(4, budget.getYearMonth().toString());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    budget.setId(generatedKeys.getLong(1));
                    return true;
                }
            }

        } catch (SQLException e) {
            System.err.println("Error creating budget: " + e.getMessage());
        }

        return false;
    }

    public List<Budget> getBudgetsByUser(String username) {
        List<Budget> budgets = new ArrayList<>();
        String sql = "SELECT b.* FROM budgets b " +
                "JOIN users u ON b.user_id = u.id " +
                "WHERE u.username = ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Budget budget = new Budget(
                        rs.getLong("id"),
                        username,
                        CategoryType.valueOf(rs.getString("category")),
                        rs.getBigDecimal("amount"),
                        YearMonth.parse(rs.getString("year_month")));
                budgets.add(budget);
            }

        } catch (SQLException e) {
            System.err.println("Error getting budgets: " + e.getMessage());
        }

        return budgets;
    }

    public List<Budget> getBudgetsByUserAndYearMonth(String username, YearMonth yearMonth) {
        List<Budget> budgets = new ArrayList<>();
        String sql = "SELECT b.* FROM budgets b " +
                "JOIN users u ON b.user_id = u.id " +
                "WHERE u.username = ? AND b.year_month = ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, yearMonth.toString());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Budget budget = new Budget(
                        rs.getLong("id"),
                        username,
                        CategoryType.valueOf(rs.getString("category")),
                        rs.getBigDecimal("amount"),
                        YearMonth.parse(rs.getString("year_month")));
                budgets.add(budget);
            }

        } catch (SQLException e) {
            System.err.println("Error getting budgets by month: " + e.getMessage());
        }

        return budgets;
    }

    public Optional<Budget> getBudgetByUserAndCategoryAndMonth(String username, CategoryType category,
            YearMonth yearMonth) {
        String sql = "SELECT b.* FROM budgets b " +
                "JOIN users u ON b.user_id = u.id " +
                "WHERE u.username = ? AND b.category = ? AND b.year_month = ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, category.name());
            stmt.setString(3, yearMonth.toString());
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Budget budget = new Budget(
                        rs.getLong("id"),
                        username,
                        CategoryType.valueOf(rs.getString("category")),
                        rs.getBigDecimal("amount"),
                        YearMonth.parse(rs.getString("year_month")));
                return Optional.of(budget);
            }

        } catch (SQLException e) {
            System.err.println("Error getting budget by category and month: " + e.getMessage());
        }

        return Optional.empty();
    }

    public boolean updateBudget(Budget budget) {
        String sql = "UPDATE budgets b " +
                "JOIN users u ON b.user_id = u.id " +
                "SET b.amount = ?, b.year_month = ? " +
                "WHERE b.id = ? AND u.username = ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBigDecimal(1, budget.getAmount());
            stmt.setString(2, budget.getYearMonth().toString());
            stmt.setLong(3, budget.getId());
            stmt.setString(4, budget.getUserId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error updating budget: " + e.getMessage());
        }

        return false;
    }

    public boolean deleteBudget(Long budgetId, String username) {
        String sql = "DELETE b FROM budgets b " +
                "JOIN users u ON b.user_id = u.id " +
                "WHERE b.id = ? AND u.username = ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, budgetId);
            stmt.setString(2, username);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting budget: " + e.getMessage());
        }

        return false;
    }

    // For the demo app, provide mock budgets
    public List<Budget> getMockBudgets(String username) {
        List<Budget> mockBudgets = new ArrayList<>();
        YearMonth currentMonth = YearMonth.now();

        mockBudgets.add(new Budget(1L, username, CategoryType.FOOD, new BigDecimal("300"), currentMonth));
        mockBudgets.add(new Budget(2L, username, CategoryType.TRANSPORT, new BigDecimal("200"), currentMonth));
        mockBudgets.add(new Budget(3L, username, CategoryType.ENTERTAINMENT, new BigDecimal("150"), currentMonth));
        mockBudgets.add(new Budget(4L, username, CategoryType.BILLS, new BigDecimal("1500"), currentMonth));
        mockBudgets.add(new Budget(5L, username, CategoryType.GROCERIES, new BigDecimal("400"), currentMonth));
        mockBudgets.add(new Budget(6L, username, CategoryType.SHOPPING, new BigDecimal("250"), currentMonth));

        return mockBudgets;
    }
}