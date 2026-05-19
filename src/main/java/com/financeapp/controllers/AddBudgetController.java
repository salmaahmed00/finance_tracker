package com.financeapp.controllers;

import com.financeapp.App;
import com.financeapp.dao.BudgetDAO;
import com.financeapp.enums.CategoryType;
import com.financeapp.models.Budget;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class AddBudgetController {
    @FXML
    private Button backButton;
    @FXML
    private Button cancelButton;
    @FXML
    private Button saveButton;
    @FXML
    private ComboBox<String> monthSelector;
    @FXML
    private ComboBox<String> categorySelector;
    @FXML
    private TextField budgetAmount;
    @FXML
    private Text currentMonthText;
    @FXML
    private Button homeButton, dashboardButton, transactionsButton, budgetsButton;
    @FXML
    private Button goalsButton, settingsButton, logoutButton;

    private final BudgetDAO budgetDAO;
    private final String username;
    private final YearMonth currentMonth;

    public AddBudgetController() {
        this.budgetDAO = new BudgetDAO();
        this.username = "User1"; // Default user for demo
        this.currentMonth = YearMonth.now();
    }

    @FXML
    public void initialize() {
        setupMonthDisplay();
        setupSelectors();
        setupButtons();
    }

    private void setupMonthDisplay() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM yyyy");
        currentMonthText.setText("Add Budget for " + currentMonth.format(formatter));
    }

    private void setupSelectors() {
        // Setup month selector (current month + next 11 months)
        List<String> months = new ArrayList<>();
        DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy");

        for (int i = 0; i < 12; i++) {
            YearMonth month = currentMonth.plusMonths(i);
            months.add(month.format(monthFormatter));
        }

        monthSelector.setItems(FXCollections.observableArrayList(months));
        monthSelector.getSelectionModel().selectFirst();

        // Setup category selector
        List<String> categories = Arrays.stream(CategoryType.values())
                .filter(CategoryType::isExpenseCategory)
                .map(CategoryType::getDisplayName)
                .collect(Collectors.toList());

        categorySelector.setItems(FXCollections.observableArrayList(categories));
        if (!categories.isEmpty()) {
            categorySelector.getSelectionModel().selectFirst();
        }
    }

    private void setupButtons() {
        backButton.setOnAction(event -> navigateBack());
        cancelButton.setOnAction(event -> navigateBack());
        saveButton.setOnAction(event -> saveBudget());

        // Set up navigation buttons if they exist
        if (homeButton != null)
            homeButton.setOnAction(event -> navigateTo("dashboard"));
        if (dashboardButton != null)
            dashboardButton.setOnAction(event -> navigateTo("dashboard"));
        if (transactionsButton != null)
            transactionsButton.setOnAction(event -> navigateTo("transactions"));
        if (budgetsButton != null)
            budgetsButton.setOnAction(event -> navigateTo("budgets"));
        if (goalsButton != null)
            goalsButton.setOnAction(event -> navigateTo("goals"));
        if (settingsButton != null)
            settingsButton.setOnAction(event -> navigateTo("settings"));
        if (logoutButton != null)
            logoutButton.setOnAction(event -> handleLogout());
    }

    private void saveBudget() {
        if (!validateInputs()) {
            return;
        }

        try {
            // Parse amount
            BigDecimal amount = new BigDecimal(budgetAmount.getText().trim());

            // Get selected month
            String monthStr = monthSelector.getValue();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM yyyy");
            YearMonth selectedMonth = YearMonth.parse(monthStr, formatter);

            // Get selected category
            String categoryName = categorySelector.getValue();
            CategoryType category = null;
            for (CategoryType ct : CategoryType.values()) {
                if (ct.getDisplayName().equals(categoryName)) {
                    category = ct;
                    break;
                }
            }

            if (category == null) {
                showAlert("Invalid Category", "Please select a valid category.");
                return;
            }

            // Create budget
            Budget budget = new Budget(username, category, amount, selectedMonth);

            // Save budget (in a real app, this would save to database)
            // For demo, we'll just show success message
            showAlert("Budget Created", "Budget for " + category.getDisplayName() +
                    " has been set to $" + amount + " for " + selectedMonth.format(formatter));

            // Navigate back to budgets screen
            navigateBack();

        } catch (NumberFormatException e) {
            showAlert("Invalid Amount", "Please enter a valid number for the budget amount.");
        } catch (Exception e) {
            showAlert("Error", "An error occurred: " + e.getMessage());
        }
    }

    private boolean validateInputs() {
        if (monthSelector.getValue() == null) {
            showAlert("Missing Month", "Please select a month.");
            return false;
        }

        if (categorySelector.getValue() == null) {
            showAlert("Missing Category", "Please select a category.");
            return false;
        }

        String amountText = budgetAmount.getText().trim();
        if (amountText.isEmpty()) {
            showAlert("Missing Amount", "Please enter a budget amount.");
            return false;
        }

        try {
            BigDecimal amount = new BigDecimal(amountText);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                showAlert("Invalid Amount", "Budget amount must be greater than zero.");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert("Invalid Amount", "Please enter a valid number for the budget amount.");
            return false;
        }

        return true;
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void navigateBack() {
        try {
            App.setRoot("budgets");
        } catch (IOException e) {
            System.err.println("Error navigating back to budgets: " + e.getMessage());
        }
    }

    private void navigateTo(String screen) {
        try {
            App.setRoot(screen);
        } catch (IOException e) {
            showAlert("Navigation Error", "Could not navigate to " + screen);
        }
    }

    private void handleLogout() {
        try {
            // Clear any application state
            App.clearSession();

            // Navigate to login screen
            App.setRoot("login");
        } catch (IOException e) {
            showAlert("Logout Error", "Could not complete the logout process");
        }
    }
}