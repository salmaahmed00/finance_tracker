package com.financeapp.controllers;

import com.financeapp.App;
import com.financeapp.dao.GoalDAO;
import com.financeapp.models.Goal;
import com.financeapp.services.GoalService;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class AddGoalController {
    @FXML
    private Button backButton;
    @FXML
    private Button cancelButton;
    @FXML
    private Button saveButton;
    @FXML
    private TextField goalNameField;
    @FXML
    private TextField goalDescriptionField;
    @FXML
    private TextField goalAmountField;
    @FXML
    private TextField initialDepositField;
    @FXML
    private DatePicker targetDatePicker;
    @FXML
    private Button homeButton, dashboardButton, transactionsButton, budgetsButton;
    @FXML
    private Button goalsButton, settingsButton, logoutButton;

    private final GoalDAO goalDAO;
    private final String username;

    public AddGoalController() {
        this.goalDAO = new GoalDAO();
        this.username = "User1"; // Default user for demo
    }

    @FXML
    public void initialize() {
        setupDefaults();
        setupButtons();
    }

    private void setupDefaults() {
        // Set default target date to 6 months from now
        targetDatePicker.setValue(LocalDate.now().plusMonths(6));

        // Set default initial deposit to 0
        initialDepositField.setText("0.00");
    }

    private void setupButtons() {
        backButton.setOnAction(event -> navigateBack());
        cancelButton.setOnAction(event -> navigateBack());
        saveButton.setOnAction(event -> saveGoal());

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

    private void saveGoal() {
        if (!validateInputs()) {
            return;
        }

        try {
            // Parse inputs
            String name = goalNameField.getText().trim();
            String description = goalDescriptionField.getText().trim();
            BigDecimal targetAmount = new BigDecimal(goalAmountField.getText().trim());
            BigDecimal initialDeposit = new BigDecimal(initialDepositField.getText().trim());
            LocalDate targetDate = targetDatePicker.getValue();

            // Create goal
            Goal goal = new Goal(username, name, description, targetAmount, initialDeposit, targetDate);

            // Actually save the goal to the database
            boolean success = goalDAO.createGoal(goal);

            if (!success) {
                // Use the mock database for demo purposes
                List<Goal> existingGoals = goalDAO.getMockGoals(username);

                // Generate a new ID for the goal
                Long newId = 1L;
                if (!existingGoals.isEmpty()) {
                    // Get the maximum ID and add 1
                    newId = existingGoals.stream()
                            .mapToLong(Goal::getId)
                            .max()
                            .orElse(0) + 1;
                }

                // Set the ID on the goal
                goal.setId(newId);

                // Add the new goal to our global storage
                GoalService.addGoal(goal);
            }

            // Show success message
            showAlert("Goal Created",
                    "Your goal \"" + name + "\" has been created with a target of $" + targetAmount +
                            " and an initial deposit of $" + initialDeposit + ".");

            // Navigate back to goals screen
            navigateBack();

        } catch (NumberFormatException e) {
            showAlert("Invalid Amount", "Please enter valid numbers for amounts.");
        } catch (Exception e) {
            showAlert("Error", "An error occurred: " + e.getMessage());
        }
    }

    private boolean validateInputs() {
        // Validate name
        if (goalNameField.getText().trim().isEmpty()) {
            showAlert("Missing Name", "Please enter a name for your goal.");
            return false;
        }

        // Validate target amount
        String targetAmountText = goalAmountField.getText().trim();
        if (targetAmountText.isEmpty()) {
            showAlert("Missing Amount", "Please enter a target amount.");
            return false;
        }

        try {
            BigDecimal targetAmount = new BigDecimal(targetAmountText);
            if (targetAmount.compareTo(BigDecimal.ZERO) <= 0) {
                showAlert("Invalid Amount", "Target amount must be greater than zero.");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert("Invalid Amount", "Please enter a valid number for the target amount.");
            return false;
        }

        // Validate initial deposit
        String initialDepositText = initialDepositField.getText().trim();
        if (!initialDepositText.isEmpty()) {
            try {
                BigDecimal initialDeposit = new BigDecimal(initialDepositText);
                if (initialDeposit.compareTo(BigDecimal.ZERO) < 0) {
                    showAlert("Invalid Amount", "Initial deposit cannot be negative.");
                    return false;
                }

                // Check if initial deposit exceeds target
                BigDecimal targetAmount = new BigDecimal(targetAmountText);
                if (initialDeposit.compareTo(targetAmount) > 0) {
                    showAlert("Invalid Amount", "Initial deposit cannot exceed target amount.");
                    return false;
                }
            } catch (NumberFormatException e) {
                showAlert("Invalid Amount", "Please enter a valid number for the initial deposit.");
                return false;
            }
        } else {
            // Default to zero if empty
            initialDepositField.setText("0.00");
        }

        // Validate target date
        if (targetDatePicker.getValue() == null) {
            showAlert("Missing Date", "Please select a target date.");
            return false;
        }

        if (targetDatePicker.getValue().isBefore(LocalDate.now())) {
            showAlert("Invalid Date", "Target date cannot be in the past.");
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
            App.setRoot("goals");
        } catch (IOException e) {
            System.err.println("Error navigating back to goals: " + e.getMessage());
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