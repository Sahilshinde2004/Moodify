package com.moodify.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/moodify";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        String url = System.getenv("MOODIFY_DB_URL");
        if (url == null || url.isBlank()) {
            url = DEFAULT_URL;
        }

        String username = requiredEnvironmentVariable("MOODIFY_DB_USER");
        if (username.isBlank()) {
            throw new IllegalStateException("Environment variable MOODIFY_DB_USER must not be blank.");
        }
        String password = requiredEnvironmentVariable("MOODIFY_DB_PASSWORD");

        return DriverManager.getConnection(url, username, password);
    }

    private static String requiredEnvironmentVariable(String name) {
        String value = System.getenv(name);
        if (value == null) {
            throw new IllegalStateException("Set environment variable " + name + " before connecting to MySQL.");
        }
        return value;
    }
}
