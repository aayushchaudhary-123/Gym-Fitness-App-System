package view;

import dao.FitnessLogDAO;
import dao.WorkoutPlanDAO;
import model.FitnessLog;
import model.User;
import model.WorkoutPlan;
import model.Exercise;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * MainDashboard.java — The main application window after login.
 * Contains a sidebar for navigation and a card layout content area.
 * Adapts panels shown based on user role (member / trainer / admin).
 *
 * Author : Aayush Chaudhary | Student ID: 2602412455
 */
public class MainDashboard extends JFrame {

    private final User currentUser;

    // ── Layout Panels ─────────────────────────────────────────────────────────
    private JPanel sidebarPanel;
    private JPanel contentPanel;
    private CardLayout contentLayout;

    // ── Sidebar Buttons ───────────────────────────────────────────────────────
    private JButton activeSidebarBtn = null;

    // ── DAOs ──────────────────────────────────────────────────────────────────
    private final FitnessLogDAO  fitnessLogDAO  = new FitnessLogDAO();
    private final WorkoutPlanDAO workoutPlanDAO = new WorkoutPlanDAO();

    public MainDashboard(User user) {
        this.currentUser = user;
        initFrame();
        buildLayout();
        showPanel("DASHBOARD");
        setVisible(true);
    }

    private void initFrame() {
        setTitle("GYM FITNESS APP  —  " + currentUser.getFullName() + " [" + currentUser.getRole().toUpperCase() + "]");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(AppTheme.BG_DARK);

        // Try to set taskbar icon
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/images/icon.png"));
            setIconImage(icon.getImage());
        } catch (Exception ignored) {}
    }

    private void buildLayout() {
        setLayout(new BorderLayout());

        // ── Sidebar ────────────────────────────────────────────────────────
        sidebarPanel = buildSidebar();
        add(sidebarPanel, BorderLayout.WEST);

        // ── Content Area ───────────────────────────────────────────────────
        contentLayout = new CardLayout();
        contentPanel  = new JPanel(contentLayout);
        contentPanel.setBackground(AppTheme.BG_DARK);

        // Add all panels to CardLayout
        contentPanel.add(buildDashboardPanel(),      "DASHBOARD");
        contentPanel.add(buildWorkoutPlansPanel(),   "PLANS");
        contentPanel.add(buildLogWorkoutPanel(),     "LOG");
        contentPanel.add(buildProgressPanel(),       "PROGRESS");
        contentPanel.add(buildExerciseLibrary(),     "LIBRARY");
        if (!currentUser.getRole().equals("member")) {
            contentPanel.add(buildManagePlansPanel(), "MANAGE_PLANS");
        }
        if (currentUser.getRole().equals("admin")) {
            contentPanel.add(buildAdminPanel(),      "ADMIN");
        }

        add(contentPanel, BorderLayout.CENTER);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // SIDEBAR
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(AppTheme.BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(40, 43, 56)));

        // Profile section
        JPanel profilePanel = new JPanel(new BorderLayout(10, 0));
        profilePanel.setBackground(AppTheme.BG_SIDEBAR);
        profilePanel.setBorder(BorderFactory.createEmptyBorder(20, 16, 20, 16));
        profilePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        JLabel avatar = new JLabel("👤", SwingConstants.CENTER);
        avatar.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        avatar.setPreferredSize(new Dimension(40, 40));

        JPanel namePanel = new JPanel(new GridLayout(2, 1));
        namePanel.setBackground(AppTheme.BG_SIDEBAR);
        JLabel nameLbl = new JLabel(currentUser.getFullName());
        nameLbl.setForeground(AppTheme.TEXT_PRIMARY);
        nameLbl.setFont(AppTheme.FONT_SUBHEAD);
        JLabel roleLbl = new JLabel(currentUser.getRole().toUpperCase());
        roleLbl.setForeground(AppTheme.ACCENT_GREEN);
        roleLbl.setFont(AppTheme.FONT_SMALL);
        namePanel.add(nameLbl);
        namePanel.add(roleLbl);

        profilePanel.add(avatar,    BorderLayout.WEST);
        profilePanel.add(namePanel, BorderLayout.CENTER);
        sidebar.add(profilePanel);

        // Divider
        sidebar.add(divider());

        // Nav items (all roles)
        sidebar.add(navButton("🏠  Dashboard",    "DASHBOARD"));
        sidebar.add(navButton("📋  Workout Plans","PLANS"));
        sidebar.add(navButton("📝  Log Workout",  "LOG"));
        sidebar.add(navButton("📈  My Progress",  "PROGRESS"));
        sidebar.add(navButton("🏋  Exercise Library","LIBRARY"));

        // Trainer / Admin extras
        if (!currentUser.getRole().equals("member")) {
            sidebar.add(divider());
            sidebar.add(sectionLabel("TRAINER TOOLS"));
            sidebar.add(navButton("⚙  Manage Plans","MANAGE_PLANS"));
        }
        if (currentUser.getRole().equals("admin")) {
            sidebar.add(divider());
            sidebar.add(sectionLabel("ADMIN"));
            sidebar.add(navButton("👥  User Management","ADMIN"));
        }

        // Spacer + logout at bottom
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(divider());
        JButton logoutBtn = navButton("🚪  Logout", "LOGOUT");
        logoutBtn.setForeground(AppTheme.DANGER_RED);
        logoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                // Re-launch login window
                SwingUtilities.invokeLater(() -> {
                    controller.LoginController lc = new controller.LoginController();
                    JFrame loginFrame = new JFrame("Gym Fitness App — Login");
                    loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                    loginFrame.setSize(480, 640);
                    loginFrame.setLocationRelativeTo(null);
                    loginFrame.add(new LoginPanel(lc));
                    lc.setFrame(loginFrame);
                    loginFrame.setVisible(true);
                });
            }
        });
        sidebar.add(logoutBtn);

        return sidebar;
    }

    private JButton navButton(String text, String panelName) {
        JButton btn = new JButton(text);
        btn.setBackground(AppTheme.BG_SIDEBAR);
        btn.setForeground(AppTheme.TEXT_SECONDARY);
        btn.setFont(AppTheme.FONT_BODY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (btn != activeSidebarBtn)
                    btn.setBackground(new Color(35, 38, 50));
            }
            public void mouseExited(MouseEvent e) {
                if (btn != activeSidebarBtn)
                    btn.setBackground(AppTheme.BG_SIDEBAR);
            }
        });

        if (!panelName.equals("LOGOUT")) {
            btn.addActionListener(e -> showPanel(panelName));
        }
        return btn;
    }

    private void showPanel(String name) {
        contentLayout.show(contentPanel, name);
    }

    private JPanel divider() {
        JPanel d = new JPanel();
        d.setBackground(new Color(40, 43, 56));
        d.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        d.setPreferredSize(new Dimension(0, 1));
        return d;
    }

    private JLabel sectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(AppTheme.TEXT_MUTED);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 9));
        lbl.setBorder(BorderFactory.createEmptyBorder(10, 16, 4, 16));
        lbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        return lbl;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // DASHBOARD PANEL
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setBackground(AppTheme.BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // Title
        JLabel title = new JLabel("Welcome back, " + currentUser.getFirstName() + "! 👋");
        title.setForeground(AppTheme.TEXT_PRIMARY);
        title.setFont(AppTheme.FONT_TITLE);

        JLabel subtitle = new JLabel("Here's your fitness overview");
        subtitle.setForeground(AppTheme.TEXT_MUTED);
        subtitle.setFont(AppTheme.FONT_BODY);

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 4));
        titlePanel.setBackground(AppTheme.BG_DARK);
        titlePanel.add(title);
        titlePanel.add(subtitle);

        // Stat cards row
        int sessions  = fitnessLogDAO.getTotalSessionsByMember(currentUser.getUserID());
        int calories  = fitnessLogDAO.getTotalCaloriesByMember(currentUser.getUserID());
        int plans     = workoutPlanDAO.getEnrolledPlans(currentUser.getUserID()).size();
        String bmi    = currentUser.getBMI() == 0 ? "N/A" : String.format("%.1f", currentUser.getBMI());
        String bmiCat = currentUser.getBMICategory();

        JPanel statsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        statsRow.setBackground(AppTheme.BG_DARK);
        statsRow.add(AppTheme.statCard(String.valueOf(sessions), "Workout Sessions",   AppTheme.ACCENT_GREEN));
        statsRow.add(AppTheme.statCard(String.valueOf(calories), "Calories Burned",    AppTheme.WARNING_AMBER));
        statsRow.add(AppTheme.statCard(String.valueOf(plans),    "Active Plans",       AppTheme.INFO_BLUE));
        statsRow.add(AppTheme.statCard(bmi + "\n" + bmiCat,     "BMI",                AppTheme.TEXT_PRIMARY));

        // Recent activity table
        JLabel recentTitle = new JLabel("Recent Workout Sessions");
        recentTitle.setForeground(AppTheme.TEXT_PRIMARY);
        recentTitle.setFont(AppTheme.FONT_HEADING);

        List<FitnessLog> logs = fitnessLogDAO.getLogsByMember(currentUser.getUserID());
        String[] cols = {"Date", "Exercise", "Sets", "Reps", "Weight (kg)", "Calories"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        int limit = Math.min(8, logs.size());
        for (int i = 0; i < limit; i++) {
            FitnessLog log = logs.get(i);
            model.addRow(new Object[]{
                log.getSessionDate(), log.getExerciseName(),
                log.getSetsCompleted(), log.getRepsCompleted(),
                log.getWeightKg() > 0 ? log.getWeightKg() : "—",
                log.getCaloriesBurned() > 0 ? log.getCaloriesBurned() : "—"
            });
        }
        if (logs.isEmpty()) {
            model.addRow(new Object[]{"—", "No sessions logged yet", "—", "—", "—", "—"});
        }

        JTable table = new JTable(model);
        AppTheme.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBackground(AppTheme.BG_CARD);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(45, 48, 60)));
        scroll.getViewport().setBackground(AppTheme.BG_CARD);

        JPanel recentPanel = new JPanel(new BorderLayout(0, 10));
        recentPanel.setBackground(AppTheme.BG_DARK);
        recentPanel.add(recentTitle, BorderLayout.NORTH);
        recentPanel.add(scroll, BorderLayout.CENTER);

        panel.add(titlePanel,  BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout(0, 20));
        center.setBackground(AppTheme.BG_DARK);
        center.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        center.add(statsRow,    BorderLayout.NORTH);
        center.add(recentPanel, BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);

        return panel;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // WORKOUT PLANS PANEL (Browse & Enrol)
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildWorkoutPlansPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(AppTheme.BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("💪 Workout Plans");
        title.setForeground(AppTheme.TEXT_PRIMARY);
        title.setFont(AppTheme.FONT_TITLE);

        List<WorkoutPlan> plans = workoutPlanDAO.getAllPlans();
        String[] cols = {"Plan Name", "Trainer", "Difficulty", "Duration (weeks)", "Action"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        for (WorkoutPlan p : plans) {
            model.addRow(new Object[]{
                p.getPlanName(), p.getTrainerName(), p.getDifficulty(),
                p.getDurationWeeks(), "Enrol"
            });
        }

        JTable table = new JTable(model);
        AppTheme.styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(AppTheme.BG_CARD);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(45, 48, 60)));

        JButton enrolBtn = AppTheme.primaryButton("Enrol in Selected Plan");
        enrolBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(panel, "Please select a plan to enrol.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            WorkoutPlan selected = plans.get(row);
            boolean ok = workoutPlanDAO.enrollMember(currentUser.getUserID(), selected.getPlanID());
            if (ok) {
                JOptionPane.showMessageDialog(panel, "Successfully enrolled in: " + selected.getPlanName(), "Enrolled!", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(panel, "Could not enrol. You may already be enrolled.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.setBackground(AppTheme.BG_DARK);
        bottom.add(enrolBtn);

        panel.add(title,  BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // LOG WORKOUT PANEL
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildLogWorkoutPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(AppTheme.BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("📝 Log Workout Session");
        title.setForeground(AppTheme.TEXT_PRIMARY);
        title.setFont(AppTheme.FONT_TITLE);

        // Form card
        JPanel form = AppTheme.cardPanel();
        form.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);

        // Exercise dropdown
        JComboBox<Exercise> exerciseCombo = AppTheme.styledComboBox();
        List<Exercise> exercises = workoutPlanDAO.getAllExercises();
        for (Exercise ex : exercises) exerciseCombo.addItem(ex);

        JTextField setsField     = AppTheme.styledTextField("e.g. 3");
        JTextField repsField     = AppTheme.styledTextField("e.g. 10");
        JTextField weightField   = AppTheme.styledTextField("e.g. 60.0");
        JTextField caloriesField = AppTheme.styledTextField("e.g. 150");
        JTextArea  notesArea     = new JTextArea(3, 20);
        notesArea.setBackground(AppTheme.BG_INPUT);
        notesArea.setForeground(AppTheme.TEXT_PRIMARY);
        notesArea.setFont(AppTheme.FONT_BODY);
        notesArea.setBorder(AppTheme.inputBorder());
        notesArea.setLineWrap(true);
        notesArea.setCaretColor(AppTheme.ACCENT_GREEN);

        int row = 0;
        addFormRow(form, gbc, row++, "Exercise:",       exerciseCombo);
        addFormRow(form, gbc, row++, "Sets Completed:", setsField);
        addFormRow(form, gbc, row++, "Reps per Set:",   repsField);
        addFormRow(form, gbc, row++, "Weight (kg):",    weightField);
        addFormRow(form, gbc, row++, "Calories Burned:",caloriesField);
        addFormRow(form, gbc, row++, "Notes (optional):",new JScrollPane(notesArea));

        JButton saveBtn = AppTheme.primaryButton("💾  Save Session");
        JLabel  statusLbl = new JLabel(" ");
        statusLbl.setFont(AppTheme.FONT_BODY);
        statusLbl.setForeground(AppTheme.ACCENT_GREEN);

        saveBtn.addActionListener(e -> {
            try {
                Exercise selectedEx = (Exercise) exerciseCombo.getSelectedItem();
                if (selectedEx == null) { statusLbl.setText("Select an exercise."); return; }
                int sets     = Integer.parseInt(setsField.getText().trim());
                int reps     = Integer.parseInt(repsField.getText().trim());
                double wt    = weightField.getText().isEmpty() ? 0 : Double.parseDouble(weightField.getText().trim());
                int cals     = caloriesField.getText().isEmpty() ? 0 : Integer.parseInt(caloriesField.getText().trim());
                String notes = notesArea.getText().trim();

                FitnessLog log = new FitnessLog(currentUser.getUserID(), selectedEx.getExerciseID(),
                    null, sets, reps, wt, cals, notes);
                boolean ok = fitnessLogDAO.insertLog(log);
                if (ok) {
                    statusLbl.setForeground(AppTheme.ACCENT_GREEN);
                    statusLbl.setText("✓ Session saved successfully!");
                    setsField.setText(""); repsField.setText(""); weightField.setText("");
                    caloriesField.setText(""); notesArea.setText("");
                } else {
                    statusLbl.setForeground(AppTheme.DANGER_RED);
                    statusLbl.setText("✗ Failed to save session. Check DB connection.");
                }
            } catch (NumberFormatException ex) {
                statusLbl.setForeground(AppTheme.DANGER_RED);
                statusLbl.setText("Sets, Reps, Weight, and Calories must be numbers.");
            }
        });

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2; gbc.insets = new Insets(16, 6, 6, 6);
        form.add(saveBtn, gbc);
        gbc.gridy = ++row;
        form.add(statusLbl, gbc);

        panel.add(title, BorderLayout.NORTH);
        panel.add(new JScrollPane(form), BorderLayout.CENTER);

        return panel;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // PROGRESS PANEL
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildProgressPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(AppTheme.BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("📈 My Fitness Progress");
        title.setForeground(AppTheme.TEXT_PRIMARY);
        title.setFont(AppTheme.FONT_TITLE);

        List<FitnessLog> logs = fitnessLogDAO.getLogsByMember(currentUser.getUserID());
        String[] cols = {"Date", "Exercise", "Sets", "Reps", "Weight (kg)", "Calories", "Volume (kg)"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        for (FitnessLog log : logs) {
            model.addRow(new Object[]{
                log.getSessionDate(), log.getExerciseName(),
                log.getSetsCompleted(), log.getRepsCompleted(),
                log.getWeightKg() > 0 ? log.getWeightKg() : "—",
                log.getCaloriesBurned() > 0 ? log.getCaloriesBurned() : "—",
                log.getTotalVolume() > 0 ? String.format("%.1f", log.getTotalVolume()) : "—"
            });
        }

        JTable table = new JTable(model);
        AppTheme.styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(AppTheme.BG_CARD);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(45, 48, 60)));

        // BMI card
        JPanel bmiCard = AppTheme.cardPanel();
        bmiCard.setLayout(new GridLayout(2, 3, 16, 8));
        bmiCard.add(makeStat("BMI", currentUser.getBMI() == 0 ? "N/A" : String.format("%.1f", currentUser.getBMI()), AppTheme.ACCENT_GREEN));
        bmiCard.add(makeStat("Category", currentUser.getBMICategory(), AppTheme.TEXT_PRIMARY));
        bmiCard.add(makeStat("Weight", currentUser.getWeight() > 0 ? currentUser.getWeight() + " kg" : "N/A", AppTheme.WARNING_AMBER));
        bmiCard.add(makeStat("Height", currentUser.getHeight() > 0 ? currentUser.getHeight() + " cm" : "N/A", AppTheme.INFO_BLUE));
        bmiCard.add(makeStat("Total Sessions", String.valueOf(fitnessLogDAO.getTotalSessionsByMember(currentUser.getUserID())), AppTheme.ACCENT_GREEN));
        bmiCard.add(makeStat("Total Calories", String.valueOf(fitnessLogDAO.getTotalCaloriesByMember(currentUser.getUserID())), AppTheme.WARNING_AMBER));

        panel.add(title,    BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setBackground(AppTheme.BG_DARK);
        center.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        center.add(bmiCard, BorderLayout.NORTH);
        center.add(scroll,  BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);

        return panel;
    }

    private JPanel makeStat(String label, String value, Color color) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 4));
        p.setBackground(AppTheme.BG_CARD);
        JLabel v = new JLabel(value, SwingConstants.CENTER);
        v.setForeground(color);
        v.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JLabel l = new JLabel(label, SwingConstants.CENTER);
        l.setForeground(AppTheme.TEXT_MUTED);
        l.setFont(AppTheme.FONT_SMALL);
        p.add(v); p.add(l);
        return p;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // EXERCISE LIBRARY
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildExerciseLibrary() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(AppTheme.BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("🏋 Exercise Library");
        title.setForeground(AppTheme.TEXT_PRIMARY);
        title.setFont(AppTheme.FONT_TITLE);

        // Filter bar
        JComboBox<String> filterCombo = AppTheme.styledComboBox();
        filterCombo.addItem("All Muscle Groups");
        for (String mg : new String[]{"Chest","Back","Legs","Arms","Shoulders","Core","Full Body"}) {
            filterCombo.addItem(mg);
        }

        List<Exercise> allExercises = workoutPlanDAO.getAllExercises();
        String[] cols = {"Exercise Name", "Muscle Group", "Equipment", "Description"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        for (Exercise ex : allExercises) {
            model.addRow(new Object[]{ex.getName(), ex.getMuscleGroup(), ex.getEquipment(), ex.getDescription()});
        }

        JTable table = new JTable(model);
        AppTheme.styleTable(table);
        table.getColumnModel().getColumn(3).setPreferredWidth(300);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(AppTheme.BG_CARD);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(45, 48, 60)));

        filterCombo.addActionListener(e -> {
            String selected = (String) filterCombo.getSelectedItem();
            model.setRowCount(0);
            List<Exercise> filtered = selected.equals("All Muscle Groups")
                ? allExercises
                : workoutPlanDAO.getExercisesByMuscleGroup(selected);
            for (Exercise ex : filtered) {
                model.addRow(new Object[]{ex.getName(), ex.getMuscleGroup(), ex.getEquipment(), ex.getDescription()});
            }
        });

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterBar.setBackground(AppTheme.BG_DARK);
        JLabel filterLbl = new JLabel("Filter by Muscle Group: ");
        filterLbl.setForeground(AppTheme.TEXT_SECONDARY);
        filterLbl.setFont(AppTheme.FONT_BODY);
        filterCombo.setPreferredSize(new Dimension(200, 36));
        filterBar.add(filterLbl);
        filterBar.add(filterCombo);

        panel.add(title,     BorderLayout.NORTH);
        panel.add(filterBar, BorderLayout.CENTER);
        panel.add(scroll,    BorderLayout.SOUTH);

        // Fix layout
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(AppTheme.BG_DARK);
        content.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        content.add(filterBar, BorderLayout.NORTH);
        content.add(scroll,    BorderLayout.CENTER);

        panel.removeAll();
        panel.setLayout(new BorderLayout(0, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        panel.add(title,   BorderLayout.NORTH);
        panel.add(content, BorderLayout.CENTER);

        return panel;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // MANAGE PLANS PANEL (Trainer/Admin)
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildManagePlansPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(AppTheme.BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("⚙ Manage Workout Plans");
        title.setForeground(AppTheme.TEXT_PRIMARY);
        title.setFont(AppTheme.FONT_TITLE);

        List<WorkoutPlan> plans = workoutPlanDAO.getPlansByTrainer(currentUser.getUserID());
        String[] cols = {"ID", "Plan Name", "Difficulty", "Duration (wks)", "Created"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (WorkoutPlan p : plans) {
            model.addRow(new Object[]{p.getPlanID(), p.getPlanName(), p.getDifficulty(), p.getDurationWeeks(), p.getCreatedDate()});
        }

        JTable table = new JTable(model);
        AppTheme.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(AppTheme.BG_CARD);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(45, 48, 60)));

        // Create Plan form
        JPanel form = AppTheme.cardPanel();
        form.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        JTextField nameField = AppTheme.styledTextField("Plan name");
        JTextArea  descArea  = new JTextArea(2, 20);
        descArea.setBackground(AppTheme.BG_INPUT);
        descArea.setForeground(AppTheme.TEXT_PRIMARY);
        descArea.setFont(AppTheme.FONT_BODY);
        descArea.setBorder(AppTheme.inputBorder());
        JComboBox<String> diffCombo = AppTheme.styledComboBox();
        diffCombo.addItem("beginner"); diffCombo.addItem("intermediate"); diffCombo.addItem("advanced");
        JTextField durationField = AppTheme.styledTextField("Weeks e.g. 4");

        JLabel formTitle = new JLabel("➕ Create New Plan");
        formTitle.setForeground(AppTheme.ACCENT_GREEN);
        formTitle.setFont(AppTheme.FONT_HEADING);
        gbc.gridx=0; gbc.gridy=0; gbc.gridwidth=2; form.add(formTitle, gbc);

        int row = 1;
        gbc.gridwidth = 1;
        addFormRow(form, gbc, row++, "Plan Name:",   nameField);
        addFormRow(form, gbc, row++, "Description:", new JScrollPane(descArea));
        addFormRow(form, gbc, row++, "Difficulty:",  diffCombo);
        addFormRow(form, gbc, row++, "Duration (weeks):", durationField);

        JButton createBtn = AppTheme.primaryButton("Create Plan");
        JButton deleteBtn = AppTheme.secondaryButton("Delete Selected");
        deleteBtn.setForeground(AppTheme.DANGER_RED);

        JLabel statusLbl = new JLabel(" ");
        statusLbl.setForeground(AppTheme.ACCENT_GREEN);
        statusLbl.setFont(AppTheme.FONT_BODY);

        createBtn.addActionListener(e -> {
            if (nameField.getText().trim().isEmpty()) { statusLbl.setText("Plan name is required."); return; }
            try {
                int weeks = Integer.parseInt(durationField.getText().trim());
                WorkoutPlan np = new WorkoutPlan(currentUser.getUserID(), nameField.getText().trim(),
                    descArea.getText().trim(), (String) diffCombo.getSelectedItem(), weeks);
                int id = workoutPlanDAO.createPlan(np);
                if (id > 0) {
                    statusLbl.setText("✓ Plan created (ID: " + id + ")!");
                    model.addRow(new Object[]{id, np.getPlanName(), np.getDifficulty(), np.getDurationWeeks(), "just now"});
                    nameField.setText(""); descArea.setText(""); durationField.setText("");
                } else { statusLbl.setText("✗ Failed to create plan."); }
            } catch (NumberFormatException ex) { statusLbl.setText("Duration must be a number."); }
        });

        deleteBtn.addActionListener(e -> {
            int selRow = table.getSelectedRow();
            if (selRow < 0) { JOptionPane.showMessageDialog(panel, "Select a plan to delete."); return; }
            int planID = (int) model.getValueAt(selRow, 0);
            int confirm = JOptionPane.showConfirmDialog(panel, "Delete this plan? This cannot be undone.", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                workoutPlanDAO.deletePlan(planID);
                model.removeRow(selRow);
                statusLbl.setText("✓ Plan deleted.");
            }
        });

        gbc.gridx=0; gbc.gridy=row; gbc.gridwidth=2; gbc.insets=new Insets(12,5,4,5);
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));
        btnRow.setBackground(AppTheme.BG_CARD);
        btnRow.add(createBtn); btnRow.add(deleteBtn);
        form.add(btnRow, gbc);
        gbc.gridy=++row; form.add(statusLbl, gbc);

        JPanel splitPanel = new JPanel(new GridLayout(1, 2, 16, 0));
        splitPanel.setBackground(AppTheme.BG_DARK);
        splitPanel.add(scroll);
        splitPanel.add(form);

        panel.add(title,      BorderLayout.NORTH);
        panel.add(splitPanel, BorderLayout.CENTER);

        return panel;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // ADMIN PANEL
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildAdminPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(AppTheme.BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("👥 User Management");
        title.setForeground(AppTheme.TEXT_PRIMARY);
        title.setFont(AppTheme.FONT_TITLE);

        dao.UserDAO userDAO = new dao.UserDAO();
        java.util.List<User> users = userDAO.getAllUsers();

        String[] cols = {"ID", "Name", "Email", "Role", "Joined", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (User u : users) {
            model.addRow(new Object[]{u.getUserID(), u.getFullName(), u.getEmail(), u.getRole(), u.getDateJoined(), u.getStatus()});
        }

        JTable table = new JTable(model);
        AppTheme.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(AppTheme.BG_CARD);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(45, 48, 60)));

        JButton deactivateBtn = AppTheme.secondaryButton("Deactivate Selected");
        deactivateBtn.setForeground(AppTheme.DANGER_RED);
        JLabel statusLbl = new JLabel(" ");
        statusLbl.setForeground(AppTheme.ACCENT_GREEN);
        statusLbl.setFont(AppTheme.FONT_BODY);

        deactivateBtn.addActionListener(e -> {
            int selRow = table.getSelectedRow();
            if (selRow < 0) { JOptionPane.showMessageDialog(panel, "Select a user to deactivate."); return; }
            int uid = (int) model.getValueAt(selRow, 0);
            if (uid == currentUser.getUserID()) { statusLbl.setText("Cannot deactivate your own account."); return; }
            boolean ok = userDAO.deactivateUser(uid);
            if (ok) { model.setValueAt("inactive", selRow, 5); statusLbl.setText("✓ User deactivated."); }
        });

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bottom.setBackground(AppTheme.BG_DARK);
        bottom.add(deactivateBtn);
        bottom.add(statusLbl);

        panel.add(title,  BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    // ── Utility: add a labelled field row to a GridBag form ──────────────────
    private void addFormRow(JPanel form, GridBagConstraints gbc, int row, String label, Component field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.3; gbc.insets = new Insets(5, 5, 5, 5);
        JLabel lbl = AppTheme.fieldLabel(label);
        lbl.setHorizontalAlignment(SwingConstants.RIGHT);
        form.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        form.add(field, gbc);
    }
}
