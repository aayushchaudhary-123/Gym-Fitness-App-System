package model;

/**
 * WorkoutPlan.java — Model class for workout plans.
 * Maps to the 'workout_plans' table in gym_fitness_db.
 *
 * Author : Aayush Chaudhary | Student ID: 2602412455
 */
public class WorkoutPlan {

    private int    planID;
    private int    trainerID;
    private String trainerName;     // Joined field (not in DB, populated by DAO)
    private String planName;
    private String description;
    private String difficulty;      // "beginner", "intermediate", "advanced"
    private int    durationWeeks;
    private String createdDate;

    // ── Constructors ─────────────────────────────────────────────────────────

    public WorkoutPlan() {}

    public WorkoutPlan(int planID, int trainerID, String planName,
                       String description, String difficulty,
                       int durationWeeks, String createdDate) {
        this.planID        = planID;
        this.trainerID     = trainerID;
        this.planName      = planName;
        this.description   = description;
        this.difficulty    = difficulty;
        this.durationWeeks = durationWeeks;
        this.createdDate   = createdDate;
    }

    /** Constructor for creating a new plan (no ID yet) */
    public WorkoutPlan(int trainerID, String planName, String description,
                       String difficulty, int durationWeeks) {
        this.trainerID     = trainerID;
        this.planName      = planName;
        this.description   = description;
        this.difficulty    = difficulty;
        this.durationWeeks = durationWeeks;
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public int    getPlanID()         { return planID; }
    public void   setPlanID(int planID) { this.planID = planID; }

    public int    getTrainerID()      { return trainerID; }
    public void   setTrainerID(int trainerID) { this.trainerID = trainerID; }

    public String getTrainerName()    { return trainerName; }
    public void   setTrainerName(String trainerName) { this.trainerName = trainerName; }

    public String getPlanName()       { return planName; }
    public void   setPlanName(String planName) { this.planName = planName; }

    public String getDescription()    { return description; }
    public void   setDescription(String description) { this.description = description; }

    public String getDifficulty()     { return difficulty; }
    public void   setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public int    getDurationWeeks()  { return durationWeeks; }
    public void   setDurationWeeks(int durationWeeks) { this.durationWeeks = durationWeeks; }

    public String getCreatedDate()    { return createdDate; }
    public void   setCreatedDate(String createdDate) { this.createdDate = createdDate; }

    /** Used by JComboBox and JTable to display plan name */
    @Override
    public String toString() { return planName + " (" + difficulty + ", " + durationWeeks + " weeks)"; }
}
