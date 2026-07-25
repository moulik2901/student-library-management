package com.example.library;

import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseInitializationTest {

    @Test
    public void initializeDatabase() {
        String url = "jdbc:postgresql://localhost:5433/postgres";
        String user = "postgres";
        String password = "moulik@3434";

        try {
            // Register PostgreSQL Driver
            Class.forName("org.postgresql.Driver");
            
            try (Connection conn = DriverManager.getConnection(url, user, password);
                 Statement stmt = conn.createStatement()) {
                
                // Check if library_db exists
                ResultSet rs = stmt.executeQuery("SELECT 1 FROM pg_database WHERE datname = 'library_db'");
                if (!rs.next()) {
                    System.out.println("Creating database library_db...");
                    stmt.executeUpdate("CREATE DATABASE library_db");
                    System.out.println("Database library_db created successfully!");
                } else {
                    System.out.println("Database library_db already exists.");
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to initialize database: " + e.getMessage());
        }
    }
}
