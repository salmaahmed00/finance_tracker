package com.financeapp.models;

import com.financeapp.enums.TransactionType;
import javafx.scene.paint.Color;

public class Category {
    private Long id;
    private Long userId;
    private String name;
    private String color;
    private String icon;
    private TransactionType type;
    private boolean isDefault;
    private boolean isActive;

    public Category() {
        this.isActive = true;
        this.isDefault = false;
    }

    public Category(String name, String color, String icon, TransactionType type) {
        this();
        this.name = name;
        this.color = color;
        this.icon = icon;
        this.type = type;
    }

    public String getColorAsHex() {
        return color;
    }

    public Color getColorAsJavaFX() {
        return Color.web(color);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public boolean isDefault() {
        return isDefault;
    }

    public void setDefault(boolean isDefault) {
        this.isDefault = isDefault;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    @Override
    public String toString() {
        return "Category{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", color='" + color + '\'' +
                ", icon='" + icon + '\'' +
                ", type=" + type +
                ", isDefault=" + isDefault +
                ", isActive=" + isActive +
                '}';
    }
}