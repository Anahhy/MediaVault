package mediavault.mediavault.controllers;

import mediavault.mediavault.dao.UserDAO;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class ProfileController {

    @FXML private Label emailLabel;

    private final UserDAO userDAO = new UserDAO();

    private int currentUserId;
    private String currentEmail;

    public void setCurrentUser(int id, String email) {
        currentUserId = id;
        currentEmail = email;

        emailLabel.setText(email);
    }

    @FXML
    public void logout() {

        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource(
                            "/mediavault/mediavault/login.fxml"
                    )
            );

            Stage stage = (Stage) emailLabel.getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle("Media Vault - Login");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void deleteAccount() {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Delete Account");
        alert.setHeaderText("Permanently delete your account?");
        alert.setContentText(
                "Your account, media, and concerts will be deleted."
        );

        alert.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {

                try {
                    boolean deleted = userDAO.deleteUser(currentUserId);

                    if (deleted) {
                        logout();
                    } else {
                        new Alert(
                                Alert.AlertType.ERROR,
                                "Could not delete account."
                        ).showAndWait();
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }
}
