package dao;

import database.DatabaseConnection;
import model.Exercise;
import model.WorkoutPlan;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * WorkoutPlanDAO.java — CRUD operations for workout_plans and exercises tables.
 *
 * Author : Aayush Chaudhary | Student ID: 2602412455
 */
public class WorkoutPlanDAO {

    private final Connection conn;

    public WorkoutPlanDAO() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    // ── Workout Plans ─────────────────────────────────────────────────────────

    /** Returns all workout plans with trainer name joined. */
    public List<WorkoutPlan> getAllPlans() {
        List<WorkoutPlan> plans = new ArrayList<>();
        String sql = "SELECT wp.*, CONCAT(u.firstName,' ',u.lastName) AS trainerName "
                   + "FROM workout_plans wp "
                   + "JOIN users u ON wp.trainerID = u.userID "
                   + "ORDER BY wp.createdDate DESC";

        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) plans.add(mapRowToPlan(rs));
        } catch (SQLException e) {
            System.err.println("[WorkoutPlanDAO] getAllPlans error: " + e.getMessage());
        }
        return plans;
    }

    /** Returns all plans created by a specific trainer. */
    public List<WorkoutPlan> getPlansByTrainer(int trainerID) {
        List<WorkoutPlan> plans = new ArrayList<>();
        String sql = "SELECT wp.*, CONCAT(u.firstName,' ',u.lastName) AS trainerName "
                   + "FROM workout_plans wp "
                   + "JOIN users u ON wp.trainerID = u.userID "
                   + "WHERE wp.trainerID = ? ORDER BY wp.createdDate DESC";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, trainerID);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) plans.add(mapRowToPlan(rs));
        } catch (SQLException e) {
            System.err.println("[WorkoutPlanDAO] getPlansByTrainer error: " + e.getMessage());
        }
        return plans;
    }

    /** Inserts a new workout plan. Returns generated planID or -1 on failure. */
    public int createPlan(WorkoutPlan plan) {
        String sql = "INSERT INTO workout_plans (trainerID, planName, description, difficulty, durationWeeks) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, plan.getTrainerID());
            ps.setString(2, plan.getPlanName());
            ps.setString(3, plan.getDescription());
            ps.setString(4, plan.getDifficulty());
            ps.setInt(5, plan.getDurationWeeks());

            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        } catch (SQLException e) {
            System.err.println("[WorkoutPlanDAO] createPlan error: " + e.getMessage());
        }
        return -1;
    }

    /** Deletes a workout plan (and its plan_exercises via CASCADE). */
    public boolean deletePlan(int planID) {
        String sql = "DELETE FROM workout_plans WHERE planID = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, planID);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[WorkoutPlanDAO] deletePlan error: " + e.getMessage());
            return false;
        }
    }

    // ── Exercise Library ──────────────────────────────────────────────────────

    /** Returns all exercises in the library. */
    public List<Exercise> getAllExercises() {
        List<Exercise> list = new ArrayList<>();
        String sql = "SELECT * FROM exercises ORDER BY muscleGroup, name";

        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRowToExercise(rs));
        } catch (SQLException e) {
            System.err.println("[WorkoutPlanDAO] getAllExercises error: " + e.getMessage());
        }
        return list;
    }

    /** Returns exercises filtered by muscle group. */
    public List<Exercise> getExercisesByMuscleGroup(String muscleGroup) {
        List<Exercise> list = new ArrayList<>();
        String sql = "SELECT * FROM exercises WHERE muscleGroup = ? ORDER BY name";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, muscleGroup);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRowToExercise(rs));
        } catch (SQLException e) {
            System.err.println("[WorkoutPlanDAO] getExercisesByMuscleGroup error: " + e.getMessage());
        }
        return list;
    }

    /** Returns all exercises assigned to a specific plan, with sets/reps. */
    public List<Exercise> getExercisesForPlan(int planID) {
        List<Exercise> list = new ArrayList<>();
        String sql = "SELECT e.*, pe.sets, pe.reps, pe.restSeconds, pe.orderIndex "
                   + "FROM exercises e "
                   + "JOIN plan_exercises pe ON e.exerciseID = pe.exerciseID "
                   + "WHERE pe.planID = ? ORDER BY pe.orderIndex";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, planID);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Exercise ex = mapRowToExercise(rs);
                ex.setSets(rs.getInt("sets"));
                ex.setReps(rs.getInt("reps"));
                ex.setRestSeconds(rs.getInt("restSeconds"));
                ex.setOrderIndex(rs.getInt("orderIndex"));
                list.add(ex);
            }
        } catch (SQLException e) {
            System.err.println("[WorkoutPlanDAO] getExercisesForPlan error: " + e.getMessage());
        }
        return list;
    }

    /** Adds a new exercise to the library. */
    public boolean addExercise(Exercise exercise) {
        String sql = "INSERT INTO exercises (name, muscleGroup, equipment, description) VALUES (?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, exercise.getName());
            ps.setString(2, exercise.getMuscleGroup());
            ps.setString(3, exercise.getEquipment());
            ps.setString(4, exercise.getDescription());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[WorkoutPlanDAO] addExercise error: " + e.getMessage());
            return false;
        }
    }

    /** Links an exercise to a plan. */
    public boolean addExerciseToPlan(int planID, int exerciseID, int sets, int reps, int restSeconds, int orderIndex) {
        String sql = "INSERT INTO plan_exercises (planID, exerciseID, sets, reps, restSeconds, orderIndex) "
                   + "VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, planID);
            ps.setInt(2, exerciseID);
            ps.setInt(3, sets);
            ps.setInt(4, reps);
            ps.setInt(5, restSeconds);
            ps.setInt(6, orderIndex);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[WorkoutPlanDAO] addExerciseToPlan error: " + e.getMessage());
            return false;
        }
    }

    // ── Enrollments ───────────────────────────────────────────────────────────

    /** Enrols a member in a workout plan. */
    public boolean enrollMember(int memberID, int planID) {
        String sql = "INSERT INTO enrollments (memberID, planID) VALUES (?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberID);
            ps.setInt(2, planID);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[WorkoutPlanDAO] enrollMember error: " + e.getMessage());
            return false;
        }
    }

    /** Returns plans a member is enrolled in. */
    public List<WorkoutPlan> getEnrolledPlans(int memberID) {
        List<WorkoutPlan> plans = new ArrayList<>();
        String sql = "SELECT wp.*, CONCAT(u.firstName,' ',u.lastName) AS trainerName "
                   + "FROM workout_plans wp "
                   + "JOIN enrollments en ON wp.planID = en.planID "
                   + "JOIN users u ON wp.trainerID = u.userID "
                   + "WHERE en.memberID = ? AND en.status='active'";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberID);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) plans.add(mapRowToPlan(rs));
        } catch (SQLException e) {
            System.err.println("[WorkoutPlanDAO] getEnrolledPlans error: " + e.getMessage());
        }
        return plans;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private WorkoutPlan mapRowToPlan(ResultSet rs) throws SQLException {
        WorkoutPlan p = new WorkoutPlan();
        p.setPlanID(rs.getInt("planID"));
        p.setTrainerID(rs.getInt("trainerID"));
        p.setPlanName(rs.getString("planName"));
        p.setDescription(rs.getString("description"));
        p.setDifficulty(rs.getString("difficulty"));
        p.setDurationWeeks(rs.getInt("durationWeeks"));
        p.setCreatedDate(rs.getString("createdDate"));
        try { p.setTrainerName(rs.getString("trainerName")); } catch (SQLException ignored) {}
        return p;
    }

    private Exercise mapRowToExercise(ResultSet rs) throws SQLException {
        return new Exercise(
            rs.getInt("exerciseID"),
            rs.getString("name"),
            rs.getString("muscleGroup"),
            rs.getString("equipment"),
            rs.getString("description")
        );
    }
}
