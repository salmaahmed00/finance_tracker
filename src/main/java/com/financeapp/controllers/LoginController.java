package com.financeapp.controllers;

import com.financeapp.App;
import com.financeapp.services.UserService;
import com.financeapp.dao.SessionDAO;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;

import java.io.IOException;
import java.util.Optional;

import com.financeapp.models.User;

public class LoginController {
    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private Button loginButton;

    private final UserService userService = new UserService();
    private final SessionDAO sessionDAO = new SessionDAO();

    @FXML
    public void initialize() {
        // Check for existing session
        Long existingUserId = sessionDAO.getUserIdFromSession(App.getCurrentSessionToken()).orElse(null);
        String existingUser = existingUserId != null
                ? userService.findById(existingUserId).map(User::getUsername).orElse(null)
                : null;
        if (existingUser != null && !existingUser.isEmpty()) {
            // Pre-fill the username field if there's an existing session
            usernameField.setText(existingUser);
            passwordField.requestFocus();
        }

        // Clear any error messages
        hideError();

        // Add enter key event handlers
        usernameField.setOnAction(_event -> passwordField.requestFocus());
        passwordField.setOnAction(_event -> handleLogin());
    }

    @FXML
    private void handleLogin() {
        // Clear any previous error messages
        hideError();

        // Disable login button to prevent multiple clicks
        loginButton.setDisable(true);

        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please fill in all fields");
            loginButton.setDisable(false);
            return;
        }

        // Show a "logging in" message
        showMessage("Logging in...", false);

        // Use a background thread for login to keep UI responsive
        new Thread(() -> {
            try {
                System.out.println("Attempting login for user: " + username);

                // Attempt login
                Optional<String> sessionTokenOpt = userService.login(username, password);

                // Update UI on JavaFX thread
                Platform.runLater(() -> {
                    if (sessionTokenOpt.isPresent()) {
                        try {
                            System.out.println("Login successful for user: " + username);
                            // Navigate to dashboard
                            App.setRoot("dashboard", sessionTokenOpt.get());
                        } catch (IOException e) {
                            System.err.println("Error navigating to dashboard: " + e.getMessage());
                            showError("Error loading dashboard. Please try again.");
                            e.printStackTrace();
                        }
                    } else {
                        System.out.println("Login failed for user: " + username);
                        showError("Invalid username or password");
                        // Clear password field but keep username for retry
                        passwordField.clear();
                        passwordField.requestFocus();
                    }
                    loginButton.setDisable(false);
                });
            } catch (Exception e) {
                System.err.println("Error during login: " + e.getMessage());
                e.printStackTrace();

                // Update UI on JavaFX thread
                Platform.runLater(() -> {
                    showError("An error occurred during login. Please try again.");
                    loginButton.setDisable(false);
                });
            }
        }).start();
    }

    @FXML
    private void switchToRegister() {
        try {
            App.setRoot("register");
        } catch (IOException e) {
            showError("Could not load register page");
            e.printStackTrace();
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setTextFill(Color.RED);
        errorLabel.setManaged(true);
        errorLabel.setVisible(true);
    }

    private void showMessage(String message, boolean isError) {
        errorLabel.setText(message);
        errorLabel.setTextFill(isError ? Color.RED : Color.BLACK);
        errorLabel.setManaged(true);
        errorLabel.setVisible(true);
    }

    private void hideError() {
        errorLabel.setText("");
        errorLabel.setManaged(false);
        errorLabel.setVisible(false);
    }

    // Add findById method to UserService
    public Optional<User> findById(Long id) {
        return userService.findById(id);
    }
}