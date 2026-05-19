package com.financeapp.enums;

public enum NotificationType {
    BILL_DUE("Bill Due", "warning"),
    BUDGET_ALERT("Budget Alert", "error"),
    TRANSACTION("Transaction", "info"),
    SECURITY("Security Alert", "error"),
    SYSTEM("System Message", "info");

    private final String displayName;
    private final String severity;

    NotificationType(String displayName, String severity) {
        this.displayName = displayName;
        this.severity = severity;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getSeverity() {
        return severity;
    }
}