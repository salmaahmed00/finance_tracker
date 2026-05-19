package com.financeapp.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.event.ActionEvent;
import javafx.scene.control.ComboBox;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import com.financeapp.models.Transaction;
import com.financeapp.enums.CategoryType;
import com.financeapp.enums.TransactionType;
import com.financeapp.App;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import com.financeapp.dao.SessionDAO;
import com.financeapp.dao.TransactionDAO;
import com.financeapp.dao.UserDAO;
import com.financeapp.models.User;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import java.util.ArrayList;
import java.time.LocalDate;
import javafx.scene.text.Text;
import javafx.util.StringConverter;

public class TransactionsController {

        @FXML
        private Button backButton;

        @FXML
        private ListView<String> transactionsList;

        @FXML
        private ComboBox<String> categoryFilter;

        @FXML
        private ComboBox<String> transactionTypeFilter;

        @FXML
        private DatePicker dateFilter;

        @FXML
        private TextField searchField;

        @FXML
        private Button homeButton;

        @FXML
        private Button dashboardButton;

        @FXML
        private Button transactionsButton;

        @FXML
        private Button addExpenseButton;

        @FXML
        private Button settingsButton;

        @FXML
        private Button logoutButton;

        @FXML
        private Button addTransactionButton;

        @FXML
        private Button budgetsButton;

        @FXML
        private Button goalsButton;

        private final SessionDAO sessionDAO = new SessionDAO();
        private final TransactionDAO transactionDAO = new TransactionDAO();
        private final UserDAO userDAO = new UserDAO();

        private ObservableList<Transaction> allTransactions = FXCollections.observableArrayList();
        private ObservableList<Transaction> filteredTransactions = FXCollections.observableArrayList();

        @FXML
        public void initialize() {
                // Register with the shared transaction service
                App.getTransactionService().addUpdateListener(this::updateFromService);

                // Initial load
                updateFromService();

                setupBackButton();
                setupFilters();
                setupNavigationButtons();
        }

        // Update from the shared transaction service
        private void updateFromService() {
                // Get transactions from the shared service
                allTransactions.setAll(App.getTransactionService().getAllTransactions());

                // Apply filters and update UI
                applyFilters();
        }

        private void setupBackButton() {
                if (backButton != null) {
                        backButton.setOnAction(event -> {
                                try {
                                        App.setRoot("dashboard");
                                        System.out.println("Navigated back to Dashboard.");
                                } catch (IOException e) {
                                        e.printStackTrace();
                                        showAlert("Navigation Error", "Could not navigate back to Dashboard");
                                }
                        });
                }
        }

        private void loadMockTransactions() {
                // Not needed anymore - transactions come from shared service
        }

        private void addRemainingMockTransactions() {
                // Not needed anymore - transactions come from shared service
        }

        private void setupFilters() {
                if (categoryFilter == null || transactionTypeFilter == null)
                        return;

                // Initialize ObservableList for ComboBox items
                ObservableList<String> categoryItems = FXCollections.observableArrayList();
                ObservableList<String> typeItems = FXCollections.observableArrayList();

                // Add "All" options first
                categoryItems.add("All Categories");
                typeItems.add("All Types");

                // Add categories using proper display names
                for (CategoryType category : CategoryType.values()) {
                        categoryItems.add(category.getDisplayName());
                }

                // Add transaction types using proper display names
                for (TransactionType type : TransactionType.values()) {
                        typeItems.add(type.getDisplayName());
                }

                // Set the items to ComboBoxes
                categoryFilter.setItems(categoryItems);
                transactionTypeFilter.setItems(typeItems);

                // Set default values
                categoryFilter.setValue("All Categories");
                transactionTypeFilter.setValue("All Types");

                // Set up filter actions
                transactionTypeFilter.setOnAction(_ -> applyFilters());
                categoryFilter.setOnAction(_ -> applyFilters());

                if (dateFilter != null) {
                        dateFilter.setOnAction(_ -> applyFilters());

                        // Clear button for datepicker
                        dateFilter.setConverter(new StringConverter<LocalDate>() {
                                @Override
                                public String toString(LocalDate date) {
                                        return date == null ? "" : date.toString();
                                }

                                @Override
                                public LocalDate fromString(String string) {
                                        return string == null || string.isEmpty() ? null : LocalDate.parse(string);
                                }
                        });
                }

                if (searchField != null) {
                        searchField.textProperty().addListener((observable, oldValue, newValue) -> applyFilters());
                }
        }

        private void applyFilters() {
                // Start with all transactions
                List<Transaction> currentFiltered = new ArrayList<>(allTransactions);

                // Apply filters based on selected values
                if (transactionTypeFilter != null && transactionTypeFilter.getValue() != null &&
                                !transactionTypeFilter.getValue().equals("All Types")) {
                        String selectedType = transactionTypeFilter.getValue();
                        currentFiltered = currentFiltered.stream()
                                        .filter(t -> t.getType().getDisplayName().equalsIgnoreCase(selectedType))
                                        .collect(Collectors.toList());
                }

                if (categoryFilter != null && categoryFilter.getValue() != null &&
                                !categoryFilter.getValue().equals("All Categories")) {
                        String selectedCategory = categoryFilter.getValue();
                        currentFiltered = currentFiltered.stream()
                                        .filter(t -> t.getCategory().getDisplayName()
                                                        .equalsIgnoreCase(selectedCategory))
                                        .collect(Collectors.toList());
                }

                if (dateFilter != null && dateFilter.getValue() != null) {
                        LocalDate selectedDate = dateFilter.getValue();
                        currentFiltered = currentFiltered.stream()
                                        .filter(t -> t.getDate().toLocalDate().equals(selectedDate))
                                        .collect(Collectors.toList());
                }

                if (searchField != null && searchField.getText() != null && !searchField.getText().isEmpty()) {
                        String searchTerm = searchField.getText().toLowerCase();
                        currentFiltered = currentFiltered.stream()
                                        .filter(t -> t.getDescription().toLowerCase().contains(searchTerm) ||
                                                        t.getCategory().getDisplayName().toLowerCase()
                                                                        .contains(searchTerm)
                                                        ||
                                                        t.getAmount().toString().contains(searchTerm))
                                        .collect(Collectors.toList());
                }

                // Update the filtered transactions list
                filteredTransactions.setAll(currentFiltered);
                updateTransactionList();
        }

        private void updateTransactionList() {
                if (transactionsList == null)
                        return;

                transactionsList.getItems().clear();
                filteredTransactions.forEach(t -> {
                        String typeIcon = t.getType() == TransactionType.INCOME ? "↑" : "↓";
                        String transactionDetails = String.format("%s %s - %s - $%.2f - %s",
                                        typeIcon, t.getDescription(), t.getCategory().getDisplayName(),
                                        t.getAmount(), t.getDate().toLocalDate());
                        transactionsList.getItems().add(transactionDetails);
                });
        }

        private void setupNavigationButtons() {
                if (homeButton != null)
                        homeButton.setOnAction(this::handleNavigation);
                if (dashboardButton != null)
                        dashboardButton.setOnAction(this::handleNavigation);
                if (transactionsButton != null)
                        transactionsButton.setOnAction(this::handleNavigation);
                if (addExpenseButton != null)
                        addExpenseButton.setOnAction(this::handleNavigation);
                if (settingsButton != null)
                        settingsButton.setOnAction(this::handleNavigation);
                if (logoutButton != null)
                        logoutButton.setOnAction(this::handleNavigation);
                if (budgetsButton != null)
                        budgetsButton.setOnAction(this::handleNavigation);
                if (goalsButton != null)
                        goalsButton.setOnAction(this::handleNavigation);

                // Add transaction button
                if (addTransactionButton != null) {
                        addTransactionButton.setOnAction(event -> {
                                try {
                                        App.setRoot("addExpense");
                                } catch (IOException e) {
                                        e.printStackTrace();
                                        showAlert("Navigation Error", "Could not navigate to Add Transaction screen");
                                }
                        });
                }
        }

        private void handleNavigation(ActionEvent event) {
                if (!(event.getSource() instanceof Button))
                        return;

                Button source = (Button) event.getSource();
                String buttonId = source.getId();
                try {
                        switch (buttonId) {
                                case "homeButton":
                                case "dashboardButton":
                                        App.setRoot("dashboard");
                                        break;
                                case "transactionsButton":
                                        // Already on transactions screen
                                        break;
                                case "addExpenseButton":
                                        App.setRoot("addExpense");
                                        break;
                                case "settingsButton":
                                        App.setRoot("settings");
                                        break;
                                case "budgetsButton":
                                        App.setRoot("budgets");
                                        break;
                                case "goalsButton":
                                        App.setRoot("goals");
                                        break;
                                case "logoutButton":
                                        handleLogout();
                                        break;
                                default:
                                        System.out.println("Unknown button ID: " + buttonId);
                        }
                } catch (IOException e) {
                        e.printStackTrace();
                        showAlert("Navigation Error", "Could not navigate to the requested page");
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
                        showAlert("Logout Error", "Could not complete the logout process");
                }
        }

        public void addTransaction(Transaction transaction) {
                // Add to shared service instead of directly to local list
                App.getTransactionService().addTransaction(transaction);
        }

        private void showAlert(String title, String message) {
                Alert alert = new Alert(AlertType.ERROR);
                alert.setTitle(title);
                alert.setHeaderText(null);
                alert.setContentText(message);
                alert.showAndWait();
        }
}
