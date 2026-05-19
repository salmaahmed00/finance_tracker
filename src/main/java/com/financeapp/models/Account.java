package com.financeapp.models;

import com.financeapp.enums.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Account {
    private Long id;
    private Long userId;

    @NotBlank(message = "Account name is required")
    private String name;

    @NotNull(message = "Initial balance is required")
    @PositiveOrZero(message = "Balance cannot be negative")
    private BigDecimal balance;

    private String description;
    private boolean isDefault;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<Transaction> transactions;

    // Default constructor for JavaFX
    public Account() {
        this.balance = BigDecimal.ZERO;
        this.isDefault = false;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.transactions = new ArrayList<>();
    }

    public Account(String name, BigDecimal balance, String description) {
        this();
        this.name = name;
        this.balance = balance;
        this.description = description;
    }

    // Transaction Management
    public void addTransaction(Transaction transaction) {
        if (transaction != null) {
            transactions.add(transaction);
            updateBalance(transaction);
            this.updatedAt = LocalDateTime.now();
        }
    }

    private void updateBalance(Transaction transaction) {
        if (transaction.getType() == TransactionType.INCOME) {
            this.balance = this.balance.add(transaction.getAmount());
        } else if (transaction.getType() == TransactionType.EXPENSE) {
            this.balance = this.balance.subtract(transaction.getAmount());
        }
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.updatedAt = LocalDateTime.now();
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
        this.updatedAt = LocalDateTime.now();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isDefault() {
        return isDefault;
    }

    public void setDefault(boolean isDefault) {
        this.isDefault = isDefault;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public List<Transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }

    @Override
    public String toString() {
        return "Account{" +
                "id=" + id +
                ", userId=" + userId +
                ", name='" + name + '\'' +
                ", balance=" + balance +
                ", description='" + description + '\'' +
                ", isDefault=" + isDefault +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}