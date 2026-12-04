package mediavault.mediavault.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Controller for the main window (main.fxml): the sidebar and the content area.
 * Swaps the Home, Library, Events and Profile pages into the content area
 * and handles logging out.
 */
public class MainController {

    @FXML
    private StackPane contentArea;

    private int currentUserId;
    private String currentEmail;

    /**
     * Stores the logged-in user, passes it on to each page that is loaded,
     * and shows the Home page.
     *
     * @param id    the id of the logged-in user
     * @param email the email of the logged-in user
     */
    public void setCurrentUser(int id, String email) {
        currentUserId = id;
        currentEmail = email;
        showHome();
    }

    /**
     * Loads one of the page FXML files into the content area and gives its
     * controller the current user.
     *
     * @param page the name of the FXML file, without the .fxml extension
     */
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

    /**
     * Handles the Home sidebar button. Shows the Home page.
     */
    @FXML
    public void showHome() {
        loadPage("home");
    }

    /**
     * Handles the My Library sidebar button. Shows the Library page.
     */
    @FXML
    public void showLibrary() {
        loadPage("library");
    }

    /**
     * Handles the Artists &amp; Concerts sidebar button. Shows the Events page.
     */
    @FXML
    public void showEvents() {
        loadPage("events");
    }

    /**
     * Handles the Profile sidebar button. Shows the Profile page.
     */
    @FXML
    public void showProfile() {
        loadPage("profile");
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

            Stage stage = (Stage) contentArea.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("MediaVault - Login");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}