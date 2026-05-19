package com.financeapp.controllers;

import com.financeapp.App;
import com.financeapp.dao.BudgetDAO;
import com.financeapp.dao.TransactionDAO;
import com.financeapp.enums.CategoryType;
import com.financeapp.enums.TransactionType;
import com.financeapp.models.Budget;
import com.financeapp.models.Transaction;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BudgetsController {
    @FXML
    private Text currentMonthText;
    @FXML
    private Text totalBudgetText;
    @FXML
    private Text totalSpentText;
    @FXML
    private Text remainingText;
    @FXML
    private VBox budgetItemsContainer;
    @FXML
    private PieChart categoryPieChart;
    @FXML
    private Button addBudgetButton;
    @FXML
    private Button homeButton;
    @FXML
    private Button transactionsButton;
    @FXML
    private Button budgetsButton;
    @FXML
    private Button goalsButton;
    @FXML
    private Button settingsButton;
    @FXML
    private Button logoutButton;

    private final BudgetDAO budgetDAO;
    private final TransactionDAO transactionDAO;
    private final String username;
    private final YearMonth currentMonth;

    public BudgetsController() {
        this.budgetDAO = new BudgetDAO();
        this.transactionDAO = new TransactionDAO();
        this.username = "User1"; // Default user for demo
        this.currentMonth = YearMonth.now();
    }

    @FXML
    public void initialize() {
        setupMonthDisplay();
        loadBudgets();
        setupNavigation();
    }

    private void setupMonthDisplay() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM yyyy");
        currentMonthText.setText(currentMonth.format(formatter));
    }

    private void loadBudgets() {
        // Get budgets for current month
        List<Budget> budgets = budgetDAO.getMockBudgets(username);

        // Get transactions for current month to calculate spending
        List<Transaction> allTransactions = transactionDAO.getTransactionsByUser(username);

        // Filter transactions for current month
        int month = currentMonth.getMonthValue();
        int year = currentMonth.getYear();
        List<Transaction> transactions = allTransactions.stream()
                .filter(t -> {
                    LocalDateTime date = t.getDate();
                    return date.getMonthValue() == month && date.getYear() == year;
                })
                .collect(Collectors.toList());

        // Calculate total budget and spending
        BigDecimal totalBudget = BigDecimal.ZERO;
        BigDecimal totalSpent = BigDecimal.ZERO;
        Map<CategoryType, BigDecimal> categorySpending = new HashMap<>();

        // Sum up all budgets
        for (Budget budget : budgets) {
            totalBudget = totalBudget.add(budget.getAmount());
        }

        // Calculate spending per category
        for (Transaction transaction : transactions) {
            if (transaction.getType() == TransactionType.EXPENSE) {
                totalSpent = totalSpent.add(transaction.getAmount());

                CategoryType category = transaction.getCategory();
                BigDecimal currentSpent = categorySpending.getOrDefault(category, BigDecimal.ZERO);
                categorySpending.put(category, currentSpent.add(transaction.getAmount()));
            }
        }

        // Update summary texts
        totalBudgetText.setText("$" + totalBudget.toString());
        totalSpentText.setText("$" + totalSpent.toString());

        BigDecimal remaining = totalBudget.subtract(totalSpent);
        remainingText.setText("$" + remaining.toString());

        // Set text color based on remaining amount
        if (remaining.compareTo(BigDecimal.ZERO) < 0) {
            remainingText.setStyle("-fx-fill: #f44336; -fx-font-size: 20px; -fx-font-weight: bold;"); // Red for
                                                                                                      // negative
        } else {
            remainingText.setStyle("-fx-fill: #4caf50; -fx-font-size: 20px; -fx-font-weight: bold;"); // Green for
                                                                                                      // positive
        }

        // Create budget items
        budgetItemsContainer.getChildren().clear();
        for (Budget budget : budgets) {
            try {
                // Create budget item
                HBox budgetItem = createBudgetItem(budget,
                        categorySpending.getOrDefault(budget.getCategory(), BigDecimal.ZERO));
                budgetItemsContainer.getChildren().add(budgetItem);
            } catch (Exception e) {
                System.err.println("Error creating budget item: " + e.getMessage());
            }
        }

        // Update pie chart
        updatePieChart(budgets, categorySpending);
    }

    private HBox createBudgetItem(Budget budget, BigDecimal spent) throws IOException {
        HBox budgetItem = new HBox();
        budgetItem.getStyleClass().add("budget-bar");
        budgetItem.setSpacing(10);

        VBox leftSide = new VBox();
        leftSide.setSpacing(5);

        Label categoryLabel = new Label(budget.getCategory().getDisplayName());
        categoryLabel.setStyle("-fx-font-weight: bold;");

        BigDecimal budgetAmount = budget.getAmount();
        double progress = spent.divide(budgetAmount, 2, RoundingMode.HALF_UP).doubleValue();
        progress = Math.min(progress, 1.0); // Cap at 100%

        Text amountText = new Text(String.format("$%s / $%s", spent, budgetAmount));

        leftSide.getChildren().addAll(categoryLabel, amountText);

        VBox rightSide = new VBox();
        rightSide.setSpacing(5);
        rightSide.setMaxWidth(Double.MAX_VALUE);

        ProgressBar progressBar = new ProgressBar(progress);
        progressBar.setMaxWidth(Double.MAX_VALUE);

        // Style progress bar based on progress
        if (progress >= 0.9) {
            progressBar.getStyleClass().add("budget-exceeded");
        } else if (progress >= 0.75) {
            progressBar.getStyleClass().add("budget-warning");
        }

        rightSide.getChildren().add(progressBar);

        budgetItem.getChildren().addAll(leftSide, rightSide);

        return budgetItem;
    }

    private void updatePieChart(List<Budget> budgets, Map<CategoryType, BigDecimal> spending) {
        categoryPieChart.getData().clear();

        for (Budget budget : budgets) {
            CategoryType category = budget.getCategory();
            BigDecimal spent = spending.getOrDefault(category, BigDecimal.ZERO);

            // Only add to chart if there's spending
            if (spent.compareTo(BigDecimal.ZERO) > 0) {
                PieChart.Data slice = new PieChart.Data(
                        category.getDisplayName(),
                        spent.doubleValue());
                categoryPieChart.getData().add(slice);
            }
        }
    }

    private void setupNavigation() {
        homeButton.setOnAction(event -> navigateTo("dashboard"));
        transactionsButton.setOnAction(event -> navigateTo("transactions"));
        budgetsButton.setOnAction(event -> {
            // Already on budgets - do nothing
        });
        goalsButton.setOnAction(event -> navigateTo("goals"));
        settingsButton.setOnAction(event -> navigateTo("dashboard")); // Redirect to dashboard instead of settings
        logoutButton.setOnAction(event -> handleLogout());

        addBudgetButton.setOnAction(event -> navigateTo("addBudget"));
    }

    private void handleLogout() {
        try {
            App.clearSession();
            App.setRoot("login");
        } catch (IOException e) {
            System.err.println("Error logging out: " + e.getMessage());
        }
    }

    private void navigateTo(String fxml) {
        try {
            App.setRoot(fxml);
        } catch (IOException e) {
            System.err.println("Error navigating to " + fxml + ": " + e.getMessage());
        }
    }
}