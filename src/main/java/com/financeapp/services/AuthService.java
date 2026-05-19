package com.financeapp.services;

import com.financeapp.models.User;
import java.util.Optional;

public interface AuthService {
    boolean register(User user);

    Optional<User> login(String email, String password);

    void logout();

    Optional<User> getCurrentUser();

    boolean changePassword(String oldPassword, String newPassword);

    boolean resetPassword(String email);

    boolean isLoggedIn();
}