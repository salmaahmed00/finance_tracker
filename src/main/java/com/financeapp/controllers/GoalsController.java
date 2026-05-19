package com.financeapp.controllers;

import com.financeapp.App;
import com.financeapp.dao.GoalDAO;
import com.financeapp.models.Goal;
import com.financeapp.services.GoalService;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class GoalsController {
    @FXML
    private FlowPane activeGoalsContainer;
    @FXML
    private FlowPane completedGoalsContainer;
    @FXML
    private Text totalSavingsText;
    @FXML
    private Text closestGoalText;
    @FXML
    private ProgressBar closestGoalProgress;
    @FXML
    private Text progressText;
    @FXML
    private Button addGoalButton;
    @FXML
    private Button suggestGoalButton;
    @FXML
    private Button homeButton;
    @FXML
    private Button transactionsButton;
    @FXML
    private Button budgetsButton;
    @FXML
    private Button goalsButton;
    @FXML
    private Button settingsButton;
    @FXML
    private Button logoutButton;

    private final GoalDAO goalDAO;
    private final String username;

    public GoalsController() {
        this.goalDAO = new GoalDAO();
        this.username = "User1"; // Default user for demo
    }

    @FXML
    public void initialize() {
        // Register with the GoalService to receive updates when goals change
        GoalService.addUpdateListener(this::loadGoals);

        // Initial load of goals
        loadGoals();
        setupNavigation();
    }

    private void loadGoals() {
        // Get all goals from the GoalService instead of directly from GoalDAO
        List<Goal> goals = GoalService.getAllGoals();

        // Clear containers
        activeGoalsContainer.getChildren().clear();
        completedGoalsContainer.getChildren().clear();

        // Calculate total savings
        BigDecimal totalSavings = BigDecimal.ZERO;

        // Track closest goal to completion
        Goal closestGoal = null;
        double highestProgress = 0;

        // Count active goals
        int activeCount = 0;

        // Process each goal
        for (Goal goal : goals) {
            // Add to total savings
            totalSavings = totalSavings.add(goal.getCurrentAmount());

            // Create goal card
            VBox goalCard = createGoalCard(goal);

            if (goal.isCompleted()) {
                // Add to completed goals
                completedGoalsContainer.getChildren().add(goalCard);
            } else {
                // Add to active goals
                activeGoalsContainer.getChildren().add(goalCard);
                activeCount++;

                // Check if this is the closest to completion
                double progress = goal.getProgressPercentage();
                if (progress > highestProgress) {
                    highestProgress = progress;
                    closestGoal = goal;
                }
            }
        }

        // Update total savings
        totalSavingsText.setText("$" + totalSavings.toString());

        // Update closest goal
        if (closestGoal != null) {
            closestGoalText.setText(closestGoal.getName() + " (" +
                    String.format("%.1f%%", closestGoal.getProgressPercentage()) + ")");
            closestGoalProgress.setProgress(closestGoal.getProgressPercentage() / 100.0);
        } else {
            closestGoalText.setText("No active goals");
            closestGoalProgress.setProgress(0);
        }

        // Update progress text
        if (activeCount == 0) {
            progressText.setText("You have no active goals. Create one!");
        } else if (activeCount == 1) {
            progressText.setText("You have 1 active goal");
        } else {
            progressText.setText("You have " + activeCount + " active goals");
        }
    }

    private VBox createGoalCard(Goal goal) {
        VBox card = new VBox();
        card.getStyleClass().add("goal-card");
        card.setPrefWidth(220);
        card.setSpacing(10);

        Label nameLabel = new Label(goal.getName());
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");

        Text descriptionText = new Text(goal.getDescription());
        descriptionText.setWrappingWidth(200);

        Text amountText = new Text(String.format("$%s / $%s",
                goal.getCurrentAmount(), goal.getTargetAmount()));

        ProgressBar progressBar = new ProgressBar(goal.getProgressPercentage() / 100.0);
        progressBar.setMaxWidth(Double.MAX_VALUE);

        Text progressText = new Text(String.format("%.1f%%", goal.getProgressPercentage()));

        // Calculate days remaining or days since completion
        LocalDate now = LocalDate.now();
        String timeText;

        if (goal.isCompleted()) {
            long daysSince = ChronoUnit.DAYS.between(goal.getTargetDate(), now);
            timeText = "Completed " + (daysSince <= 0 ? "today" : daysSince + " days ago");
        } else {
            long daysRemaining = ChronoUnit.DAYS.between(now, goal.getTargetDate());
            timeText = daysRemaining + " days remaining";
        }

        Text dateText = new Text(timeText);

        // Add all components to card
        card.getChildren().addAll(nameLabel, descriptionText, amountText, progressBar, progressText, dateText);

        return card;
    }

    private void setupNavigation() {
        homeButton.setOnAction(event -> navigateTo("dashboard"));
        transactionsButton.setOnAction(event -> navigateTo("transactions"));
        budgetsButton.setOnAction(event -> navigateTo("budgets"));
        goalsButton.setOnAction(event -> {
            // Already on goals - do nothing
        });
        settingsButton.setOnAction(event -> navigateTo("dashboard")); // Redirect to dashboard instead of settings
        logoutButton.setOnAction(event -> handleLogout());

        addGoalButton.setOnAction(event -> navigateTo("addGoal"));
        suggestGoalButton.setOnAction(event -> suggestGoal());
    }

    private void handleLogout() {
        try {
            App.clearSession();
            App.setRoot("login");
        } catch (IOException e) {
            System.err.println("Error logging out: " + e.getMessage());
        }
    }

    private void suggestGoal() {
        // In a real app, this would analyze spending patterns and suggest goals
        // For demo, just show a simple suggestion

        // Find the goal with the highest progress that's not complete
        List<Goal> goals = goalDAO.getMockGoals(username);

        Optional<Goal> highestProgressGoal = goals.stream()
                .filter(g -> !g.isCompleted())
                .max(Comparator.comparing(Goal::getProgressPercentage));

        if (highestProgressGoal.isPresent()) {
            Goal goal = highestProgressGoal.get();
            BigDecimal remaining = goal.getTargetAmount().subtract(goal.getCurrentAmount());

            // Show suggestion
            showAlert("Goal Suggestion",
                    "You're making great progress on your \"" + goal.getName() + "\" goal!\n\n" +
                            "You're " + String.format("%.1f%%", goal.getProgressPercentage()) + " of the way there.\n" +
                            "Just $" + remaining + " more to reach your target.");
        } else {
            // No active goals, suggest creating one
            showAlert("Goal Suggestion",
                    "Based on your spending, you might want to create a savings goal.\n\n" +
                            "Try setting aside a small amount each month for a future purchase or emergency fund.");
        }
    }

    private void showAlert(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void navigateTo(String fxml) {
        try {
            App.setRoot(fxml);
        } catch (IOException e) {
            System.err.println("Error navigating to " + fxml + ": " + e.getMessage());
        }
    }
}