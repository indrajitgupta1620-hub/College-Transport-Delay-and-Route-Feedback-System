package com.college.transport.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Manages MySQL JDBC connections using db.properties with optional environment variable overrides.
 */
public final class DBConnection {
    private static final String URL;
    private static final String USER;
    private static final String PASSWORD;

    static {
        Properties props = new Properties();
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException ignored) {
        }

        URL = firstNonEmpty(System.getenv("DB_URL"), props.getProperty("db.url"),
                "jdbc:mysql://localhost:3306/college_bus_analytics?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
        USER = firstNonEmpty(System.getenv("DB_USER"), props.getProperty("db.user"), "root");
        PASSWORD = System.getenv("DB_PASSWORD") != null
                ? System.getenv("DB_PASSWORD")
                : props.getProperty("db.password", "");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("MySQL JDBC Driver (com.mysql.cj.jdbc.Driver) not found in classpath.", e);
        }
    }

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static String firstNonEmpty(String a, String b, String fallback) {
        if (a != null && !a.isBlank()) {
            return a;
        }
        if (b != null && !b.isBlank()) {
            return b;
        }
        return fallback;
    }
}
