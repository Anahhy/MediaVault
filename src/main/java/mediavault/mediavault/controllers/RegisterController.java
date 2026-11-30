
package mediavault.mediavault.controllers;

import mediavault.mediavault.dao.UserDAO;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class RegisterController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label messageLabel;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    public void register() {

        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirm = confirmPasswordField.getText();

        if (email.isBlank() || password.isBlank()
                || confirm.isBlank()) {
            messageLabel.setText("Complete all fields.");
            return;
        }

        if (!password.equals(confirm)) {
            messageLabel.setText("Passwords do not match.");
            return;
        }

        try {
            boolean success = userDAO.register("", email, password);

            if (success) {
                messageLabel.setText(
                        "Account created! Please log in."
                );
            } else {
                messageLabel.setText(
                        "An account with this email already exists."
                );
            }

        } catch (Exception e) {
            messageLabel.setText("Registration error.");
            e.printStackTrace();
        }
    }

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

    @FXML
    public void openLogin() {
        backToLogin();
    }
}

