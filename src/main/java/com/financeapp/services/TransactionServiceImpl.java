package com.financeapp.services;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import com.financeapp.models.Transaction;
import com.financeapp.dao.TransactionDAO;
import com.financeapp.enums.CategoryType;
import com.financeapp.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TransactionServiceImpl implements TransactionService {
    private final ObservableList<Transaction> allTransactions = FXCollections.observableArrayList();
    private final TransactionDAO transactionDAO;

    // Add listeners to be notified when transactions change
    private final List<Runnable> updateListeners = new ArrayList<>();

    public TransactionServiceImpl() {
        this.transactionDAO = new TransactionDAO();
        loadInitialTransactions();
    }

    private void loadInitialTransactions() {
        // Load transactions from DAO or mock data
        List<Transaction> transactions = transactionDAO.getTransactionsByUser("User1"); // Default user

        if (transactions.isEmpty()) {
            // Add mock transactions if no transactions exist
            createMockTransactions();
        } else {
            allTransactions.setAll(transactions);
        }
    }

    private void createMockTransactions() {
        // Create mock transactions to ensure the app has data
        // Income transactions
        allTransactions.add(new Transaction(1L, "User1", new BigDecimal("3500.00"), TransactionType.INCOME,
                CategoryType.SALARY, "Monthly Salary", LocalDateTime.now().withDayOfMonth(1)));
        allTransactions.add(new Transaction(2L, "User1", new BigDecimal("750.00"), TransactionType.INCOME,
                CategoryType.FREELANCE, "Website Design Project", LocalDateTime.now().minusDays(15)));
        allTransactions.add(new Transaction(3L, "User1", new BigDecimal("125.50"), TransactionType.INCOME,
                CategoryType.INVESTMENT, "Stock Dividends", LocalDateTime.now().minusDays(7)));
        allTransactions.add(new Transaction(4L, "User1", new BigDecimal("180.00"), TransactionType.INCOME,
                CategoryType.FREELANCE, "Logo Design Work", LocalDateTime.now().minusDays(20)));
        allTransactions.add(new Transaction(5L, "User1", new BigDecimal("50.00"), TransactionType.INCOME,
                CategoryType.OTHER, "Gift Money", LocalDateTime.now().minusDays(5)));

        // Bills and utilities
        allTransactions.add(new Transaction(6L, "User1", new BigDecimal("1200.00"), TransactionType.EXPENSE,
                CategoryType.BILLS, "Apartment Rent", LocalDateTime.now().minusDays(3)));
        allTransactions.add(new Transaction(7L, "User1", new BigDecimal("85.75"), TransactionType.EXPENSE,
                CategoryType.BILLS, "Electricity Bill", LocalDateTime.now().minusDays(5)));
        allTransactions.add(new Transaction(8L, "User1", new BigDecimal("45.99"), TransactionType.EXPENSE,
                CategoryType.BILLS, "Internet Subscription", LocalDateTime.now().minusDays(6)));
        allTransactions.add(new Transaction(9L, "User1", new BigDecimal("38.50"), TransactionType.EXPENSE,
                CategoryType.BILLS, "Water Bill", LocalDateTime.now().minusDays(8)));
        allTransactions.add(new Transaction(10L, "User1", new BigDecimal("55.00"), TransactionType.EXPENSE,
                CategoryType.BILLS, "Mobile Phone Plan", LocalDateTime.now().minusDays(10)));

        // Entertainment
        allTransactions.add(new Transaction(11L, "User1", new BigDecimal("15.99"), TransactionType.EXPENSE,
                CategoryType.ENTERTAINMENT, "Netflix Subscription", LocalDateTime.now().minusDays(8)));
        allTransactions.add(new Transaction(12L, "User1", new BigDecimal("9.99"), TransactionType.EXPENSE,
                CategoryType.ENTERTAINMENT, "Spotify Premium", LocalDateTime.now().minusDays(10)));
        allTransactions.add(new Transaction(13L, "User1", new BigDecimal("45.00"), TransactionType.EXPENSE,
                CategoryType.ENTERTAINMENT, "Movie Theater Tickets", LocalDateTime.now().minusDays(9)));
        allTransactions.add(new Transaction(14L, "User1", new BigDecimal("70.00"), TransactionType.EXPENSE,
                CategoryType.ENTERTAINMENT, "Concert Tickets", LocalDateTime.now().minusDays(12)));
        allTransactions.add(new Transaction(15L, "User1", new BigDecimal("12.99"), TransactionType.EXPENSE,
                CategoryType.ENTERTAINMENT, "Book Purchase", LocalDateTime.now().minusDays(4)));

        // Food
        allTransactions.add(new Transaction(16L, "User1", new BigDecimal("35.25"), TransactionType.EXPENSE,
                CategoryType.FOOD, "Dinner at Italian Restaurant", LocalDateTime.now().minusDays(4)));
        allTransactions.add(new Transaction(17L, "User1", new BigDecimal("4.75"), TransactionType.EXPENSE,
                CategoryType.FOOD, "Coffee Shop", LocalDateTime.now().minusDays(1)));
        allTransactions.add(new Transaction(18L, "User1", new BigDecimal("12.50"), TransactionType.EXPENSE,
                CategoryType.FOOD, "Lunch at Sandwich Shop", LocalDateTime.now().minusDays(2)));
        allTransactions.add(new Transaction(19L, "User1", new BigDecimal("28.75"), TransactionType.EXPENSE,
                CategoryType.FOOD, "Pizza Delivery", LocalDateTime.now().minusDays(6)));
        allTransactions.add(new Transaction(20L, "User1", new BigDecimal("18.50"), TransactionType.EXPENSE,
                CategoryType.FOOD, "Takeout from Thai Restaurant", LocalDateTime.now().minusDays(3)));

        // Groceries
        allTransactions.add(new Transaction(21L, "User1", new BigDecimal("120.50"), TransactionType.EXPENSE,
                CategoryType.GROCERIES, "Weekly Grocery Shopping", LocalDateTime.now().minusDays(2)));
        allTransactions.add(new Transaction(22L, "User1", new BigDecimal("85.30"), TransactionType.EXPENSE,
                CategoryType.GROCERIES, "Supermarket Run", LocalDateTime.now().minusDays(9)));
        allTransactions.add(new Transaction(23L, "User1", new BigDecimal("35.25"), TransactionType.EXPENSE,
                CategoryType.GROCERIES, "Organic Market Shopping", LocalDateTime.now().minusDays(16)));
        allTransactions.add(new Transaction(24L, "User1", new BigDecimal("15.75"), TransactionType.EXPENSE,
                CategoryType.GROCERIES, "Bakery Items", LocalDateTime.now().minusDays(4)));
        allTransactions.add(new Transaction(25L, "User1", new BigDecimal("28.45"), TransactionType.EXPENSE,
                CategoryType.GROCERIES, "Fruit and Vegetables", LocalDateTime.now().minusDays(7)));

        // Transportation
        allTransactions.add(new Transaction(26L, "User1", new BigDecimal("25.50"), TransactionType.EXPENSE,
                CategoryType.TRANSPORT, "Uber Ride", LocalDateTime.now().minusDays(3)));
        allTransactions.add(new Transaction(27L, "User1", new BigDecimal("65.00"), TransactionType.EXPENSE,
                CategoryType.TRANSPORT, "Monthly Metro Pass", LocalDateTime.now().minusDays(12)));
        allTransactions.add(new Transaction(28L, "User1", new BigDecimal("45.75"), TransactionType.EXPENSE,
                CategoryType.TRANSPORT, "Gas Refill", LocalDateTime.now().minusDays(8)));
        allTransactions.add(new Transaction(29L, "User1", new BigDecimal("18.50"), TransactionType.EXPENSE,
                CategoryType.TRANSPORT, "Taxi Ride", LocalDateTime.now().minusDays(5)));
        allTransactions.add(new Transaction(30L, "User1", new BigDecimal("12.00"), TransactionType.EXPENSE,
                CategoryType.TRANSPORT, "Bus Tickets", LocalDateTime.now().minusDays(11)));

        // Shopping
        allTransactions.add(new Transaction(31L, "User1", new BigDecimal("199.99"), TransactionType.EXPENSE,
                CategoryType.SHOPPING, "New Headphones", LocalDateTime.now().minusDays(14)));
        allTransactions.add(new Transaction(32L, "User1", new BigDecimal("59.95"), TransactionType.EXPENSE,
                CategoryType.SHOPPING, "Clothes Shopping", LocalDateTime.now().minusDays(18)));
        allTransactions.add(new Transaction(33L, "User1", new BigDecimal("29.99"), TransactionType.EXPENSE,
                CategoryType.SHOPPING, "Phone Case", LocalDateTime.now().minusDays(21)));
        allTransactions.add(new Transaction(34L, "User1", new BigDecimal("120.00"), TransactionType.EXPENSE,
                CategoryType.SHOPPING, "Running Shoes", LocalDateTime.now().minusDays(25)));
        allTransactions.add(new Transaction(35L, "User1", new BigDecimal("15.50"), TransactionType.EXPENSE,
                CategoryType.SHOPPING, "Office Supplies", LocalDateTime.now().minusDays(19)));

        // Previous months data for trend charts
        allTransactions.add(new Transaction(36L, "User1", new BigDecimal("3500.00"), TransactionType.INCOME,
                CategoryType.SALARY, "Monthly Salary",
                LocalDateTime.now().minusMonths(1).withDayOfMonth(1)));
        allTransactions.add(new Transaction(37L, "User1", new BigDecimal("1200.00"), TransactionType.EXPENSE,
                CategoryType.BILLS, "Apartment Rent",
                LocalDateTime.now().minusMonths(1).withDayOfMonth(3)));
        allTransactions.add(new Transaction(38L, "User1", new BigDecimal("92.30"), TransactionType.EXPENSE,
                CategoryType.BILLS, "Electricity Bill",
                LocalDateTime.now().minusMonths(1).withDayOfMonth(10)));
        allTransactions.add(new Transaction(39L, "User1", new BigDecimal("110.25"), TransactionType.EXPENSE,
                CategoryType.GROCERIES, "Monthly Groceries",
                LocalDateTime.now().minusMonths(1).withDayOfMonth(15)));
        allTransactions.add(new Transaction(40L, "User1", new BigDecimal("50.00"), TransactionType.EXPENSE,
                CategoryType.ENTERTAINMENT, "Gaming Subscription",
                LocalDateTime.now().minusMonths(1).withDayOfMonth(20)));
    }

    @Override
    public ObservableList<Transaction> getAllTransactions() {
        return allTransactions;
    }

    @Override
    public List<Transaction> getUserTransactions(String username) {
        return transactionDAO.getTransactionsByUser(username);
    }

    @Override
    public boolean addTransaction(String username, BigDecimal amount, TransactionType type, CategoryType category,
            String description) {
        Transaction transaction = new Transaction(
                System.currentTimeMillis(),
                username,
                amount,
                type,
                category,
                description,
                LocalDateTime.now());

        boolean success = transactionDAO.createTransaction(transaction);
        if (success) {
            allTransactions.add(transaction);
            notifyUpdateListeners();
        }
        return success;
    }

    @Override
    public void addTransaction(Transaction transaction) {
        // Save to database
        transactionDAO.createTransaction(transaction);

        // Add to observable list
        allTransactions.add(transaction);

        // Notify listeners
        notifyUpdateListeners();
    }

    @Override
    public boolean deleteTransaction(String username, long transactionId) {
        boolean success = transactionDAO.deleteTransaction(transactionId, username);
        if (success) {
            // Remove from observable list
            allTransactions.removeIf(t -> t.getId() == transactionId);
            notifyUpdateListeners();
        }
        return success;
    }

    @Override
    public List<Transaction> getTransactionsByDateRange(String username, LocalDateTime start, LocalDateTime end) {
        return transactionDAO.getTransactionsByDateRange(username, start, end);
    }

    @Override
    public BigDecimal calculateBalance(String username) {
        BigDecimal balance = BigDecimal.ZERO;
        for (Transaction t : allTransactions) {
            if (t.getUser().equals(username)) {
                if (t.getType() == TransactionType.INCOME) {
                    balance = balance.add(t.getAmount());
                } else {
                    balance = balance.subtract(t.getAmount());
                }
            }
        }
        return balance;
    }

    @Override
    public BigDecimal calculateIncomeForPeriod(String username, LocalDateTime start, LocalDateTime end) {
        BigDecimal income = BigDecimal.ZERO;
        for (Transaction t : allTransactions) {
            if (t.getUser().equals(username) && t.getType() == TransactionType.INCOME &&
                    !t.getDate().isBefore(start) && !t.getDate().isAfter(end)) {
                income = income.add(t.getAmount());
            }
        }
        return income;
    }

    @Override
    public BigDecimal calculateExpensesForPeriod(String username, LocalDateTime start, LocalDateTime end) {
        BigDecimal expenses = BigDecimal.ZERO;
        for (Transaction t : allTransactions) {
            if (t.getUser().equals(username) && t.getType() == TransactionType.EXPENSE &&
                    !t.getDate().isBefore(start) && !t.getDate().isAfter(end)) {
                expenses = expenses.add(t.getAmount());
            }
        }
        return expenses;
    }

    // Register a listener to be notified of changes
    @Override
    public void addUpdateListener(Runnable listener) {
        updateListeners.add(listener);
    }

    // Notify all listeners of changes
    private void notifyUpdateListeners() {
        for (Runnable listener : updateListeners) {
            listener.run();
        }
    }
}