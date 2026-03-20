package model;

/**
 * Exercise.java — Model class for exercises in the library.
 * Maps to the 'exercises' table.
 *
 * Author : Aayush Chaudhary | Student ID: 2602412455
 */
public class Exercise {

    private int    exerciseID;
    private String name;
    private String muscleGroup;
    private String equipment;
    private String description;

    // Plan-exercise bridge fields (populated when joining with plan_exercises)
    private int sets;
    private int reps;
    private int restSeconds;
    private int orderIndex;

    public Exercise() {}

    public Exercise(int exerciseID, String name, String muscleGroup,
                    String equipment, String description) {
        this.exerciseID  = exerciseID;
        this.name        = name;
        this.muscleGroup = muscleGroup;
        this.equipment   = equipment;
        this.description = description;
    }

    public int    getExerciseID()   { return exerciseID; }
    public void   setExerciseID(int exerciseID) { this.exerciseID = exerciseID; }
    public String getName()         { return name; }
    public void   setName(String name) { this.name = name; }
    public String getMuscleGroup()  { return muscleGroup; }
    public void   setMuscleGroup(String muscleGroup) { this.muscleGroup = muscleGroup; }
    public String getEquipment()    { return equipment; }
    public void   setEquipment(String equipment) { this.equipment = equipment; }
    public String getDescription()  { return description; }
    public void   setDescription(String description) { this.description = description; }

    public int    getSets()        { return sets; }
    public void   setSets(int s)   { this.sets = s; }
    public int    getReps()        { return reps; }
    public void   setReps(int r)   { this.reps = r; }
    public int    getRestSeconds() { return restSeconds; }
    public void   setRestSeconds(int rs) { this.restSeconds = rs; }
    public int    getOrderIndex()  { return orderIndex; }
    public void   setOrderIndex(int oi) { this.orderIndex = oi; }

    @Override
    public String toString() { return name + " — " + muscleGroup; }
}
