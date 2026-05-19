package com.financeapp.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.event.ActionEvent;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.financeapp.App;
import com.financeapp.dao.TransactionDAO;
import com.financeapp.enums.CategoryType;
import com.financeapp.enums.TransactionType;
import com.financeapp.models.Transaction;
import com.financeapp.dao.SessionDAO;

public class AddExpenseController {

    @FXML
    private Button addExpenseButton, backButton, homeButton, transactionsButton, addExpenseNavButton, settingsButton,
            logoutButton, dashboardButton;

    @FXML
    private TextField expenseAmount, expenseDescription;

    @FXML
    private ComboBox<String> expenseCategory;

    @FXML
    private DatePicker expenseDate;

    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final SessionDAO sessionDAO = new SessionDAO();

    @FXML
    public void initialize() {
        setupCategoryComboBox();
        setupButtons();

        // Set default date to today
        if (expenseDate != null) {
            expenseDate.setValue(LocalDate.now());
        }
    }

    private void setupCategoryComboBox() {
        if (expenseCategory == null)
            return;

        // Create ObservableList for categories
        ObservableList<String> categories = FXCollections.observableArrayList();

        // Add categories that are expenses (not income categories)
        for (CategoryType category : CategoryType.values()) {
            if (category.isExpenseCategory()) {
                categories.add(category.getDisplayName());
            }
        }

        // Set items to ComboBox
        expenseCategory.setItems(categories);

        // Select first category by default
        if (!categories.isEmpty()) {
            expenseCategory.setValue(categories.get(0));
        }
    }

    private void setupButtons() {
        // Set up Add Expense button action
        if (addExpenseButton != null) {
            addExpenseButton.setOnAction(this::handleAddExpense);
        }

        // Set up Back button action
        if (backButton != null) {
            backButton.setOnAction(event -> {
                try {
                    App.setRoot("dashboard");
                } catch (IOException e) {
                    e.printStackTrace();
                    showAlert(AlertType.ERROR, "Navigation Error", "Could not return to dashboard");
                }
            });
        }

        // Setup navigation buttons
        setupNavigationButtons();
    }

    private void setupNavigationButtons() {
        if (homeButton != null) {
            homeButton.setOnAction(event -> navigateTo("dashboard"));
        }

        if (transactionsButton != null) {
            transactionsButton.setOnAction(event -> navigateTo("transactions"));
        }

        if (addExpenseNavButton != null) {
            addExpenseNavButton.setOnAction(event -> navigateTo("addExpense"));
        }

        if (settingsButton != null) {
            settingsButton.setOnAction(event -> navigateTo("settings"));
        }

        if (logoutButton != null) {
            logoutButton.setOnAction(event -> handleLogout());
        }

        if (dashboardButton != null) {
            dashboardButton.setOnAction(event -> navigateTo("dashboard"));
        }
    }

    private void navigateTo(String screen) {
        try {
            App.setRoot(screen);
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(AlertType.ERROR, "Navigation Error", "Could not navigate to " + screen);
        }
    }

    private void handleLogout() {
        try {
            // Invalidate the current session
            sessionDAO.invalidateSession(App.getCurrentSessionToken());

            // Clear any application state
            App.clearSession();

            // Navigate to login screen
            App.setRoot("login");

            System.out.println("User logged out successfully");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(AlertType.ERROR, "Logout Error", "Could not complete the logout process");
        }
    }

    @FXML
    private void handleAddExpense(ActionEvent event) {
        // Validate input fields
        if (!validateInputs()) {
            return;
        }

        try {
            // Parse amount
            BigDecimal amount = new BigDecimal(expenseAmount.getText().trim());

            // Get selected category from display name
            String categoryDisplayName = expenseCategory.getValue();
            CategoryType category = getCategoryTypeFromDisplayName(categoryDisplayName);

            // Create the transaction with the proper constructor
            long id = System.currentTimeMillis(); // Generate a unique id
            String username = "User1"; // Set dummy user for now
            Transaction newTransaction = new Transaction(
                    id,
                    username,
                    amount,
                    TransactionType.EXPENSE,
                    category,
                    expenseDescription.getText().trim(),
                    expenseDate.getValue() != null ? expenseDate.getValue().atStartOfDay() : LocalDateTime.now());

            // Use the shared transaction service instead of directly saving to database
            App.getTransactionService().addTransaction(newTransaction);

            // Show success message
            showAlert(AlertType.INFORMATION, "Success", "Expense added successfully!");

            // Clear form fields
            clearFields();

            // Navigate to transactions screen to show the newly added transaction
            navigateTo("transactions");

        } catch (NumberFormatException e) {
            showAlert(AlertType.ERROR, "Invalid Amount", "Please enter a valid number for amount");
        } catch (Exception e) {
            showAlert(AlertType.ERROR, "Error", "An error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private CategoryType getCategoryTypeFromDisplayName(String displayName) {
        if (displayName == null)
            return CategoryType.FOOD; // Default

        for (CategoryType type : CategoryType.values()) {
            if (type.getDisplayName().equals(displayName)) {
                return type;
            }
        }
        return CategoryType.FOOD; // Default to food if not found
    }

    private boolean validateInputs() {
        // Check if amount is not empty and is a valid number
        if (expenseAmount == null || expenseAmount.getText() == null || expenseAmount.getText().trim().isEmpty()) {
            showAlert(AlertType.ERROR, "Missing Amount", "Please enter an amount");
            return false;
        }

        try {
            BigDecimal amount = new BigDecimal(expenseAmount.getText().trim());
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                showAlert(AlertType.ERROR, "Invalid Amount", "Amount must be greater than zero");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert(AlertType.ERROR, "Invalid Amount", "Please enter a valid number for amount");
            return false;
        }

        // Check if description is not empty
        if (expenseDescription == null || expenseDescription.getText() == null
                || expenseDescription.getText().trim().isEmpty()) {
            showAlert(AlertType.ERROR, "Missing Description", "Please enter a description");
            return false;
        }

        // Check if category is selected
        if (expenseCategory == null || expenseCategory.getValue() == null) {
            showAlert(AlertType.ERROR, "Missing Category", "Please select a category");
            return false;
        }

        return true;
    }

    private void clearFields() {
        if (expenseAmount != null)
            expenseAmount.clear();
        if (expenseDescription != null)
            expenseDescription.clear();
        if (expenseDate != null)
            expenseDate.setValue(LocalDate.now());
        if (expenseCategory != null && !expenseCategory.getItems().isEmpty()) {
            expenseCategory.setValue(expenseCategory.getItems().get(0));
        }
    }

    private void showAlert(AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}