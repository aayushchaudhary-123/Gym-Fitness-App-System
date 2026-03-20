# 🏋 GYM FITNESS APP SYSTEM
### CIS096-1 — Principles of Programming and Data Structures
**Student:** Aayush Chaudhary | **ID:** 2602412455 | **Year:** 2025–2026

---

## 📁 Project Folder Structure

```
GymFitnessApp/
├── src/
│   ├── GymApp.java                    ← MAIN ENTRY POINT (run this)
│   ├── database/
│   │   └── DatabaseConnection.java    ← Singleton JDBC connection
│   ├── model/
│   │   ├── User.java                  ← User POJO (member/trainer/admin)
│   │   ├── WorkoutPlan.java           ← WorkoutPlan POJO
│   │   ├── Exercise.java              ← Exercise POJO
│   │   └── FitnessLog.java            ← FitnessLog POJO
│   ├── dao/
│   │   ├── UserDAO.java               ← DB operations for users table
│   │   ├── WorkoutPlanDAO.java        ← DB operations for plans & exercises
│   │   └── FitnessLogDAO.java         ← DB operations for fitness_logs
│   ├── controller/
│   │   └── LoginController.java       ← Login/Register business logic
│   └── view/
│       ├── AppTheme.java              ← Colours, fonts, UI component factory
│       ├── LoginPanel.java            ← Login & Register screen
│       └── MainDashboard.java         ← Main window with sidebar navigation
├── lib/
│   └── mysql-connector-j-8.x.x.jar   ← ADD THIS (download from MySQL site)
└── resources/
    └── gym_fitness_db.sql             ← Run this in MySQL Workbench first
```

---

## ⚡ Quick Setup in Eclipse IDE

### Step 1 — Import the Project
1. Open Eclipse IDE
2. **File → Import → General → Existing Projects into Workspace**
3. Browse to the `GymFitnessApp` folder → Click **Finish**

### Step 2 — Download MySQL Connector/J
1. Go to: https://dev.mysql.com/downloads/connector/j/
2. Download **Platform Independent (.zip)**
3. Extract and copy `mysql-connector-j-8.x.x.jar` into the `/lib` folder

### Step 3 — Add JAR to Eclipse Build Path
1. Right-click the project in **Package Explorer**
2. **Build Path → Configure Build Path → Libraries tab**
3. Click **Add External JARs...**
4. Navigate to `/lib/mysql-connector-j-8.x.x.jar` → **Open → Apply and Close**

### Step 4 — Set Up the MySQL Database
1. Open **MySQL Workbench**
2. Connect to your local MySQL server (`localhost:3306`)
3. Open `resources/gym_fitness_db.sql`
4. Click the **⚡ Execute** button (or press `Ctrl+Shift+Enter`)
5. Refresh schemas — you should see `gym_fitness_db` with 6 tables

### Step 5 — Configure DB Password
Open `src/database/DatabaseConnection.java` and update:
```java
private static final String USERNAME = "root";    // your MySQL username
private static final String PASSWORD = "";        // your MySQL password
```

### Step 6 — Run the App
1. Right-click `src/GymApp.java`
2. **Run As → Java Application**
3. The Login screen will appear!

---

## 🔑 Default Test Accounts

| Role    | Email                  | Password     |
|---------|------------------------|--------------|
| Admin   | admin@gymapp.com       | Admin@123    |
| Trainer | trainer@gymapp.com     | Trainer@123  |
| Member  | member@gymapp.com      | Member@123   |

---

## 🎨 UI Features
- **Dark gym-aesthetic theme** with green accents
- **Role-based navigation**: Member sees Dashboard, Plans, Log, Progress, Library; Trainer also sees Manage Plans; Admin also sees User Management
- **Sidebar** with profile display and nav buttons
- **Dashboard** with stat cards (sessions, calories, BMI, enrolled plans) and recent activity table
- **Log Workout** form with dropdown exercise selection
- **Exercise Library** with muscle-group filtering
- **Admin panel** for user management

---

## 🗄️ Database Tables
| Table           | Description                              |
|-----------------|------------------------------------------|
| users           | All users (member / trainer / admin)     |
| exercises       | Exercise library                         |
| workout_plans   | Plans created by trainers                |
| plan_exercises  | Links exercises to plans (sets/reps)     |
| enrollments     | Which members are enrolled in which plan |
| fitness_logs    | Member workout session records           |

---

## 📐 Architecture: MVC Pattern
```
View (Swing UI)  ←→  Controller  ←→  DAO  ←→  MySQL DB
LoginPanel            LoginController   UserDAO      users
MainDashboard         (business logic)  WorkoutPlanDAO workout_plans
AppTheme                                FitnessLogDAO  fitness_logs
```

---

## ⚠️ Troubleshooting

| Issue | Fix |
|-------|-----|
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | JAR not on build path — repeat Step 3 |
| `Access denied for user 'root'` | Wrong password in DatabaseConnection.java |
| `Unknown database 'gym_fitness_db'` | SQL script not run — repeat Step 4 |
| Blank/empty tables in app | Check seed data ran successfully in MySQL Workbench |
| App opens then crashes | Check console for stack trace; usually a DB connection issue |
