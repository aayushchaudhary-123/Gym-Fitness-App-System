package controller;

import dao.UserDAO;
import model.User;
import view.LoginPanel;
import view.MainDashboard;

import javax.swing.*;

/**
 * LoginController.java — Handles login and registration logic.
 * Acts as the bridge between LoginPanel (View) and UserDAO (Model).
 *
 * Author : Aayush Chaudhary | Student ID: 2602412455
 * Course : CIS096-1
 */
public class LoginController {

    private final UserDAO userDAO;
    private JFrame frame;   // Reference to the login JFrame (to dispose on success)

    public LoginController() {
        this.userDAO = new UserDAO();
    }

    /**
     * Sets the JFrame reference so we can dispose it after successful login.
     */
    public void setFrame(JFrame frame) {
        this.frame = frame;
    }

    /**
     * Attempts to authenticate the user.
     *
     * @param email    Email entered by user
     * @param password Plain-text password entered by user
     * @return Authenticated User object, or null if credentials are wrong
     */
    public User login(String email, String password) {
        return userDAO.login(email, password);
    }

    /**
     * Registers a new user account.
     *
     * @param user User object with registration details
     * @return true if registration succeeded; false if email already exists
     */
    public boolean register(User user) {
        return userDAO.register(user);
    }

    /**
     * Called by LoginPanel after a successful login.
     * Disposes the login window and opens the main dashboard.
     *
     * @param user The authenticated user
     */
    public void onLoginSuccess(User user) {
        if (frame != null) frame.dispose();

        // Open main dashboard on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new MainDashboard(user));
    }
}


