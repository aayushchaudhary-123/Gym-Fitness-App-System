-- ============================================================
-- Gym Fitness App System - MySQL Database Schema
-- Course: CIS096-1 | Student: Aayush Chaudhary | ID: 2602412455
-- Database: gym_fitness_db
-- Tool: MySQL Workbench 8.0
-- ============================================================

CREATE DATABASE IF NOT EXISTS gym_fitness_db;
USE gym_fitness_db;

-- ============================================================
-- TABLE: users
-- Stores all users: Members, Trainers, Admins
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    userID      INT(11)      NOT NULL AUTO_INCREMENT,
    firstName   VARCHAR(50)  NOT NULL,
    lastName    VARCHAR(50)  NOT NULL,
    email       VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,       -- Store hashed password (SHA-256 or BCrypt)
    role        ENUM('member','trainer','admin') NOT NULL DEFAULT 'member',
    weight      DECIMAL(5,2) DEFAULT NULL,   -- kg
    height      DECIMAL(5,2) DEFAULT NULL,   -- cm
    dateJoined  DATE         NOT NULL DEFAULT (CURDATE()),
    status      ENUM('active','inactive')    NOT NULL DEFAULT 'active',
    PRIMARY KEY (userID)
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: exercises
-- Stores the exercise library
-- ============================================================
CREATE TABLE IF NOT EXISTS exercises (
    exerciseID   INT(11)      NOT NULL AUTO_INCREMENT,
    name         VARCHAR(100) NOT NULL,
    muscleGroup  VARCHAR(50)  NOT NULL,      -- e.g., Chest, Back, Legs, Arms, Core
    equipment    VARCHAR(50)  DEFAULT 'None',
    description  TEXT         DEFAULT NULL,
    PRIMARY KEY (exerciseID)
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: workout_plans
-- Stores workout plans created by Trainers
-- ============================================================
CREATE TABLE IF NOT EXISTS workout_plans (
    planID         INT(11)       NOT NULL AUTO_INCREMENT,
    trainerID      INT(11)       NOT NULL,
    planName       VARCHAR(100)  NOT NULL,
    description    TEXT          DEFAULT NULL,
    difficulty     ENUM('beginner','intermediate','advanced') NOT NULL DEFAULT 'beginner',
    durationWeeks  INT(3)        NOT NULL DEFAULT 4,
    createdDate    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (planID),
    CONSTRAINT fk_plan_trainer FOREIGN KEY (trainerID) REFERENCES users(userID) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: plan_exercises
-- Junction table linking exercises to plans (with sets/reps)
-- ============================================================
CREATE TABLE IF NOT EXISTS plan_exercises (
    planExerciseID  INT(11) NOT NULL AUTO_INCREMENT,
    planID          INT(11) NOT NULL,
    exerciseID      INT(11) NOT NULL,
    sets            INT(3)  NOT NULL DEFAULT 3,
    reps            INT(3)  NOT NULL DEFAULT 10,
    restSeconds     INT(5)  DEFAULT 60,
    orderIndex      INT(3)  DEFAULT 1,
    PRIMARY KEY (planExerciseID),
    CONSTRAINT fk_pe_plan     FOREIGN KEY (planID)     REFERENCES workout_plans(planID) ON DELETE CASCADE,
    CONSTRAINT fk_pe_exercise FOREIGN KEY (exerciseID) REFERENCES exercises(exerciseID) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: enrollments
-- Records which Member is enrolled in which plan
-- ============================================================
CREATE TABLE IF NOT EXISTS enrollments (
    enrollmentID  INT(11) NOT NULL AUTO_INCREMENT,
    memberID      INT(11) NOT NULL,
    planID        INT(11) NOT NULL,
    startDate     DATE    NOT NULL DEFAULT (CURDATE()),
    endDate       DATE    DEFAULT NULL,
    status        ENUM('active','completed','dropped') NOT NULL DEFAULT 'active',
    PRIMARY KEY (enrollmentID),
    CONSTRAINT fk_enroll_member FOREIGN KEY (memberID) REFERENCES users(userID) ON DELETE CASCADE,
    CONSTRAINT fk_enroll_plan   FOREIGN KEY (planID)   REFERENCES workout_plans(planID) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: fitness_logs
-- Records each workout session logged by a Member
-- ============================================================
CREATE TABLE IF NOT EXISTS fitness_logs (
    logID           INT(11)        NOT NULL AUTO_INCREMENT,
    memberID        INT(11)        NOT NULL,
    exerciseID      INT(11)        NOT NULL,
    sessionDate     DATE           NOT NULL DEFAULT (CURDATE()),
    setsCompleted   INT(3)         NOT NULL DEFAULT 0,
    repsCompleted   INT(3)         NOT NULL DEFAULT 0,
    weightKg        DECIMAL(6,2)   DEFAULT NULL,
    caloriesBurned  INT(6)         DEFAULT NULL,
    notes           TEXT           DEFAULT NULL,
    loggedAt        DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (logID),
    CONSTRAINT fk_log_member   FOREIGN KEY (memberID)   REFERENCES users(userID) ON DELETE CASCADE,
    CONSTRAINT fk_log_exercise FOREIGN KEY (exerciseID) REFERENCES exercises(exerciseID) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- SEED DATA: Default admin account (password: Admin@123)
-- ============================================================
INSERT INTO users (firstName, lastName, email, password, role)
VALUES ('System', 'Admin', 'admin@gymapp.com',
        SHA2('Admin@123', 256), 'admin');

-- Sample Trainer
INSERT INTO users (firstName, lastName, email, password, role)
VALUES ('John', 'Trainer', 'trainer@gymapp.com',
        SHA2('Trainer@123', 256), 'trainer');

-- Sample Member
INSERT INTO users (firstName, lastName, email, password, role, weight, height)
VALUES ('Aayush', 'Chaudhary', 'member@gymapp.com',
        SHA2('Member@123', 256), 'member', 70.5, 175.0);

-- Sample Exercises
INSERT INTO exercises (name, muscleGroup, equipment, description) VALUES
('Push-Up',         'Chest',     'None',     'Classic upper body exercise targeting chest, triceps and shoulders'),
('Pull-Up',         'Back',      'Pull-up Bar','Compound upper body exercise for back and biceps'),
('Squat',           'Legs',      'None',     'Fundamental lower body compound movement'),
('Deadlift',        'Full Body', 'Barbell',  'Compound movement for posterior chain strength'),
('Bench Press',     'Chest',     'Barbell',  'Horizontal push movement for chest development'),
('Barbell Row',     'Back',      'Barbell',  'Horizontal pull for back thickness'),
('Overhead Press',  'Shoulders', 'Barbell',  'Vertical push for shoulder strength'),
('Bicep Curl',      'Arms',      'Dumbbell', 'Isolation exercise for biceps'),
('Tricep Dip',      'Arms',      'Parallel Bars','Compound tricep and chest movement'),
('Plank',           'Core',      'None',     'Isometric core stability exercise'),
('Lunges',          'Legs',      'None',     'Unilateral lower body strength movement'),
('Lat Pulldown',    'Back',      'Cable Machine','Vertical pull for lat development');

-- Sample Workout Plan
INSERT INTO workout_plans (trainerID, planName, description, difficulty, durationWeeks)
VALUES (2, 'Beginner Full Body Program',
        'A 4-week full body program for gym newcomers. 3 days per week.',
        'beginner', 4);

INSERT INTO plan_exercises (planID, exerciseID, sets, reps, restSeconds, orderIndex) VALUES
(1, 1, 3, 10, 60, 1),
(1, 3, 3, 12, 90, 2),
(1, 10, 3, 30, 45, 3),
(1, 8, 3, 12, 60, 4);
