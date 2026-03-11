package com.chatapp.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utility class for Database connection.
 */
public class DBUtil {
    // Database credentials - User should update these
    private static final String URL = "jdbc:postgresql://localhost:5432/chatapp_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "password"; // Update with actual password if needed

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
