package mediavault.mediavault.controllers;

import mediavault.mediavault.dao.UserDAO;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

/**
 * Controller for the register screen (register.fxml).
 * Validates the form and creates a new account through UserDAO.
 */
public class RegisterController {

    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label errorLabel;

    private final UserDAO userDAO = new UserDAO();

    /**
     * Handles the Create Account button. Checks that the required fields
     * are filled in and the passwords match, then saves the new user and
     * shows the result in the message label.
     */
    @FXML
    public void register() {

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirm = confirmPasswordField.getText();

        if (email.isBlank() || password.isBlank()
                || confirm.isBlank()) {
            errorLabel.setText("Complete all fields.");
            return;
        }

        if (!password.equals(confirm)) {
            errorLabel.setText("Passwords do not match.");
            return;
        }

        try {
            boolean success = userDAO.register(name, email, password);

            if (success) {
                errorLabel.setText(
                        "Account created! Please log in."
                );
            } else {
                errorLabel.setText(
                        "An account with this email already exists."
                );
            }

        } catch (Exception e) {
            errorLabel.setText("Registration error.");
            e.printStackTrace();
        }
    }

    /**
     * Handles the Log In link. Switches the window back to the login screen.
     */
    @FXML
    public void backToLogin() {
        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource(
                            "/mediavault/mediavault/login.fxml"
                    )
            );

            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(new Scene(root));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Alias for backToLogin(), kept for compatibility with any FXML that
     * still references this handler name.
     */
    @FXML
    public void openLogin() {
        backToLogin();
    }
}