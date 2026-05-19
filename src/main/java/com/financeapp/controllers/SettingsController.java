package com.financeapp.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.CheckBox;
import javafx.event.ActionEvent;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

public class SettingsController {

    @FXML
    private Button changePasswordButton, logoutButton;
    @FXML
    private TextField usernameField;
    @FXML
    private CheckBox darkModeToggle;

    @FXML
    private void handleChangePassword(ActionEvent event) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Change Password");
        alert.setHeaderText(null);
        alert.setContentText("Password changed successfully!");
        alert.showAndWait();
    }

    @FXML
    private void handleNavigation(ActionEvent event) {
        Button source = (Button) event.getSource();
        String buttonId = source.getId();
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Navigation");
        switch (buttonId) {
            case "logoutButton":
                alert.setHeaderText("Logout");
                alert.setContentText("Logging out...");
                break;
            default:
                alert.setHeaderText("Unknown");
                alert.setContentText("Unknown navigation action.");
                break;
        }
        alert.showAndWait();
    }
}