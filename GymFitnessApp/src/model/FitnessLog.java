package model;

/**
 * FitnessLog.java — Model class for workout session logs.
 * Maps to the 'fitness_logs' table.
 *
 * Author : Aayush Chaudhary | Student ID: 2602412455
 */
public class FitnessLog {

    private int    logID;
    private int    memberID;
    private int    exerciseID;
    private String exerciseName;   // Joined from exercises table
    private String sessionDate;
    private int    setsCompleted;
    private int    repsCompleted;
    private double weightKg;
    private int    caloriesBurned;
    private String notes;
    private String loggedAt;

    public FitnessLog() {}

    public FitnessLog(int memberID, int exerciseID, String sessionDate,
                      int setsCompleted, int repsCompleted, double weightKg,
                      int caloriesBurned, String notes) {
        this.memberID       = memberID;
        this.exerciseID     = exerciseID;
        this.sessionDate    = sessionDate;
        this.setsCompleted  = setsCompleted;
        this.repsCompleted  = repsCompleted;
        this.weightKg       = weightKg;
        this.caloriesBurned = caloriesBurned;
        this.notes          = notes;
    }

    public int    getLogID()          { return logID; }
    public void   setLogID(int id)    { this.logID = id; }
    public int    getMemberID()       { return memberID; }
    public void   setMemberID(int id) { this.memberID = id; }
    public int    getExerciseID()     { return exerciseID; }
    public void   setExerciseID(int id) { this.exerciseID = id; }
    public String getExerciseName()   { return exerciseName; }
    public void   setExerciseName(String n) { this.exerciseName = n; }
    public String getSessionDate()    { return sessionDate; }
    public void   setSessionDate(String d) { this.sessionDate = d; }
    public int    getSetsCompleted()  { return setsCompleted; }
    public void   setSetsCompleted(int s) { this.setsCompleted = s; }
    public int    getRepsCompleted()  { return repsCompleted; }
    public void   setRepsCompleted(int r) { this.repsCompleted = r; }
    public double getWeightKg()       { return weightKg; }
    public void   setWeightKg(double w) { this.weightKg = w; }
    public int    getCaloriesBurned() { return caloriesBurned; }
    public void   setCaloriesBurned(int c) { this.caloriesBurned = c; }
    public String getNotes()          { return notes; }
    public void   setNotes(String n)  { this.notes = n; }
    public String getLoggedAt()       { return loggedAt; }
    public void   setLoggedAt(String t) { this.loggedAt = t; }

    /** Total volume = sets × reps × weight */
    public double getTotalVolume() { return setsCompleted * repsCompleted * weightKg; }
}
