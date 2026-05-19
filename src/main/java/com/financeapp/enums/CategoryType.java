package com.financeapp.enums;

public enum CategoryType {
    FOOD,
    ENTERTAINMENT,
    BILLS,
    TRANSPORT,
    GROCERIES,
    SALARY,
    FREELANCE,
    INVESTMENT,
    SHOPPING,
    OTHER;

    public boolean isExpenseCategory() {
        // Define which categories are considered expenses
        return this != SALARY && this != FREELANCE && this != INVESTMENT;
    }

    public String getDisplayName() {
        switch (this) {
            case FOOD:
                return "Food";
            case ENTERTAINMENT:
                return "Entertainment";
            case BILLS:
                return "Bills";
            case TRANSPORT:
                return "Transport";
            case GROCERIES:
                return "Groceries";
            case SALARY:
                return "Salary";
            case FREELANCE:
                return "Freelance";
            case INVESTMENT:
                return "Investment";
            case SHOPPING:
                return "Shopping";
            case OTHER:
                return "Other";
            default:
                return this.name();
        }
    }
}