package com.financeapp.services;

import com.financeapp.models.Goal;
import com.financeapp.dao.GoalDAO;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class GoalService {
    private static final ObservableList<Goal> allGoals = FXCollections.observableArrayList();
    private static final List<Runnable> updateListeners = new ArrayList<>();
    private static final GoalDAO goalDAO = new GoalDAO();

    // Initialize with mock data
    static {
        // Load initial mock goals
        allGoals.addAll(goalDAO.getMockGoals("User1"));
    }

    // Get all goals
    public static ObservableList<Goal> getAllGoals() {
        return allGoals;
    }

    // Add a new goal
    public static void addGoal(Goal goal) {
        // Add to the observable list
        allGoals.add(goal);

        // Notify listeners
        notifyUpdateListeners();
    }

    // Update an existing goal
    public static void updateGoal(Goal goal) {
        // Remove old goal with same ID
        allGoals.removeIf(g -> g.getId().equals(goal.getId()));

        // Add updated goal
        allGoals.add(goal);

        // Notify listeners
        notifyUpdateListeners();
    }

    // Delete a goal
    public static boolean deleteGoal(Long goalId) {
        boolean removed = allGoals.removeIf(goal -> goal.getId().equals(goalId));

        if (removed) {
            notifyUpdateListeners();
        }

        return removed;
    }

    // Register a listener to be notified of changes
    public static void addUpdateListener(Runnable listener) {
        updateListeners.add(listener);
    }

    // Notify all listeners of changes
    private static void notifyUpdateListeners() {
        for (Runnable listener : updateListeners) {
            listener.run();
        }
    }
}