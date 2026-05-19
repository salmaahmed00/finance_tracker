package com.financeapp.services;

import com.financeapp.dao.UserDAO;
import com.financeapp.dao.SessionDAO;
import com.financeapp.models.User;
import at.favre.lib.crypto.bcrypt.BCrypt;

import java.util.Optional;

public class UserService {
    private final UserDAO userDAO;
    private final SessionDAO sessionDAO;

    public UserService() {
        this.userDAO = new UserDAO();
        this.sessionDAO = new SessionDAO();
    }

    public boolean register(String username, String email, String password) {
        if (username == null || email == null || password == null ||
                username.trim().isEmpty() || email.trim().isEmpty() || password.trim().isEmpty()) {
            return false;
        }

        // Check if username already exists
        if (userDAO.findByUsername(username).isPresent()) {
            return false;
        }

        // Hash password
        String passwordHash = BCrypt.withDefaults().hashToString(12, password.toCharArray());

        // Create user
        User user = new User(username, passwordHash, email);
        return userDAO.createUser(user);
    }

    public Optional<String> login(String username, String password) {
        if (username == null || password == null ||
                username.trim().isEmpty() || password.trim().isEmpty()) {
            return Optional.empty();
        }

        // Find user
        Optional<User> userOpt = userDAO.findByUsername(username);
        if (userOpt.isEmpty()) {
            return Optional.empty();
        }

        User user = userOpt.get();

        // Verify password
        BCrypt.Result result = BCrypt.verifyer().verify(password.toCharArray(), user.getPasswordHash());
        if (!result.verified) {
            return Optional.empty();
        }

        // Create session
        String sessionToken = sessionDAO.createSession(user.getId());
        return Optional.ofNullable(sessionToken);
    }

    public boolean logout(String sessionToken) {
        if (sessionToken == null || sessionToken.trim().isEmpty()) {
            return false;
        }
        return sessionDAO.invalidateSession(sessionToken);
    }

    public Optional<User> getCurrentUser(String sessionToken) {
        if (sessionToken == null || sessionToken.trim().isEmpty()) {
            return Optional.empty();
        }

        Optional<Long> userIdOpt = sessionDAO.getUserIdFromSession(sessionToken);
        if (userIdOpt.isEmpty()) {
            return Optional.empty();
        }

        // Find user by ID
        return userDAO.findById(userIdOpt.get());
    }

    public boolean updatePassword(String username, String oldPassword, String newPassword) {
        if (username == null || oldPassword == null || newPassword == null ||
                username.trim().isEmpty() || oldPassword.trim().isEmpty() || newPassword.trim().isEmpty()) {
            return false;
        }

        Optional<User> userOpt = userDAO.findByUsername(username);
        if (userOpt.isEmpty()) {
            return false;
        }

        User user = userOpt.get();

        // Verify old password
        BCrypt.Result result = BCrypt.verifyer().verify(oldPassword.toCharArray(), user.getPasswordHash());
        if (!result.verified) {
            return false;
        }

        // Hash new password
        String newPasswordHash = BCrypt.withDefaults().hashToString(12, newPassword.toCharArray());
        user.setPasswordHash(newPasswordHash);

        return userDAO.updateUser(user);
    }

    public Optional<User> findById(Long id) {
        return userDAO.findById(id);
    }
}