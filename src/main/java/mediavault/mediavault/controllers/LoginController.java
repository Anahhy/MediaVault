package mediavault.mediavault.controllers;

import mediavault.mediavault.dao.UserDAO;
import mediavault.mediavault.models.User;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    public void login() {
        try {
            User user = userDAO.login(
                    emailField.getText().trim(),
                    passwordField.getText()
            );

            if (user == null) {
                messageLabel.setText("Invalid email or password.");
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
            messageLabel.setText("Login failed.");
            e.printStackTrace();
        }
    }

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
