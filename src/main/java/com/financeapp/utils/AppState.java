package com.financeapp.utils;

import com.financeapp.models.User;
import com.financeapp.services.AuthService;
import com.financeapp.services.TransactionService;
import com.financeapp.services.impl.AuthServiceImpl;
import com.financeapp.services.TransactionServiceImpl;

public class AppState {
    private static AppState instance;
    private final AuthService authService;
    private final TransactionService transactionService;

    private AppState() {
        this.authService = new AuthServiceImpl();
        this.transactionService = new TransactionServiceImpl();
    }

    public static AppState getInstance() {
        if (instance == null) {
            instance = new AppState();
        }
        return instance;
    }

    public AuthService getAuthService() {
        return authService;
    }

    public TransactionService getTransactionService() {
        return transactionService;
    }

    public User getCurrentUser() {
        return authService.getCurrentUser().orElse(null);
    }

    public boolean isLoggedIn() {
        return authService.isLoggedIn();
    }

    public void logout() {
        authService.logout();
    }
}