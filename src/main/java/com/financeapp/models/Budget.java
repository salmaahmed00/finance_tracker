package com.financeapp.models;

import com.financeapp.enums.CategoryType;

import java.math.BigDecimal;
import java.time.YearMonth;

public class Budget {
    private Long id;
    private String userId;
    private CategoryType category;
    private BigDecimal amount;
    private YearMonth yearMonth;

    public Budget(Long id, String userId, CategoryType category, BigDecimal amount, YearMonth yearMonth) {
        this.id = id;
        this.userId = userId;
        this.category = category;
        this.amount = amount;
        this.yearMonth = yearMonth;
    }

    // Constructor for creating a new budget (without ID)
    public Budget(String userId, CategoryType category, BigDecimal amount, YearMonth yearMonth) {
        this(null, userId, category, amount, yearMonth);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public CategoryType getCategory() {
        return category;
    }

    public void setCategory(CategoryType category) {
        this.category = category;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public YearMonth getYearMonth() {
        return yearMonth;
    }

    public void setYearMonth(YearMonth yearMonth) {
        this.yearMonth = yearMonth;
    }

    @Override
    public String toString() {
        return String.format(
                "Budget [id=%d, userId=%s, category=%s, amount=$%s, yearMonth=%s]",
                id, userId, category.getDisplayName(), amount.toString(), yearMonth.toString());
    }
}