package dao;

import database.DatabaseConnection;
import model.User;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * UserDAO.java — Data Access Object for the 'users' table.
 * Handles all CRUD operations for User objects via JDBC.
 *
 * Author : Aayush Chaudhary | Student ID: 2602412455
 * Course : CIS096-1
 */
public class UserDAO {

    private final Connection conn;

    public UserDAO() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    // ── Authentication ───────────────────────────────────────────────────────

    /**
     * Authenticates a user by email and password.
     * Password is hashed with SHA-256 before comparison.
     *
     * @param email    User's email address
     * @param password Plain-text password entered by user
     * @return User object if credentials match; null otherwise
     */
    public User login(String email, String password) {
        String hashedPassword = hashPassword(password);
        String sql = "SELECT * FROM users WHERE email = ? AND password = ? AND status = 'active'";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, hashedPassword);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return mapRowToUser(rs);
            }
        } catch (SQLException e) {
            System.err.println("[UserDAO] Login error: " + e.getMessage());
        }
        return null;   // Login failed
    }

    // ── Registration ─────────────────────────────────────────────────────────

    /**
     * Registers a new user in the database.
     *
     * @param user User object with firstName, lastName, email, password (plain), role
     * @return true if registration succeeded; false if email already exists
     */
    public boolean register(User user) {
        // Check if email already exists
        if (emailExists(user.getEmail())) return false;

        String sql = "INSERT INTO users (firstName, lastName, email, password, role, weight, height) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getFirstName());
            ps.setString(2, user.getLastName());
            ps.setString(3, user.getEmail());
            ps.setString(4, hashPassword(user.getPassword()));
            ps.setString(5, user.getRole());
            ps.setDouble(6, user.getWeight());
            ps.setDouble(7, user.getHeight());

            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.err.println("[UserDAO] Register error: " + e.getMessage());
            return false;
        }
    }

    // ── Read Operations ───────────────────────────────────────────────────────

    /**
     * Retrieves all users from the database (Admin use).
     */
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY dateJoined DESC";

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                users.add(mapRowToUser(rs));
            }
        } catch (SQLException e) {
            System.err.println("[UserDAO] getAllUsers error: " + e.getMessage());
        }
        return users;
    }

    /**
     * Retrieves all users with a specific role.
     */
    public List<User> getUsersByRole(String role) {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = ? AND status = 'active'";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, role);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) users.add(mapRowToUser(rs));
        } catch (SQLException e) {
            System.err.println("[UserDAO] getUsersByRole error: " + e.getMessage());
        }
        return users;
    }

    /**
     * Gets a single user by their ID.
     */
    public User getUserByID(int userID) {
        String sql = "SELECT * FROM users WHERE userID = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userID);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRowToUser(rs);
        } catch (SQLException e) {
            System.err.println("[UserDAO] getUserByID error: " + e.getMessage());
        }
        return null;
    }

    // ── Update Operations ─────────────────────────────────────────────────────

    /**
     * Updates a user's weight and height (for BMI calculation).
     */
    public boolean updateBodyStats(int userID, double weight, double height) {
        String sql = "UPDATE users SET weight = ?, height = ? WHERE userID = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, weight);
            ps.setDouble(2, height);
            ps.setInt(3, userID);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[UserDAO] updateBodyStats error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Deactivates a user account (Admin use) — soft delete.
     */
    public boolean deactivateUser(int userID) {
        String sql = "UPDATE users SET status = 'inactive' WHERE userID = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userID);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[UserDAO] deactivateUser error: " + e.getMessage());
            return false;
        }
    }

    // ── Helper Methods ────────────────────────────────────────────────────────

    /** Checks if an email address already exists in the database. */
    private boolean emailExists(String email) {
        String sql = "SELECT userID FROM users WHERE email = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Maps a ResultSet row to a User object.
     * Called after every SELECT query.
     */
    private User mapRowToUser(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserID(rs.getInt("userID"));
        u.setFirstName(rs.getString("firstName"));
        u.setLastName(rs.getString("lastName"));
        u.setEmail(rs.getString("email"));
        u.setPassword(rs.getString("password"));
        u.setRole(rs.getString("role"));
        u.setWeight(rs.getDouble("weight"));
        u.setHeight(rs.getDouble("height"));
        u.setDateJoined(rs.getString("dateJoined"));
        u.setStatus(rs.getString("status"));
        return u;
    }

    /**
     * Hashes a plain-text password using SHA-256.
     * Must match the MySQL SHA2(password, 256) used in seed data.
     */
    public static String hashPassword(String plainText) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(plainText.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}
