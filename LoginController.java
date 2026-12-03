package mediavault.mediavault.controllers;

import mediavault.mediavault.dao.UserDAO;
import mediavault.mediavault.models.User;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

/**
 * Controller for the login screen (login.fxml).
 * Checks the entered credentials and opens the main window on success.
 */
public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private final UserDAO userDAO = new UserDAO();

    /**
     * Handles the Log In button. Validates the email and password through
     * UserDAO; on success loads main.fxml and passes it the logged-in user,
     * otherwise shows an error message.
     */
    @FXML
    public void login() {
        try {
            User user = userDAO.login(
                    emailField.getText().trim(),
                    passwordField.getText()
            );

            if (user == null) {
                errorLabel.setText("Invalid email or password.");
                return;
            }

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/mediavault/mediavault/main.fxml"
                    )
            );

            Parent root = loader.load();

            MainController controller = loader.getController();

            controller.setCurrentUser(
                    user.getId(),
                    user.getEmail()
            );

            Stage stage = (Stage) emailField.getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle("Media Vault");

        } catch (Exception e) {
            errorLabel.setText("Login failed.");
            e.printStackTrace();
        }
    }

    /**
     * Handles the Register link. Switches the window to the register screen.
     */
    @FXML
    public void openRegister() {
        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource(
                            "/mediavault/mediavault/register.fxml"
                    )
            );

            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(new Scene(root));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}