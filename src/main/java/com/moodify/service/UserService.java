package com.moodify.service;

import com.moodify.dao.UserDAO;
import com.moodify.model.User;

public final class UserService {
    private final UserDAO userDAO = new UserDAO();

    public String register(String username, String email, String password) {
        if (username == null || username.isBlank()
                || email == null || email.isBlank()
                || password == null || password.isBlank()) {
            return "All fields are required.";
        }
        if (!email.contains("@") || !email.contains(".")) {
            return "Invalid email address.";
        }
        if (password.length() < 6) {
            return "Password must contain at least 6 characters.";
        }

        User user = new User(username, email, password);
        return userDAO.registerUser(user)
                ? "Registration successful!"
                : "Registration failed. Check the database configuration and users table.";
    }
}
