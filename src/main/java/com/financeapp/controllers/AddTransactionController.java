package com.financeapp.controllers;

import com.financeapp.models.Transaction;
import com.financeapp.enums.TransactionType;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import com.financeapp.enums.CategoryType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
// Remove the unused import
// import java.util.List;

public class AddTransactionController {

    @FXML
    private TextField amountField;

    @FXML
    private ComboBox<String> typeComboBox;

    @FXML
    private ComboBox<String> categoryComboBox;

    @FXML
    private TextField descriptionField;

    @FXML
    private DatePicker datePicker;

    @FXML
    private Button submitButton;

    private TransactionsController transactionsController;

    @FXML
    public void initialize() {
        typeComboBox.getItems().addAll("INCOME", "EXPENSE");
        // Add categories as needed
        categoryComboBox.getItems().addAll("Food", "Transport", "Utilities", "Entertainment");

        // Populate category combo box
        categoryComboBox.setItems(FXCollections.observableArrayList(
                "Food", "Transport", "Services", "Transfers", "Cash Withdrawal"));

        // Set default date to today
        datePicker.setValue(LocalDate.now());

        // Add button action
        submitButton.setOnAction(_ -> addTransaction());
    }

    public void setTransactionsController(TransactionsController controller) {
        this.transactionsController = controller;
    }

    @FXML
    private void handleSubmit() {
        try {
            String amountText = amountField.getText();
            if (amountText.isEmpty()) {
                showError("Amount cannot be empty");
                return;
            }
            BigDecimal amount = new BigDecimal(amountText);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                showError("Amount must be positive");
                return;
            }

            String type = typeComboBox.getValue();
            if (type == null) {
                showError("Please select a transaction type");
                return;
            }

            String category = categoryComboBox.getValue();
            if (category == null) {
                showError("Please select a category");
                return;
            }

            String description = descriptionField.getText();
            if (description.isEmpty()) {
                showError("Description cannot be empty");
                return;
            }

            LocalDateTime date = datePicker.getValue().atStartOfDay();
            if (date.isAfter(LocalDateTime.now())) {
                showError("Date cannot be in the future");
                return;
            }

            TransactionType transactionType = TransactionType.valueOf(type.toUpperCase());

            Transaction transaction = new Transaction(
                    System.currentTimeMillis(), // Simple ID generation
                    "current_user", // Replace with actual user
                    amount,
                    transactionType,
                    category,
                    description,
                    date);

            // Replace transactionFileHandler.writeTransaction(transaction) with database
            // operation

            // Close the window
            Stage stage = (Stage) submitButton.getScene().getWindow();
            stage.close();

            // Refresh dashboard
            // Assuming DashboardController is accessible
            // DashboardController.refresh();

        } catch (NumberFormatException e) {
            showError("Invalid number format for amount");
        }
    }

    private void showError(String message) {
        // Implement UI error display logic, e.g., using a Label or Alert
    }

    private void addTransaction() {
        try {
            BigDecimal amount = new BigDecimal(amountField.getText());
            String description = descriptionField.getText();
            CategoryType category = CategoryType.valueOf(categoryComboBox.getValue().toUpperCase().replace(" ", "_"));
            LocalDateTime date = datePicker.getValue().atStartOfDay();

            Transaction newTransaction = new Transaction(0L, "User1", amount, TransactionType.EXPENSE, category,
                    description, date);
            transactionsController.addTransaction(newTransaction);

            // Show confirmation
            Alert alert = new Alert(AlertType.INFORMATION);
            alert.setTitle("Transaction Added");
            alert.setHeaderText(null);
            alert.setContentText("Transaction successfully added!");
            alert.showAndWait();

            // Clear fields
            amountField.clear();
            descriptionField.clear();
            categoryComboBox.getSelectionModel().clearSelection();
            datePicker.setValue(LocalDate.now());

        } catch (Exception e) {
            Alert alert = new Alert(AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Please enter valid transaction details.");
            alert.showAndWait();
        }
    }
}