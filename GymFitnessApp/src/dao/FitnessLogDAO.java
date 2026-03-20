package dao;

import database.DatabaseConnection;
import model.FitnessLog;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * FitnessLogDAO.java — CRUD operations for the fitness_logs table.
 *
 * Author : Aayush Chaudhary | Student ID: 2602412455
 */
public class FitnessLogDAO {

    private final Connection conn;

    public FitnessLogDAO() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Inserts a new fitness log entry.
     *
     * @param log FitnessLog object with all session details
     * @return true if insert succeeded
     */
    public boolean insertLog(FitnessLog log) {
        String sql = "INSERT INTO fitness_logs "
                   + "(memberID, exerciseID, sessionDate, setsCompleted, repsCompleted, "
                   + " weightKg, caloriesBurned, notes) "
                   + "VALUES (?, ?, CURDATE(), ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, log.getMemberID());
            ps.setInt(2, log.getExerciseID());
            ps.setInt(3, log.getSetsCompleted());
            ps.setInt(4, log.getRepsCompleted());
            ps.setDouble(5, log.getWeightKg());
            ps.setInt(6, log.getCaloriesBurned());
            ps.setString(7, log.getNotes());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[FitnessLogDAO] insertLog error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Returns all fitness logs for a specific member, most recent first.
     */
    public List<FitnessLog> getLogsByMember(int memberID) {
        List<FitnessLog> logs = new ArrayList<>();
        String sql = "SELECT fl.*, e.name AS exerciseName "
                   + "FROM fitness_logs fl "
                   + "JOIN exercises e ON fl.exerciseID = e.exerciseID "
                   + "WHERE fl.memberID = ? "
                   + "ORDER BY fl.sessionDate DESC, fl.loggedAt DESC";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberID);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) logs.add(mapRowToLog(rs));
        } catch (SQLException e) {
            System.err.println("[FitnessLogDAO] getLogsByMember error: " + e.getMessage());
        }
        return logs;
    }

    /**
     * Returns total calories burned by a member (for dashboard).
     */
    public int getTotalCaloriesByMember(int memberID) {
        String sql = "SELECT SUM(caloriesBurned) AS total FROM fitness_logs WHERE memberID = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberID);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("total");
        } catch (SQLException e) {
            System.err.println("[FitnessLogDAO] getTotalCalories error: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Returns total number of workout sessions for a member.
     */
    public int getTotalSessionsByMember(int memberID) {
        String sql = "SELECT COUNT(DISTINCT sessionDate) AS total FROM fitness_logs WHERE memberID = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberID);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("total");
        } catch (SQLException e) {
            System.err.println("[FitnessLogDAO] getTotalSessions error: " + e.getMessage());
        }
        return 0;
    }

    private FitnessLog mapRowToLog(ResultSet rs) throws SQLException {
        FitnessLog log = new FitnessLog();
        log.setLogID(rs.getInt("logID"));
        log.setMemberID(rs.getInt("memberID"));
        log.setExerciseID(rs.getInt("exerciseID"));
        log.setExerciseName(rs.getString("exerciseName"));
        log.setSessionDate(rs.getString("sessionDate"));
        log.setSetsCompleted(rs.getInt("setsCompleted"));
        log.setRepsCompleted(rs.getInt("repsCompleted"));
        log.setWeightKg(rs.getDouble("weightKg"));
        log.setCaloriesBurned(rs.getInt("caloriesBurned"));
        log.setNotes(rs.getString("notes"));
        log.setLoggedAt(rs.getString("loggedAt"));
        return log;
    }
}
