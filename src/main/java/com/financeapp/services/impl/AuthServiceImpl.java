package com.financeapp.services.impl;

import com.financeapp.models.User;
import com.financeapp.services.AuthService;
import com.financeapp.utils.SecurityUtil;
import com.financeapp.utils.ValidationUtil;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class AuthServiceImpl implements AuthService {
    // Temporary in-memory storage until database integration
    private final ConcurrentHashMap<String, User> usersByEmail = new ConcurrentHashMap<>();
    private User currentUser;

    @Override
    public boolean register(User user) {
        ValidationUtil.validateNotNull(user, "User cannot be null");
        String validationErrors = ValidationUtil.getValidationErrors(user);
        if (validationErrors != null) {
            throw new IllegalArgumentException(validationErrors);
        }

        if (usersByEmail.containsKey(user.getEmail())) {
            return false;
        }

        // Hash the password before storing
        String hashedPassword = SecurityUtil.hashPassword(user.getPasswordHash());
        user.setPasswordHash(hashedPassword);

        usersByEmail.put(user.getEmail(), user);
        return true;
    }

    @Override
    public Optional<User> login(String email, String password) {
        ValidationUtil.validateNotNull(email, "Email cannot be null");
        ValidationUtil.validateNotNull(password, "Password cannot be null");

        User user = usersByEmail.get(email);
        if (user != null && SecurityUtil.verifyPassword(password, user.getPasswordHash())) {
            currentUser = user;
            return Optional.of(user);
        }
        return Optional.empty();
    }

    @Override
    public void logout() {
        currentUser = null;
    }

    @Override
    public Optional<User> getCurrentUser() {
        return Optional.ofNullable(currentUser);
    }

    @Override
    public boolean changePassword(String oldPassword, String newPassword) {
        if (currentUser == null) {
            return false;
        }

        if (!SecurityUtil.verifyPassword(oldPassword, currentUser.getPasswordHash())) {
            return false;
        }

        String hashedNewPassword = SecurityUtil.hashPassword(newPassword);
        currentUser.setPasswordHash(hashedNewPassword);
        usersByEmail.put(currentUser.getEmail(), currentUser);
        return true;
    }

    @Override
    public boolean resetPassword(String email) {
        // This would typically send a reset email
        // For now, just return false as it's not implemented
        return false;
    }

    @Override
    public boolean isLoggedIn() {
        return currentUser != null;
    }
}