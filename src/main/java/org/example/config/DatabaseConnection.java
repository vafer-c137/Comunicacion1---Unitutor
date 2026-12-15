package org.example.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // Defaults can be overridden with -Dunitutor.db.url=... or the UNITUTOR_DB_URL environment variable (same for user/password).
    private static final String URL = setting("unitutor.db.url", "UNITUTOR_DB_URL", "jdbc:mysql://127.0.0.1:3306/Unitutor");
    private static final String USER = setting("unitutor.db.user", "UNITUTOR_DB_USER", "root");
    private static final String PASSWORD = setting("unitutor.db.password", "UNITUTOR_DB_PASSWORD", "jaja1515");

    static {
        DriverManager.setLoginTimeout(5);
    }

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static boolean isAvailable() {
        try (Connection conn = connect()) {
            return conn.isValid(3);
        } catch (SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
            return false;
        }
    }

    private static String setting(String property, String envVar, String defaultValue) {
        String value = System.getProperty(property);
        if (value == null || value.isBlank()) {
            value = System.getenv(envVar);
        }
        return (value == null || value.isBlank()) ? defaultValue : value;
    }
}
