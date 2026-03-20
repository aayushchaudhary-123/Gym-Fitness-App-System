import controller.LoginController;
import view.LoginPanel;

import javax.swing.*;
import java.awt.*;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║          GYM FITNESS APP SYSTEM — Main Entry Point           ║
 * ║  Course  : CIS096-1 Principles of Programming & Data Struct  ║
 * ║  Student : Aayush Chaudhary | ID: 2602412455                 ║
 * ║  IDE     : Eclipse IDE | DB: MySQL Workbench 8.0             ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * HOW TO RUN IN ECLIPSE:
 * 1. Right-click project → Build Path → Add External JARs
 *    → Select mysql-connector-j-8.x.x.jar (in /lib folder)
 * 2. Make sure MySQL is running (via XAMPP / MySQL Workbench)
 * 3. Run gym_fitness_db.sql in MySQL Workbench to create the DB
 * 4. Set your MySQL password in database/DatabaseConnection.java
 * 5. Right-click GymApp.java → Run As → Java Application
 *
 * DEFAULT TEST ACCOUNTS (from seed data):
 *   Admin  : admin@gymapp.com   / Admin@123
 *   Trainer: trainer@gymapp.com / Trainer@123
 *   Member : member@gymapp.com  / Member@123
 */

public class GymApp {

    public static void main(String[] args) {

        // ── 1. Apply System Look & Feel for better native rendering ────────
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Fall back to default L&F if system L&F is unavailable
            System.out.println("[App] Using default Look and Feel.");
        }

        // ── 2. Override default UI defaults for consistent dark theme ──────
        UIManager.put("OptionPane.background",       new Color(28, 30, 38));
        UIManager.put("Panel.background",            new Color(28, 30, 38));
        UIManager.put("OptionPane.messageForeground",Color.WHITE);

        // ── 3. Launch on Event Dispatch Thread (Swing thread safety) ──────
        SwingUtilities.invokeLater(() -> {

            // Create the controller (wires up UserDAO)
            LoginController loginController = new LoginController();

            // Create the login window
            JFrame loginFrame = new JFrame("Gym Fitness App — Login");
            loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            loginFrame.setSize(480, 650);
            loginFrame.setMinimumSize(new Dimension(420, 580));
            loginFrame.setLocationRelativeTo(null);   // Centre on screen
            loginFrame.setResizable(false);

            // Add the login panel
            loginFrame.add(new LoginPanel(loginController));

            // Give the controller a reference to the frame (for disposal on login)
            loginController.setFrame(loginFrame);

            loginFrame.setVisible(true);

            System.out.println("[App] Gym Fitness App started successfully.");
        });
    }
}
