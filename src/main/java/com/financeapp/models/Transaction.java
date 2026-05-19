package com.financeapp.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.financeapp.enums.TransactionType;
import com.financeapp.enums.CategoryType;

public class Transaction {
    private Long id;
    private String user;
    private BigDecimal amount;
    private TransactionType type;
    private CategoryType category;
    private String description;
    private LocalDateTime date;
    private Long accountId;
    private Long userId;
    private String notes;

    public Transaction(Long id, String user, BigDecimal amount, TransactionType type, CategoryType category,
            String description,
            LocalDateTime date) {
        this.id = id;
        this.user = user;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.description = description;
        this.date = date;
    }

    // Add a constructor to match the parameters used in TransactionFileHandler
    public Transaction(Long id, String user, BigDecimal amount, TransactionType type, String category,
            String description, LocalDateTime date) {
        this.id = id;
        this.user = user;
        this.amount = amount;
        this.type = type;
        this.category = CategoryType.valueOf(category);
        this.description = description;
        this.date = date;
    }

    public Transaction(Long id, String user, BigDecimal amount, String type, String category, String description,
            LocalDateTime date) {
        this.id = id;
        this.user = user;
        this.amount = amount;
        this.type = TransactionType.valueOf(type);
        this.category = CategoryType.valueOf(category);
        this.description = description;
        this.date = date;
    }

    public Transaction(TransactionType type, CategoryType category, BigDecimal amount, String description) {
        this.type = type;
        this.category = category;
        this.amount = amount;
        this.description = description;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public CategoryType getCategory() {
        return category;
    }

    public void setCategory(CategoryType category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public Long getAccountId() {
        return accountId;
    }

    public Long getUserId() {
        return userId;
    }

    public LocalDateTime getTransactionDate() {
        return date;
    }

    public String getNotes() {
        return notes;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public void setTransactionDate(LocalDateTime transactionDate) {
        this.date = transactionDate;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}