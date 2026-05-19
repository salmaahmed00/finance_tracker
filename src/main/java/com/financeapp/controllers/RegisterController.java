package com.financeapp.controllers;

import com.financeapp.App;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;

import java.io.IOException;
import java.util.regex.Pattern;

import com.financeapp.models.User;
import com.financeapp.utils.SecurityUtil;
import com.financeapp.dao.UserDAO;

import java.sql.SQLException;

public class RegisterController {
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    @FXML
    private TextField usernameField;
    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private Label usernameError;
    @FXML
    private Label emailError;
    @FXML
    private Label passwordError;
    @FXML
    private Label confirmPasswordError;
    @FXML
    private Label generalError;
    @FXML
    private Button registerButton;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    public void initialize() {
        // Clear any error messages
        clearErrors();

        // Add field validation as user types using runnable references
        usernameField.textProperty().addListener((observable, oldValue, newValue) -> validateUsername());
        emailField.textProperty().addListener((observable, oldValue, newValue) -> validateEmail());
        passwordField.textProperty().addListener((observable, oldValue, newValue) -> {
            validatePassword();
            validateConfirmPassword();
        });
        confirmPasswordField.textProperty().addListener((observable, oldValue, newValue) -> validateConfirmPassword());

        // Add enter key handlers using method references
        usernameField.setOnAction(event -> emailField.requestFocus());
        emailField.setOnAction(event -> passwordField.requestFocus());
        passwordField.setOnAction(event -> confirmPasswordField.requestFocus());
        confirmPasswordField.setOnAction(event -> handleRegister());
    }

    @FXML
    private void handleRegister() {
        clearErrors();

        // Disable register button to prevent multiple clicks
        registerButton.setDisable(true);

        if (!validateInputs()) {
            registerButton.setDisable(false);
            return;
        }

        // Show a "registering" message
        showGeneralMessage("Creating your account...", false);

        // Use a background thread for registration to keep UI responsive
        new Thread(() -> {
            try {
                String username = usernameField.getText().trim();
                String email = emailField.getText().trim();
                String password = passwordField.getText();

                boolean registrationSuccess = userDAO
                        .createUser(new User(username, SecurityUtil.hashPassword(password), email));

                // Update UI on JavaFX thread
                Platform.runLater(() -> {
                    if (registrationSuccess) {
                        showGeneralMessage("Registration successful! Redirecting to login...", false);

                        // Add a small delay before redirecting to login
                        new Thread(() -> {
                            try {
                                Thread.sleep(1500);
                                Platform.runLater(() -> {
                                    try {
                                        App.setRoot("login");
                                    } catch (IOException e) {
                                        e.printStackTrace();
                                        Platform.runLater(() -> showGeneralError("Error navigating to login page"));
                                    }
                                });
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                        }).start();
                    } else {
                        showGeneralError("Username or email already exists.");
                        registerButton.setDisable(false);
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();

                // Update UI on JavaFX thread
                Platform.runLater(() -> {
                    showGeneralError("An unexpected error occurred during registration. Please try again.");
                    registerButton.setDisable(false);
                });
            }
        }).start();
    }

    @FXML
    private void switchToLogin() {
        try {
            App.setRoot("login");
        } catch (IOException e) {
            showGeneralError("Could not load login page");
            e.printStackTrace();
        }
    }

    private boolean validateUsername() {
        String username = usernameField.getText().trim();

        if (username.isEmpty()) {
            showError(usernameError, "Username is required");
            return false;
        } else if (username.length() < 3) {
            showError(usernameError, "Username must be at least 3 characters");
            return false;
        } else if (username.length() > 50) {
            showError(usernameError, "Username must be less than 50 characters");
            return false;
        } else {
            hideError(usernameError);
            return true;
        }
    }

    private boolean validateEmail() {
        String email = emailField.getText().trim();

        if (email.isEmpty()) {
            showError(emailError, "Email is required");
            return false;
        } else if (!EMAIL_PATTERN.matcher(email).matches()) {
            showError(emailError, "Invalid email format");
            return false;
        } else {
            hideError(emailError);
            return true;
        }
    }

    private boolean validatePassword() {
        String password = passwordField.getText();

        if (password.isEmpty()) {
            showError(passwordError, "Password is required");
            return false;
        } else if (password.length() < 8) {
            showError(passwordError, "Password must be at least 8 characters");
            return false;
        } else {
            hideError(passwordError);
            return true;
        }
    }

    private boolean validateConfirmPassword() {
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (confirmPassword.isEmpty()) {
            showError(confirmPasswordError, "Please confirm your password");
            return false;
        } else if (!confirmPassword.equals(password)) {
            showError(confirmPasswordError, "Passwords do not match");
            return false;
        } else {
            hideError(confirmPasswordError);
            return true;
        }
    }

    private boolean validateInputs() {
        boolean isUsernameValid = validateUsername();
        boolean isEmailValid = validateEmail();
        boolean isPasswordValid = validatePassword();
        boolean isConfirmPasswordValid = validateConfirmPassword();

        return isUsernameValid && isEmailValid && isPasswordValid && isConfirmPasswordValid;
    }

    private void showError(Label errorLabel, String message) {
        errorLabel.setText(message);
        errorLabel.setTextFill(Color.RED);
        errorLabel.setManaged(true);
        errorLabel.setVisible(true);
    }

    private void showGeneralError(String message) {
        generalError.setText(message);
        generalError.setTextFill(Color.RED);
        generalError.setManaged(true);
        generalError.setVisible(true);
    }

    private void showGeneralMessage(String message, boolean isError) {
        generalError.setText(message);
        generalError.setTextFill(isError ? Color.RED : Color.BLACK);
        generalError.setManaged(true);
        generalError.setVisible(true);
    }

    private void hideError(Label errorLabel) {
        errorLabel.setText("");
        errorLabel.setManaged(false);
        errorLabel.setVisible(false);
    }

    private void clearErrors() {
        hideError(usernameError);
        hideError(emailError);
        hideError(passwordError);
        hideError(confirmPasswordError);
        hideError(generalError);
    }
}