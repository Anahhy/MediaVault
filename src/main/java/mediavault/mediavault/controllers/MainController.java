
package mediavault.mediavault.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class MainController {

    @FXML
    private StackPane contentArea;

    private int currentUserId;
    private String currentEmail;

    public void setCurrentUser(int id, String email) {
        currentUserId = id;
        currentEmail = email;
        showHome();
    }

    private void loadPage(String page) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/mediavault/mediavault/" + page + ".fxml"
                    )
            );

            Node view = loader.load();
            Object controller = loader.getController();

            if (controller instanceof HomeController c) {
                c.setCurrentUser(currentUserId, currentEmail);
            } else if (controller instanceof LibraryController c) {
                c.setCurrentUser(currentUserId, currentEmail);
            } else if (controller instanceof EventsController c) {
                c.setCurrentUser(currentUserId, currentEmail);
            } else if (controller instanceof ProfileController c) {
                c.setCurrentUser(currentUserId, currentEmail);
            }

            contentArea.getChildren().setAll(view);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void showHome() {
        loadPage("home");
    }

    @FXML
    public void showLibrary() {
        loadPage("library");
    }

    @FXML
    public void showEvents() {
        loadPage("events");
    }

    @FXML
    public void showProfile() {
        loadPage("profile");
    }

    @FXML
    public void logout() {
        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource(
                            "/mediavault/mediavault/login.fxml"
                    )
            );

            Stage stage = (Stage) contentArea.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("MediaVault - Login");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}


