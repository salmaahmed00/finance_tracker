package com.financeapp;

import com.financeapp.utils.DataInitializable;
import com.financeapp.utils.DatabaseConfig;
import com.financeapp.models.Transaction;
import com.financeapp.services.TransactionService;
import com.financeapp.services.TransactionServiceImpl;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

public class App extends Application {
    private static Scene scene;
    private static Stage primaryStage;
    private static String currentSessionToken;
    private static Connection connection;
    private static TransactionService transactionService;

    @Override
    public void start(Stage stage) throws IOException {
        try {
            primaryStage = stage;
            transactionService = new TransactionServiceImpl();

            // Load the initial FXML
            Parent root = loadFXML("login");
            scene = new Scene(root, 1200, 800);

            // Add CSS - always use /css/styles.css path
            String cssPath = "/css/styles.css";
            try {
                var cssResource = getClass().getResource(cssPath);
                if (cssResource != null) {
                    scene.getStylesheets().clear(); // Clear any existing stylesheets
                    scene.getStylesheets().add(cssResource.toExternalForm());
                    System.out.println("CSS loaded successfully from: " + cssPath);
                } else {
                    System.err.println("Error: CSS file not found at: " + cssPath);
                }
            } catch (Exception e) {
                System.err.println("Error loading CSS: " + e.getMessage());
                e.printStackTrace();
            }

            // Configure the stage
            stage.setTitle("Personal Finance Tracker");
            stage.setMinWidth(1024);
            stage.setMinHeight(768);
            stage.setScene(scene);

            // Handle window close event
            stage.setOnCloseRequest(_ -> {
                System.out.println("Application closing");
                closeDatabase();
            });

            // Show the stage
            stage.show();
        } catch (Exception e) {
            System.err.println("Error starting application: " + e.getMessage());
            e.printStackTrace();
            throw new IOException("Error starting application: " + e.getMessage(), e);
        }
    }

    // Get the transaction service
    public static TransactionService getTransactionService() {
        if (transactionService == null) {
            transactionService = new TransactionServiceImpl();
        }
        return transactionService;
    }

    public static void setRoot(String fxml) throws IOException {
        try {
            Parent root = loadFXML(fxml);
            if (scene != null) {
                scene.setRoot(root);
            } else {
                System.err.println("Scene is null, cannot set root: " + fxml);
            }
        } catch (Exception e) {
            System.err.println("Error setting root: " + fxml);
            e.printStackTrace();
            throw new IOException("Error setting root: " + e.getMessage(), e);
        }
    }

    public static void setRoot(String fxml, String sessionToken) throws IOException {
        try {
            currentSessionToken = sessionToken;
            FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/fxml/" + fxml + ".fxml"));
            if (fxmlLoader.getLocation() == null) {
                throw new IOException("Could not find FXML file: /fxml/" + fxml + ".fxml");
            }

            Parent root = fxmlLoader.load();
            if (scene != null) {
                scene.setRoot(root);
            } else {
                System.err.println("Scene is null, cannot set root with session token: " + fxml);
            }

            Object controller = fxmlLoader.getController();
            if (controller instanceof DataInitializable) {
                try {
                    ((DataInitializable) controller).initData(sessionToken);
                } catch (Exception e) {
                    System.err.println("Error initializing data for controller: " + controller.getClass().getName());
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            System.err.println("Error setting root with session token: " + fxml);
            e.printStackTrace();
            throw new IOException("Error setting root with session token: " + e.getMessage(), e);
        }
    }

    private static Parent loadFXML(String fxml) throws IOException {
        try {
            String fxmlPath = "/fxml/" + fxml + ".fxml";
            FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxmlPath));
            if (fxmlLoader.getLocation() == null) {
                System.err.println("Could not find FXML file: " + fxmlPath);
                throw new IOException("Could not find FXML file: " + fxmlPath);
            }
            return fxmlLoader.load();
        } catch (Exception e) {
            System.err.println("Error loading FXML file: " + fxml + ".fxml");
            e.printStackTrace();
            throw new IOException("Error loading FXML file: " + e.getMessage(), e);
        }
    }

    private static void closeDatabase() {
        try {
            if (connection == null) {
                connection = DatabaseConfig.getConnection();
            }
            if (connection != null) {
                DatabaseConfig.closeConnection(connection);
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static String getCurrentSessionToken() {
        return currentSessionToken;
    }

    public static void clearSession() {
        currentSessionToken = null;
    }

    public static void main(String[] args) {
        launch();
    }
}