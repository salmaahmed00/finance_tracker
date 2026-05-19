package com.financeapp.controllers;

import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import com.financeapp.models.Transaction;
import com.financeapp.enums.CategoryType;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InsightsController {

    @FXML
    private LineChart<String, Number> expenseGrowthChart;
    @FXML
    private PieChart categoryBreakdownChart;

    public void updateInsights(List<Transaction> transactions) {
        updateExpenseGrowthChart(transactions);
        updateCategoryBreakdownChart(transactions);
    }

    private void updateExpenseGrowthChart(List<Transaction> transactions) {
        Map<String, BigDecimal> monthlyExpenses = new HashMap<>();

        for (Transaction transaction : transactions) {
            if (transaction.getCategory().isExpenseCategory()) {
                String month = transaction.getDate().getMonth().toString();
                monthlyExpenses.put(month,
                        monthlyExpenses.getOrDefault(month, BigDecimal.ZERO).add(transaction.getAmount()));
            }
        }

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Monthly Expenses");

        monthlyExpenses.forEach((month, amount) -> {
            series.getData().add(new XYChart.Data<>(month, amount));
        });

        expenseGrowthChart.getData().clear();
        expenseGrowthChart.getData().add(series);
    }

    private void updateCategoryBreakdownChart(List<Transaction> transactions) {
        Map<CategoryType, BigDecimal> categoryExpenses = new HashMap<>();

        for (Transaction transaction : transactions) {
            if (transaction.getCategory().isExpenseCategory()) {
                CategoryType category = transaction.getCategory();
                categoryExpenses.put(category,
                        categoryExpenses.getOrDefault(category, BigDecimal.ZERO).add(transaction.getAmount()));
            }
        }

        categoryBreakdownChart.getData().clear();
        categoryExpenses.forEach((category, amount) -> {
            PieChart.Data slice = new PieChart.Data(category.getDisplayName(), amount.doubleValue());
            categoryBreakdownChart.getData().add(slice);
        });
    }
}