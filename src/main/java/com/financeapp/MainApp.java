package com.financeapp;

/**
 * Main application launcher class that delegates to the App class.
 * This class exists to maintain compatibility with the specified execution command.
 */
public class MainApp {
    public static void main(String[] args) {
        App.main(args);
    }
}
