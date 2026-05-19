package com.financeapp.services;

import com.financeapp.models.User;
import com.financeapp.services.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {
    private AuthService authService;
    private User testUser;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl();
        testUser = new User("testuser", "test@example.com", "password123");
    }

    @Test
    void registerSuccess() {
        assertTrue(authService.register(testUser));
    }

    @Test
    void registerDuplicateEmail() {
        assertTrue(authService.register(testUser));
        User duplicateUser = new User("another", "test@example.com", "different123");
        assertFalse(authService.register(duplicateUser));
    }

    @Test
    void loginSuccess() {
        authService.register(testUser);
        Optional<User> loggedInUser = authService.login("test@example.com", "password123");
        assertTrue(loggedInUser.isPresent());
        assertEquals("testuser", loggedInUser.get().getUsername());
    }

    @Test
    void loginFailure() {
        authService.register(testUser);
        Optional<User> loggedInUser = authService.login("test@example.com", "wrongpassword");
        assertTrue(loggedInUser.isEmpty());
    }

    @Test
    void getCurrentUserAfterLogin() {
        authService.register(testUser);
        authService.login("test@example.com", "password123");
        Optional<User> currentUser = authService.getCurrentUser();
        assertTrue(currentUser.isPresent());
        assertEquals("testuser", currentUser.get().getUsername());
    }

    @Test
    void logoutClearsCurrentUser() {
        authService.register(testUser);
        authService.login("test@example.com", "password123");
        authService.logout();
        assertTrue(authService.getCurrentUser().isEmpty());
    }

    @Test
    void changePasswordSuccess() {
        authService.register(testUser);
        authService.login("test@example.com", "password123");
        assertTrue(authService.changePassword("password123", "newpassword123"));

        // Verify old password no longer works
        authService.logout();
        assertTrue(authService.login("test@example.com", "password123").isEmpty());

        // Verify new password works
        assertTrue(authService.login("test@example.com", "newpassword123").isPresent());
    }

    @Test
    void changePasswordFailureWrongOldPassword() {
        authService.register(testUser);
        authService.login("test@example.com", "password123");
        assertFalse(authService.changePassword("wrongpassword", "newpassword123"));
    }

    @Test
    void registerNullUser() {
        assertThrows(IllegalArgumentException.class, () -> authService.register(null));
    }

    @Test
    void loginNullCredentials() {
        assertThrows(IllegalArgumentException.class, () -> authService.login(null, "password"));
        assertThrows(IllegalArgumentException.class, () -> authService.login("email", null));
    }
}