package com.financeapp.models;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Goal {
    private Long id;
    private String userId;
    private String name;
    private String description;
    private BigDecimal targetAmount;
    private BigDecimal currentAmount;
    private LocalDate targetDate;
    private LocalDate createdDate;
    private boolean completed;

    public Goal(Long id, String userId, String name, String description, BigDecimal targetAmount,
            BigDecimal currentAmount, LocalDate targetDate, LocalDate createdDate, boolean completed) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.description = description;
        this.targetAmount = targetAmount;
        this.currentAmount = currentAmount;
        this.targetDate = targetDate;
        this.createdDate = createdDate;
        this.completed = completed;
    }

    // Constructor for creating new goals (without ID)
    public Goal(String userId, String name, String description, BigDecimal targetAmount,
            BigDecimal currentAmount, LocalDate targetDate) {
        this(null, userId, name, description, targetAmount, currentAmount, targetDate, LocalDate.now(), false);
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getTargetAmount() {
        return targetAmount;
    }

    public void setTargetAmount(BigDecimal targetAmount) {
        this.targetAmount = targetAmount;
    }

    public BigDecimal getCurrentAmount() {
        return currentAmount;
    }

    public void setCurrentAmount(BigDecimal currentAmount) {
        this.currentAmount = currentAmount;

        // Update completion status if target is reached
        if (currentAmount.compareTo(targetAmount) >= 0) {
            this.completed = true;
        }
    }

    public void addAmount(BigDecimal amount) {
        this.currentAmount = this.currentAmount.add(amount);

        // Update completion status if target is reached
        if (this.currentAmount.compareTo(targetAmount) >= 0) {
            this.completed = true;
        }
    }

    public double getProgressPercentage() {
        if (targetAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }
        return Math.min(
                currentAmount.multiply(new BigDecimal(100))
                        .divide(targetAmount, 2, BigDecimal.ROUND_HALF_UP)
                        .doubleValue(),
                100.0);
    }

    public LocalDate getTargetDate() {
        return targetDate;
    }

    public void setTargetDate(LocalDate targetDate) {
        this.targetDate = targetDate;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDate createdDate) {
        this.createdDate = createdDate;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    @Override
    public String toString() {
        return String.format(
                "Goal [id=%d, name=%s, target=$%s, current=$%s, progress=%.1f%%, completed=%b]",
                id, name, targetAmount.toString(), currentAmount.toString(),
                getProgressPercentage(), completed);
    }
}