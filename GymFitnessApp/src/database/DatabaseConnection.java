package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DatabaseConnection.java
 * Singleton class to manage a single JDBC connection to MySQL.
 *
 * Usage:
 *   Connection conn = DatabaseConnection.getInstance().getConnection();
 *
 * Author : Aayush Chaudhary | Student ID: 2602412455
 * Course : CIS096-1 — Principles of Programming and Data Structures
 * Project: Gym Fitness App System
 */
public class DatabaseConnection {

    // ── Database configuration ──────────────────────────────────────────────
    private static final String HOST     = "localhost";
    private static final String PORT     = "3306";
    private static final String DATABASE = "gym_fitness_db";
    private static final String USERNAME = "root";         // Change if needed
    private static final String PASSWORD = "1234";             // Change to your MySQL password

    private static final String URL =
        "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
        + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";

    // ── Singleton instance ───────────────────────────────────────────────────
    private static DatabaseConnection instance = null;
    private Connection connection = null;

    // Private constructor – loads the JDBC driver and opens the connection
    private DatabaseConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            this.connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            System.out.println("[DB] Connected to MySQL database: " + DATABASE);
        } catch (ClassNotFoundException e) {
            System.err.println("[DB ERROR] MySQL JDBC Driver not found. Add mysql-connector-j.jar to build path.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Cannot connect to MySQL. Check host, port, username and password.");
            e.printStackTrace();
        }
    }

    /**
     * Returns the singleton instance of DatabaseConnection.
     * Creates it on the first call.
     */
    public static DatabaseConnection getInstance() {
        if (instance == null || instance.connection == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * Returns the active JDBC Connection.
     * Re-opens the connection if it was closed.
     */
    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                System.out.println("[DB] Re-connecting to MySQL...");
                instance = new DatabaseConnection();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return connection;
    }

    /**
     * Closes the connection when the app shuts down.
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Connection closed.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
