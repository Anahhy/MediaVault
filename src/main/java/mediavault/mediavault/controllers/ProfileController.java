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

/**
 * Controller for the Profile page (profile.fxml).
 * Shows the user's email and lets them log out or permanently delete
 * their account.
 */
public class ProfileController {

    @FXML private Label emailLabel;

    private final UserDAO userDAO = new UserDAO();

    private int currentUserId;
    private String currentEmail;

    /**
     * Stores the logged-in user and shows their email.
     *
     * @param id    the id of the logged-in user
     * @param email the email of the logged-in user
     */
    public void setCurrentUser(int id, String email) {
        currentUserId = id;
        currentEmail = email;

        emailLabel.setText(email);
    }

    /**
     * Handles the Log Out button. Returns to the login screen.
     */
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

    /**
     * Handles the Delete Account button. Asks for confirmation, deletes the
     * user's account and their media and events through UserDAO, then returns
     * to the login screen.
     */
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