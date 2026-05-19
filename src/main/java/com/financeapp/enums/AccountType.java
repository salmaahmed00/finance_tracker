package com.financeapp.enums;

public enum AccountType {
    SAVINGS("Savings Account"),
    CHECKING("Checking Account"),
    INVESTMENT("Investment Account"),
    CREDIT("Credit Account");

    private final String displayName;

    AccountType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}