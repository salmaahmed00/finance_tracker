package com.financeapp.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListView;
import javafx.scene.text.Text;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.chart.PieChart.Data;
import javafx.scene.control.Tooltip;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import java.io.FileWriter;
import java.io.IOException;
import java.io.File;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import com.financeapp.enums.CategoryType;
import com.financeapp.dao.SessionDAO;
import com.financeapp.dao.TransactionDAO;
import com.financeapp.App;
import com.financeapp.models.Transaction;
import com.financeapp.dao.UserDAO;
import com.financeapp.models.User;
import javafx.event.ActionEvent;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import com.financeapp.enums.TransactionType;
import java.time.LocalDateTime;
import javafx.application.Platform;
import java.util.HashMap;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.HashSet;
import java.util.Set;

public class DashboardController {

    @FXML
    private Text totalBalanceText;

    @FXML
    private Text monthlyIncomeText;

    @FXML
    private Text monthlyExpensesText;

    @FXML
    private PieChart categoryPieChart;

    @FXML
    private LineChart<String, Number> trendLineChart;

    @FXML
    private ComboBox<String> transactionTypeFilter;

    @FXML
    private ComboBox<String> categoryFilter;

    @FXML
    private DatePicker dateFilter;

    @FXML
    private ListView<String> transactionListView;

    @FXML
    private Button addTransactionButton;

    @FXML
    private Button logoutButton;

    @FXML
    private TextField searchField;

    @FXML
    private Button homeButton, transactionsButton, addExpenseButton, settingsButton, sendMoneyButton;

    @FXML
    private Button budgetsButton, goalsButton, dashboardButton;

    @FXML
    private Button backButton;

    @FXML
    private Text topCategoryInsight;

    @FXML
    private Text budgetInsight;

    @FXML
    private Text savingsInsight;

    private final SessionDAO sessionDAO = new SessionDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final UserDAO userDAO = new UserDAO();

    private ObservableList<Transaction> transactions = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Register with the shared transaction service
        App.getTransactionService().addUpdateListener(this::updateFromService);

        // Initial load
        updateFromService();

        setupButtons();
        setupBackButton();
        setupCharts();
        setupFilters();
        setupSearch();
        generateInsights();
    }

    // Update from the shared transaction service
    private void updateFromService() {
        // Get transactions from the shared service
        transactions.setAll(App.getTransactionService().getAllTransactions());

        // Update the dashboard data
        updateDashboard();
    }

    private void setupButtons() {
        if (logoutButton != null)
            logoutButton.setOnAction(this::handleNavigation);
        if (homeButton != null)
            homeButton.setOnAction(this::handleNavigation);
        if (transactionsButton != null)
            transactionsButton.setOnAction(this::handleNavigation);
        if (addExpenseButton != null)
            addExpenseButton.setOnAction(this::handleNavigation);
        if (settingsButton != null)
            settingsButton.setOnAction(this::handleNavigation);
        if (dashboardButton != null)
            dashboardButton.setOnAction(this::handleNavigation);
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
                    showAlert(AlertType.ERROR, "Navigation Error", "Could not navigate to Add Transaction screen");
                }
            });
        }
    }

    private void setupBackButton() {
        // Check if the button exists before trying to use it
        if (backButton != null) {
            backButton.setOnAction(event -> {
                try {
                    App.setRoot("login");
                } catch (IOException e) {
                    e.printStackTrace();
                    showAlert(AlertType.ERROR, "Navigation Error", "Could not return to login screen");
                }
            });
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

    private void loadMockTransactions() {
        transactions.clear();
        // Monthly salary
        transactions.add(new Transaction(1L, "User1", new BigDecimal("3500.00"), TransactionType.INCOME,
                CategoryType.SALARY, "Monthly Salary", LocalDateTime.now().withDayOfMonth(1)));
        // Freelance project
        transactions.add(new Transaction(2L, "User1", new BigDecimal("750.00"), TransactionType.INCOME,
                CategoryType.FREELANCE, "Website Design Project", LocalDateTime.now().minusDays(15)));
        // Dividend income
        transactions.add(new Transaction(3L, "User1", new BigDecimal("125.50"), TransactionType.INCOME,
                CategoryType.INVESTMENT, "Stock Dividends", LocalDateTime.now().minusDays(7)));

        // Regular expenses
        transactions.add(new Transaction(4L, "User1", new BigDecimal("1200.00"), TransactionType.EXPENSE,
                CategoryType.BILLS, "Apartment Rent", LocalDateTime.now().minusDays(3)));
        transactions.add(new Transaction(5L, "User1", new BigDecimal("85.75"), TransactionType.EXPENSE,
                CategoryType.BILLS, "Electricity Bill", LocalDateTime.now().minusDays(5)));
        transactions.add(new Transaction(6L, "User1", new BigDecimal("45.99"), TransactionType.EXPENSE,
                CategoryType.BILLS, "Internet Subscription", LocalDateTime.now().minusDays(6)));
        transactions.add(new Transaction(7L, "User1", new BigDecimal("15.99"), TransactionType.EXPENSE,
                CategoryType.ENTERTAINMENT, "Netflix Subscription", LocalDateTime.now().minusDays(8)));
        transactions.add(new Transaction(8L, "User1", new BigDecimal("9.99"), TransactionType.EXPENSE,
                CategoryType.ENTERTAINMENT, "Spotify Premium", LocalDateTime.now().minusDays(10)));
        transactions.add(new Transaction(9L, "User1", new BigDecimal("120.50"), TransactionType.EXPENSE,
                CategoryType.GROCERIES, "Weekly Grocery Shopping", LocalDateTime.now().minusDays(2)));
        transactions.add(new Transaction(10L, "User1", new BigDecimal("35.25"), TransactionType.EXPENSE,
                CategoryType.FOOD, "Dinner at Italian Restaurant", LocalDateTime.now().minusDays(4)));
        transactions.add(new Transaction(11L, "User1", new BigDecimal("4.75"), TransactionType.EXPENSE,
                CategoryType.FOOD, "Coffee Shop", LocalDateTime.now().minusDays(1)));
        transactions.add(new Transaction(12L, "User1", new BigDecimal("25.50"), TransactionType.EXPENSE,
                CategoryType.TRANSPORT, "Uber Ride", LocalDateTime.now().minusDays(3)));
        transactions.add(new Transaction(13L, "User1", new BigDecimal("65.00"), TransactionType.EXPENSE,
                CategoryType.TRANSPORT, "Monthly Metro Pass", LocalDateTime.now().minusDays(12)));
        transactions.add(new Transaction(14L, "User1", new BigDecimal("45.00"), TransactionType.EXPENSE,
                CategoryType.ENTERTAINMENT, "Movie Theater Tickets", LocalDateTime.now().minusDays(9)));
        transactions.add(new Transaction(15L, "User1", new BigDecimal("199.99"), TransactionType.EXPENSE,
                CategoryType.SHOPPING, "New Headphones", LocalDateTime.now().minusDays(14)));

        // Add transactions from previous months for trend data
        transactions.add(new Transaction(16L, "User1", new BigDecimal("3500.00"), TransactionType.INCOME,
                CategoryType.SALARY, "Monthly Salary", LocalDateTime.now().minusMonths(1).withDayOfMonth(1)));
        transactions.add(new Transaction(17L, "User1", new BigDecimal("1200.00"), TransactionType.EXPENSE,
                CategoryType.BILLS, "Apartment Rent", LocalDateTime.now().minusMonths(1).withDayOfMonth(3)));
        transactions.add(new Transaction(18L, "User1", new BigDecimal("92.30"), TransactionType.EXPENSE,
                CategoryType.BILLS, "Electricity Bill", LocalDateTime.now().minusMonths(1).withDayOfMonth(10)));
        transactions.add(new Transaction(19L, "User1", new BigDecimal("110.25"), TransactionType.EXPENSE,
                CategoryType.GROCERIES, "Monthly Groceries", LocalDateTime.now().minusMonths(1).withDayOfMonth(15)));

        transactions.add(new Transaction(20L, "User1", new BigDecimal("3500.00"), TransactionType.INCOME,
                CategoryType.SALARY, "Monthly Salary", LocalDateTime.now().minusMonths(2).withDayOfMonth(1)));
        transactions.add(new Transaction(21L, "User1", new BigDecimal("1200.00"), TransactionType.EXPENSE,
                CategoryType.BILLS, "Apartment Rent", LocalDateTime.now().minusMonths(2).withDayOfMonth(3)));
        transactions.add(new Transaction(22L, "User1", new BigDecimal("88.45"), TransactionType.EXPENSE,
                CategoryType.BILLS, "Electricity Bill", LocalDateTime.now().minusMonths(2).withDayOfMonth(12)));
        transactions.add(new Transaction(23L, "User1", new BigDecimal("105.75"), TransactionType.EXPENSE,
                CategoryType.GROCERIES, "Monthly Groceries", LocalDateTime.now().minusMonths(2).withDayOfMonth(16)));

        transactions.add(new Transaction(24L, "User1", new BigDecimal("3500.00"), TransactionType.INCOME,
                CategoryType.SALARY, "Monthly Salary", LocalDateTime.now().minusMonths(3).withDayOfMonth(1)));
        transactions.add(new Transaction(25L, "User1", new BigDecimal("1200.00"), TransactionType.EXPENSE,
                CategoryType.BILLS, "Apartment Rent", LocalDateTime.now().minusMonths(3).withDayOfMonth(3)));
    }

    private void updateDashboard() {
        BigDecimal totalIncome = transactions.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalExpenses = transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalBalanceText != null)
            totalBalanceText.setText(String.format("$%.2f", totalIncome.subtract(totalExpenses)));
        if (monthlyIncomeText != null)
            monthlyIncomeText.setText(String.format("$%.2f", totalIncome));
        if (monthlyExpensesText != null)
            monthlyExpensesText.setText(String.format("$%.2f", totalExpenses));

        updateCategoryPieChart();
        updateTrendLineChart();
        updateTransactionList();
    }

    private void updateTransactionList() {
        if (transactionListView == null)
            return;

        // Clear the list
        transactionListView.getItems().clear();

        // Get the 10 most recent transactions
        transactions.stream()
                .sorted((t1, t2) -> t2.getDate().compareTo(t1.getDate()))
                .limit(10)
                .forEach(t -> {
                    String typeIcon = t.getType() == TransactionType.INCOME ? "↑ " : "↓ ";
                    String amountStyle = t.getType() == TransactionType.INCOME ? "income-amount" : "expense-amount";

                    // Format the data to display
                    String formattedDate = t.getDate().format(DateTimeFormatter.ofPattern("MMM dd"));
                    String formattedAmount = String.format("$%.2f", t.getAmount());

                    // Create a properly formatted string for displaying the transaction
                    String displayText = typeIcon + t.getDescription() + " - " + formattedAmount + " - "
                            + formattedDate;

                    // Add formatted string to list instead of raw transaction object
                    transactionListView.getItems().add(displayText);
                });
    }

    private void updateCategoryPieChart() {
        categoryPieChart.getData().clear();

        // Group transactions by category
        Map<CategoryType, BigDecimal> categoryTotals = new HashMap<>();

        for (Transaction transaction : transactions) {
            if (transaction.getType() == TransactionType.EXPENSE) {
                CategoryType category = transaction.getCategory();
                BigDecimal currentTotal = categoryTotals.getOrDefault(category, BigDecimal.ZERO);
                categoryTotals.put(category, currentTotal.add(transaction.getAmount()));
            }
        }

        // Add data to chart
        for (Map.Entry<CategoryType, BigDecimal> entry : categoryTotals.entrySet()) {
            PieChart.Data slice = new PieChart.Data(
                    entry.getKey().getDisplayName(),
                    entry.getValue().doubleValue());
            categoryPieChart.getData().add(slice);
        }
    }

    private void updateTrendLineChart() {
        trendLineChart.getData().clear();

        // Group transactions by day
        Map<LocalDate, BigDecimal> dailyExpenses = new HashMap<>();
        Map<LocalDate, BigDecimal> dailyIncome = new HashMap<>();

        LocalDate now = LocalDate.now();
        LocalDate startDate = now.minusDays(30);

        // Initialize all days with zero
        for (int i = 0; i <= 30; i++) {
            LocalDate date = startDate.plusDays(i);
            dailyExpenses.put(date, BigDecimal.ZERO);
            dailyIncome.put(date, BigDecimal.ZERO);
        }

        // Sum transactions by day
        for (Transaction transaction : transactions) {
            LocalDate date = transaction.getDate().toLocalDate();

            // Only include last 30 days
            if (date.isAfter(startDate.minusDays(1)) && !date.isAfter(now)) {
                if (transaction.getType() == TransactionType.EXPENSE) {
                    BigDecimal current = dailyExpenses.getOrDefault(date, BigDecimal.ZERO);
                    dailyExpenses.put(date, current.add(transaction.getAmount()));
                } else {
                    BigDecimal current = dailyIncome.getOrDefault(date, BigDecimal.ZERO);
                    dailyIncome.put(date, current.add(transaction.getAmount()));
                }
            }
        }

        // Create series for expenses
        XYChart.Series<String, Number> expenseSeries = new XYChart.Series<>();
        expenseSeries.setName("Expenses");

        // Create series for income
        XYChart.Series<String, Number> incomeSeries = new XYChart.Series<>();
        incomeSeries.setName("Income");

        // Format for date display
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd");

        // Add data points for each day
        for (int i = 0; i <= 30; i++) {
            LocalDate date = startDate.plusDays(i);
            String dateStr = date.format(formatter);

            // Add expense data point
            expenseSeries.getData().add(
                    new XYChart.Data<>(dateStr, dailyExpenses.get(date)));

            // Add income data point
            incomeSeries.getData().add(
                    new XYChart.Data<>(dateStr, dailyIncome.get(date)));
        }

        // Add both series to chart
        trendLineChart.getData().addAll(expenseSeries, incomeSeries);
    }

    private void setupFilters() {
        if (categoryFilter == null || transactionTypeFilter == null)
            return;

        // Create and populate the ObservableLists
        ObservableList<String> categoryItems = FXCollections.observableArrayList();
        ObservableList<String> typeItems = FXCollections.observableArrayList();

        // Add "All" option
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
        categoryFilter.setOnAction(event -> applyDashboardFilter());
        transactionTypeFilter.setOnAction(event -> applyDashboardFilter());
        if (dateFilter != null) {
            dateFilter.setOnAction(event -> applyDashboardFilter());
        }
    }

    private void applyDashboardFilter() {
        // Start with all transactions
        List<Transaction> filteredTransactions = new ArrayList<>(transactions);

        // Filter by transaction type
        if (transactionTypeFilter != null && transactionTypeFilter.getValue() != null &&
                !transactionTypeFilter.getValue().equals("All Types")) {
            String selectedType = transactionTypeFilter.getValue();
            filteredTransactions = filteredTransactions.stream()
                    .filter(t -> t.getType().getDisplayName().equalsIgnoreCase(selectedType))
                    .collect(Collectors.toList());
        }

        // Filter by category
        if (categoryFilter != null && categoryFilter.getValue() != null &&
                !categoryFilter.getValue().equals("All Categories")) {
            String selectedCategory = categoryFilter.getValue();
            filteredTransactions = filteredTransactions.stream()
                    .filter(t -> t.getCategory().getDisplayName().equalsIgnoreCase(selectedCategory))
                    .collect(Collectors.toList());
        }

        // Filter by date
        if (dateFilter != null && dateFilter.getValue() != null) {
            LocalDate selectedDate = dateFilter.getValue();
            filteredTransactions = filteredTransactions.stream()
                    .filter(t -> t.getDate().toLocalDate().equals(selectedDate))
                    .collect(Collectors.toList());
        }

        // Filter by search term
        if (searchField != null && searchField.getText() != null && !searchField.getText().isEmpty()) {
            String searchTerm = searchField.getText().toLowerCase();
            filteredTransactions = filteredTransactions.stream()
                    .filter(t -> t.getDescription().toLowerCase().contains(searchTerm) ||
                            t.getCategory().getDisplayName().toLowerCase().contains(searchTerm) ||
                            t.getAmount().toString().contains(searchTerm))
                    .collect(Collectors.toList());
        }

        updateDashboardWithFilteredData(filteredTransactions);
    }

    private void updateDashboardWithFilteredData(List<Transaction> filteredTransactions) {
        // Store the original transactions temporarily
        ObservableList<Transaction> originalTransactions = FXCollections.observableArrayList(transactions);

        // Update the transactions list with filtered data for calculations
        transactions.setAll(filteredTransactions);

        // Update dashboard with filtered data
        updateDashboard();

        // Restore original transactions
        transactions.setAll(originalTransactions);
    }

    private void setupSearch() {
        // Set up search functionality
        if (searchField != null) {
            searchField.textProperty().addListener((observable, oldValue, newValue) -> {
                applyDashboardFilter();
            });
        }
    }

    @FXML
    private void handleViewAllTransactions() {
        loadMockTransactions();
        updateDashboard();
    }

    @FXML
    private void handleExportToCSV() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Transactions");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        File file = fileChooser.showSaveDialog(null);
        if (file != null) {
            try (FileWriter writer = new FileWriter(file)) {
                writer.write("ID,User,Amount,Type,Category,Description,Date\n");
                Long userId = sessionDAO.getUserIdFromSession(App.getCurrentSessionToken()).orElse(null);
                String username = userId != null ? userDAO.findById(userId).map(User::getUsername).orElse(null) : null;
                if (username == null || username.isEmpty()) {
                    return;
                }
                List<Transaction> transactions = transactionDAO.getTransactionsByUser(userId);
                for (Transaction t : transactions) {
                    writer.write(String.format("%d,%s,%s,%s,%s,%s,%s\n",
                            t.getId(),
                            t.getUser(),
                            t.getAmount().toString(),
                            t.getType(),
                            t.getCategory(),
                            t.getDescription(),
                            t.getDate().toString()));
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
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
                    App.setRoot("transactions");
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
            showAlert(AlertType.ERROR, "Navigation Error", "Could not navigate to the requested page");
        }
    }

    private void showAlert(AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Helper method to check if a transaction already exists in our list
    private boolean transactionExists(long id) {
        for (Transaction t : transactions) {
            if (t.getId() == id) {
                return true;
            }
        }
        return false;
    }

    private void setupCharts() {
        // Setup pie chart for category breakdown
        updateCategoryPieChart();

        // Setup line chart for monthly trend
        updateTrendLineChart();
    }

    private void generateInsights() {
        // Get top spending category
        generateTopCategoryInsight();

        // Generate budget insight
        generateBudgetInsight();

        // Generate savings goal insight
        generateSavingsInsight();
    }

    private void generateTopCategoryInsight() {
        // Group expenses by category
        Map<CategoryType, BigDecimal> categoryTotals = new HashMap<>();

        for (Transaction transaction : transactions) {
            if (transaction.getType() == TransactionType.EXPENSE) {
                CategoryType category = transaction.getCategory();
                BigDecimal currentTotal = categoryTotals.getOrDefault(category, BigDecimal.ZERO);
                categoryTotals.put(category, currentTotal.add(transaction.getAmount()));
            }
        }

        // Find category with highest total
        CategoryType topCategory = null;
        BigDecimal highestTotal = BigDecimal.ZERO;

        for (Map.Entry<CategoryType, BigDecimal> entry : categoryTotals.entrySet()) {
            if (entry.getValue().compareTo(highestTotal) > 0) {
                highestTotal = entry.getValue();
                topCategory = entry.getKey();
            }
        }

        // Set insight text
        if (topCategory != null) {
            topCategoryInsight.setText("You spent most on " + topCategory.getDisplayName() +
                    " this month ($" + highestTotal + ")");
        } else {
            topCategoryInsight.setText("No expense transactions recorded this month");
        }
    }

    private void generateBudgetInsight() {
        // In a real app, this would check actual budgets
        // For demo, we'll use mock data

        // Get a random category that has transactions
        Set<CategoryType> expenseCategories = new HashSet<>();
        for (Transaction transaction : transactions) {
            if (transaction.getType() == TransactionType.EXPENSE) {
                expenseCategories.add(transaction.getCategory());
            }
        }

        if (!expenseCategories.isEmpty()) {
            // Pick a random category
            CategoryType[] categories = expenseCategories.toArray(new CategoryType[0]);
            CategoryType randomCategory = categories[new Random().nextInt(categories.length)];

            // Generate random insight (staying within or exceeding budget)
            boolean withinBudget = new Random().nextBoolean();

            if (withinBudget) {
                budgetInsight.setText("You've stayed within your " +
                        randomCategory.getDisplayName() + " budget this month");
            } else {
                budgetInsight.setText("You've exceeded your " +
                        randomCategory.getDisplayName() + " budget by 15%");
            }
        } else {
            budgetInsight.setText("Set up a budget to track your spending");
        }
    }

    private void generateSavingsInsight() {
        // In a real app, this would check actual savings goals
        // For demo, we'll use mock data

        String[] goalNames = { "Vacation", "New Laptop", "Emergency Fund" };
        String goalName = goalNames[new Random().nextInt(goalNames.length)];

        int amountNeeded = 100 + new Random().nextInt(900);

        savingsInsight.setText("Save $" + amountNeeded + " more to reach your " +
                goalName + " goal");
    }

    private void navigateTo(String fxml) {
        try {
            App.setRoot(fxml);
        } catch (IOException e) {
            System.err.println("Error navigating to " + fxml + ": " + e.getMessage());
        }
    }
}