package com.financeapp.services;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import com.financeapp.dao.TransactionDAO;
import com.financeapp.dao.UserDAO;
import com.financeapp.models.Transaction;
import com.financeapp.enums.TransactionType;
import com.financeapp.enums.CategoryType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public interface TransactionService {
    boolean addTransaction(String username, BigDecimal amount, TransactionType type,
            CategoryType category, String description);

    List<Transaction> getUserTransactions(String username);

    boolean deleteTransaction(String username, long transactionId);

    List<Transaction> getTransactionsByDateRange(String username, LocalDateTime start, LocalDateTime end);

    BigDecimal calculateBalance(String username);

    BigDecimal calculateIncomeForPeriod(String username, LocalDateTime start, LocalDateTime end);

    BigDecimal calculateExpensesForPeriod(String username, LocalDateTime start, LocalDateTime end);

    ObservableList<Transaction> getAllTransactions();

    void addTransaction(Transaction transaction);

    void addUpdateListener(Runnable listener);
}