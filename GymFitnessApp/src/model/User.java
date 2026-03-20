package model;

/**
 * User.java — Model/POJO class representing a system user.
 * Maps to the 'users' table in gym_fitness_db.
 *
 * Author : Aayush Chaudhary | Student ID: 2602412455
 * Course : CIS096-1
 */
public class User {

    // Fields matching the 'users' database table columns
    private int    userID;
    private String firstName;
    private String lastName;
    private String email;
    private String password;   // Stored as SHA-256 hash
    private String role;       // "member", "trainer", or "admin"
    private double weight;     // in kg (0 if not set)
    private double height;     // in cm (0 if not set)
    private String dateJoined;
    private String status;     // "active" or "inactive"

    // ── Constructors ─────────────────────────────────────────────────────────

    /** Default no-arg constructor */
    public User() {}

    /** Full constructor for creating a new user object from DB results */
    public User(int userID, String firstName, String lastName, String email,
                String password, String role, double weight, double height,
                String dateJoined, String status) {
        this.userID     = userID;
        this.firstName  = firstName;
        this.lastName   = lastName;
        this.email      = email;
        this.password   = password;
        this.role       = role;
        this.weight     = weight;
        this.height     = height;
        this.dateJoined = dateJoined;
        this.status     = status;
    }

    /** Convenience constructor for registration (no ID yet) */
    public User(String firstName, String lastName, String email,
                String password, String role) {
        this.firstName = firstName;
        this.lastName  = lastName;
        this.email     = email;
        this.password  = password;
        this.role      = role;
        this.status    = "active";
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public int    getUserID()    { return userID; }
    public void   setUserID(int userID) { this.userID = userID; }

    public String getFirstName() { return firstName; }
    public void   setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName()  { return lastName; }
    public void   setLastName(String lastName) { this.lastName = lastName; }

    public String getFullName()  { return firstName + " " + lastName; }

    public String getEmail()     { return email; }
    public void   setEmail(String email) { this.email = email; }

    public String getPassword()  { return password; }
    public void   setPassword(String password) { this.password = password; }

    public String getRole()      { return role; }
    public void   setRole(String role) { this.role = role; }

    public double getWeight()    { return weight; }
    public void   setWeight(double weight) { this.weight = weight; }

    public double getHeight()    { return height; }
    public void   setHeight(double height) { this.height = height; }

    public String getDateJoined() { return dateJoined; }
    public void   setDateJoined(String dateJoined) { this.dateJoined = dateJoined; }

    public String getStatus()    { return status; }
    public void   setStatus(String status) { this.status = status; }

    /**
     * Calculates BMI from stored weight and height.
     * BMI = weight(kg) / (height(m))^2
     */
    public double getBMI() {
        if (height <= 0 || weight <= 0) return 0.0;
        double heightM = height / 100.0;
        return weight / (heightM * heightM);
    }

    /**
     * Returns BMI category string.
     */
    public String getBMICategory() {
        double bmi = getBMI();
        if (bmi == 0.0)  return "Not set";
        if (bmi < 18.5)  return "Underweight";
        if (bmi < 25.0)  return "Normal weight";
        if (bmi < 30.0)  return "Overweight";
        return "Obese";
    }

    @Override
    public String toString() {
        return "User{id=" + userID + ", name=" + getFullName()
               + ", role=" + role + ", email=" + email + "}";
    }
}
