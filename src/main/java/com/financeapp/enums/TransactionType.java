package com.financeapp.enums;

public enum TransactionType {
    INCOME("INCOME"),
    EXPENSE("EXPENSE"),
    TRANSFER("Transfer");

    private final String displayName;

    TransactionType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}