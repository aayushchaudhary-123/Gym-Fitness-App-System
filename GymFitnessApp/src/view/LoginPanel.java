package view;

import controller.LoginController;
import model.User;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

/**
 * LoginPanel.java — Login and Registration screen.
 * Dark themed, shows either Login or Register form via tab toggle.
 *
 * Author : Aayush Chaudhary | Student ID: 2602412455
 */
public class LoginPanel extends JPanel {

    // ── Controller ────────────────────────────────────────────────────────────
    private final LoginController loginController;

    // ── Login Fields ──────────────────────────────────────────────────────────
    private JTextField     loginEmailField;
    private JPasswordField loginPasswordField;
    private JLabel         loginErrorLabel;

    // ── Register Fields ───────────────────────────────────────────────────────
    private JTextField     regFirstNameField;
    private JTextField     regLastNameField;
    private JTextField     regEmailField;
    private JPasswordField regPasswordField;
    private JPasswordField regConfirmPasswordField;
    private JComboBox<String> regRoleCombo;
    private JTextField     regWeightField;
    private JTextField     regHeightField;
    private JLabel         regErrorLabel;

    // ── Toggle Panels ─────────────────────────────────────────────────────────
    private JPanel loginForm;
    private JPanel registerForm;
    private JButton loginTabBtn;
    private JButton registerTabBtn;

    public LoginPanel(LoginController loginController) {
        this.loginController = loginController;
        initUI();
    }

    private void initUI() {
        setLayout(new GridBagLayout());
        setBackground(AppTheme.BG_DARK);

        // Outer card
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(AppTheme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(50, 55, 70), 1),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));
        card.setPreferredSize(new Dimension(460, 600));

        // ── Header ─────────────────────────────────────────────────────────
        JPanel header = buildHeader();

        // ── Tab Toggle ─────────────────────────────────────────────────────
        JPanel tabBar = buildTabBar();

        // ── Forms ──────────────────────────────────────────────────────────
        loginForm    = buildLoginForm();
        registerForm = buildRegisterForm();

        JPanel formContainer = new JPanel(new CardLayout());
        formContainer.setBackground(AppTheme.BG_CARD);
        formContainer.add(loginForm, "LOGIN");
        formContainer.add(registerForm, "REGISTER");

        // Store reference to switch forms
        card.putClientProperty("formContainer", formContainer);

        card.add(header,       BorderLayout.NORTH);
        card.add(tabBar,       BorderLayout.CENTER);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(AppTheme.BG_CARD);
        wrapper.add(tabBar,        BorderLayout.NORTH);
        wrapper.add(formContainer, BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(AppTheme.BG_CARD);
        body.add(header,  BorderLayout.NORTH);
        body.add(wrapper, BorderLayout.CENTER);

        card.removeAll();
        card.add(body, BorderLayout.CENTER);

        // Tab switching logic
        loginTabBtn.addActionListener(e -> {
            CardLayout cl = (CardLayout) formContainer.getLayout();
            cl.show(formContainer, "LOGIN");
            setTabActive(loginTabBtn, registerTabBtn);
            clearErrors();
        });
        registerTabBtn.addActionListener(e -> {
            CardLayout cl = (CardLayout) formContainer.getLayout();
            cl.show(formContainer, "REGISTER");
            setTabActive(registerTabBtn, loginTabBtn);
            clearErrors();
        });

        add(card);
    }

    // ── Header (Logo + App Name) ──────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.BG_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(32, 24, 16, 24));

        JLabel logo = new JLabel("💪", SwingConstants.CENTER);
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));

        JLabel appName = new JLabel("GYM FITNESS APP", SwingConstants.CENTER);
        appName.setForeground(AppTheme.ACCENT_GREEN);
        appName.setFont(AppTheme.FONT_TITLE);

        JLabel tagline = new JLabel("Track · Train · Transform", SwingConstants.CENTER);
        tagline.setForeground(AppTheme.TEXT_MUTED);
        tagline.setFont(AppTheme.FONT_SMALL);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        textPanel.setBackground(AppTheme.BG_DARK);
        textPanel.add(appName);
        textPanel.add(tagline);

        header.add(logo,      BorderLayout.NORTH);
        header.add(textPanel, BorderLayout.CENTER);
        return header;
    }

    // ── Tab Bar (Login / Register) ────────────────────────────────────────────
    private JPanel buildTabBar() {
        loginTabBtn    = new JButton("Login");
        registerTabBtn = new JButton("Register");

        styleTabButton(loginTabBtn);
        styleTabButton(registerTabBtn);
        setTabActive(loginTabBtn, registerTabBtn);   // Login active by default

        JPanel tabBar = new JPanel(new GridLayout(1, 2));
        tabBar.setBackground(AppTheme.BG_DARK);
        tabBar.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, AppTheme.ACCENT_GREEN));
        tabBar.add(loginTabBtn);
        tabBar.add(registerTabBtn);
        tabBar.setPreferredSize(new Dimension(0, 44));
        return tabBar;
    }

    private void styleTabButton(JButton btn) {
        btn.setBackground(AppTheme.BG_DARK);
        btn.setForeground(AppTheme.TEXT_MUTED);
        btn.setFont(AppTheme.FONT_SUBHEAD);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void setTabActive(JButton active, JButton inactive) {
        active.setForeground(AppTheme.ACCENT_GREEN);
        active.setBackground(new Color(35, 37, 48));
        inactive.setForeground(AppTheme.TEXT_MUTED);
        inactive.setBackground(AppTheme.BG_DARK);
    }

    // ── Login Form ────────────────────────────────────────────────────────────
    private JPanel buildLoginForm() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(AppTheme.BG_CARD);
        form.setBorder(BorderFactory.createEmptyBorder(24, 32, 32, 32));

        loginEmailField    = AppTheme.styledTextField("Email");
        loginPasswordField = AppTheme.styledPasswordField();
        loginErrorLabel    = new JLabel(" ");
        loginErrorLabel.setForeground(AppTheme.DANGER_RED);
        loginErrorLabel.setFont(AppTheme.FONT_SMALL);

        JButton loginBtn = AppTheme.primaryButton("Login");
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        loginBtn.addActionListener(e -> performLogin());
        loginPasswordField.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) performLogin();
            }
        });

        form.add(AppTheme.fieldLabel("Email Address"));
        form.add(Box.createRigidArea(new Dimension(0, 4)));
        form.add(loginEmailField);
        form.add(Box.createRigidArea(new Dimension(0, 14)));
        form.add(AppTheme.fieldLabel("Password"));
        form.add(Box.createRigidArea(new Dimension(0, 4)));
        form.add(loginPasswordField);
        form.add(Box.createRigidArea(new Dimension(0, 8)));
        form.add(loginErrorLabel);
        form.add(Box.createRigidArea(new Dimension(0, 12)));
        form.add(loginBtn);
        form.add(Box.createRigidArea(new Dimension(0, 16)));

        // Test credentials hint
        JLabel hint = new JLabel("<html><center><span style='color:#6a6e85'>Test: admin@gymapp.com / Admin@123</span></center></html>");
        hint.setFont(AppTheme.FONT_SMALL);
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);
        form.add(hint);

        return form;
    }

    // ── Register Form ─────────────────────────────────────────────────────────
    private JPanel buildRegisterForm() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(AppTheme.BG_CARD);
        form.setBorder(BorderFactory.createEmptyBorder(20, 32, 24, 32));

        regFirstNameField       = AppTheme.styledTextField("");
        regLastNameField        = AppTheme.styledTextField("");
        regEmailField           = AppTheme.styledTextField("");
        regPasswordField        = AppTheme.styledPasswordField();
        regConfirmPasswordField = AppTheme.styledPasswordField();
        regRoleCombo            = AppTheme.styledComboBox();
        regRoleCombo.addItem("member");
        regRoleCombo.addItem("trainer");
        regWeightField = AppTheme.styledTextField("e.g. 70.5");
        regHeightField = AppTheme.styledTextField("e.g. 175");
        regErrorLabel  = new JLabel(" ");
        regErrorLabel.setForeground(AppTheme.DANGER_RED);
        regErrorLabel.setFont(AppTheme.FONT_SMALL);

        JButton registerBtn = AppTheme.primaryButton("Create Account");
        registerBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        registerBtn.addActionListener(e -> performRegister());

        // Two-column name row
        JPanel nameRow = new JPanel(new GridLayout(1, 2, 10, 0));
        nameRow.setBackground(AppTheme.BG_CARD);
        nameRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        nameRow.add(regFirstNameField);
        nameRow.add(regLastNameField);

        JPanel nameLabels = new JPanel(new GridLayout(1, 2, 10, 0));
        nameLabels.setBackground(AppTheme.BG_CARD);
        nameLabels.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));
        nameLabels.add(AppTheme.fieldLabel("First Name"));
        nameLabels.add(AppTheme.fieldLabel("Last Name"));

        JPanel statsRow = new JPanel(new GridLayout(1, 2, 10, 0));
        statsRow.setBackground(AppTheme.BG_CARD);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        statsRow.add(regWeightField);
        statsRow.add(regHeightField);

        JPanel statsLabels = new JPanel(new GridLayout(1, 2, 10, 0));
        statsLabels.setBackground(AppTheme.BG_CARD);
        statsLabels.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));
        statsLabels.add(AppTheme.fieldLabel("Weight (kg) — optional"));
        statsLabels.add(AppTheme.fieldLabel("Height (cm) — optional"));

        form.add(nameLabels);
        form.add(Box.createRigidArea(new Dimension(0, 3)));
        form.add(nameRow);
        form.add(Box.createRigidArea(new Dimension(0, 10)));
        form.add(AppTheme.fieldLabel("Email Address"));
        form.add(Box.createRigidArea(new Dimension(0, 3)));
        form.add(regEmailField);
        form.add(Box.createRigidArea(new Dimension(0, 10)));
        form.add(AppTheme.fieldLabel("Password (min 6 characters)"));
        form.add(Box.createRigidArea(new Dimension(0, 3)));
        form.add(regPasswordField);
        form.add(Box.createRigidArea(new Dimension(0, 10)));
        form.add(AppTheme.fieldLabel("Confirm Password"));
        form.add(Box.createRigidArea(new Dimension(0, 3)));
        form.add(regConfirmPasswordField);
        form.add(Box.createRigidArea(new Dimension(0, 10)));
        form.add(AppTheme.fieldLabel("Role"));
        form.add(Box.createRigidArea(new Dimension(0, 3)));
        form.add(regRoleCombo);
        form.add(Box.createRigidArea(new Dimension(0, 10)));
        form.add(statsLabels);
        form.add(Box.createRigidArea(new Dimension(0, 3)));
        form.add(statsRow);
        form.add(Box.createRigidArea(new Dimension(0, 8)));
        form.add(regErrorLabel);
        form.add(Box.createRigidArea(new Dimension(0, 8)));
        form.add(registerBtn);

        return form;
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    private void performLogin() {
        String email = loginEmailField.getText().trim();
        String pass  = new String(loginPasswordField.getPassword());

        if (email.isEmpty() || pass.isEmpty()) {
            loginErrorLabel.setText("Please enter email and password.");
            return;
        }

        User user = loginController.login(email, pass);
        if (user != null) {
            loginErrorLabel.setText(" ");
            loginController.onLoginSuccess(user);
        } else {
            loginErrorLabel.setText("Invalid email or password. Please try again.");
        }
    }

    private void performRegister() {
        String firstName = regFirstNameField.getText().trim();
        String lastName  = regLastNameField.getText().trim();
        String email     = regEmailField.getText().trim();
        String pass      = new String(regPasswordField.getPassword());
        String confirm   = new String(regConfirmPasswordField.getPassword());
        String role      = (String) regRoleCombo.getSelectedItem();

        // Validation
        if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            regErrorLabel.setText("All fields (except stats) are required.");
            return;
        }
        if (!email.contains("@") || !email.contains(".")) {
            regErrorLabel.setText("Please enter a valid email address.");
            return;
        }
        if (pass.length() < 6) {
            regErrorLabel.setText("Password must be at least 6 characters.");
            return;
        }
        if (!pass.equals(confirm)) {
            regErrorLabel.setText("Passwords do not match.");
            return;
        }

        User newUser = new User(firstName, lastName, email, pass, role);
        try {
            newUser.setWeight(regWeightField.getText().isEmpty() ? 0 : Double.parseDouble(regWeightField.getText()));
            newUser.setHeight(regHeightField.getText().isEmpty() ? 0 : Double.parseDouble(regHeightField.getText()));
        } catch (NumberFormatException ex) {
            regErrorLabel.setText("Weight and Height must be numbers.");
            return;
        }

        boolean success = loginController.register(newUser);
        if (success) {
            JOptionPane.showMessageDialog(this,
                "Account created successfully! You can now log in.",
                "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
            loginTabBtn.doClick();
            loginEmailField.setText(email);
        } else {
            regErrorLabel.setText("Email already registered. Please use a different email.");
        }
    }

    private void clearErrors() {
        loginErrorLabel.setText(" ");
        regErrorLabel.setText(" ");
    }
}



