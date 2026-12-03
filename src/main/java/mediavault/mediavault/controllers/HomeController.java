package mediavault.mediavault.controllers;

import mediavault.mediavault.dao.MediaDAO;
import mediavault.mediavault.dao.EventDAO;
import mediavault.mediavault.models.Media;
import mediavault.mediavault.models.Event;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Controller for the Home page (home.fxml).
 * Shows how many media items and upcoming events the user has, their most
 * recently added media and their upcoming events, with shortcuts to the
 * Library, Events and add forms.
 */
public class HomeController {

    @FXML private Label mediaCountLabel;
    @FXML private Label eventCountLabel;
    @FXML private ListView<String> recentMediaList;
    @FXML private ListView<String> upcomingEventsList;

    private final MediaDAO mediaDAO = new MediaDAO();
    private final EventDAO eventDAO = new EventDAO();

    private int currentUserId;
    private String currentEmail;

    /**
     * Stores the logged-in user and loads the dashboard.
     *
     * @param id    the id of the logged-in user
     * @param email the email of the logged-in user
     */
    public void setCurrentUser(int id, String email) {
        currentUserId = id;
        currentEmail = email;
        loadDashboard();
    }

    /**
     * Fills in the item and event counts, the recent media list and the
     * upcoming events list.
     */
    private void loadDashboard() {
        try {
            var media = mediaDAO.getAllMedia(currentUserId);
            var events = eventDAO.getUpcomingEvents(currentUserId);

            mediaCountLabel.setText(media.size() + " Items");
            eventCountLabel.setText(events.size() + " Events");

            recentMediaList.getItems().clear();
            upcomingEventsList.getItems().clear();

            for (Media item :
                    mediaDAO.getRecentMedia(currentUserId)) {

                recentMediaList.getItems().add(
                        item.getTitle() + " (" + item.getType() + ")"
                );
            }

            for (Event event : events) {
                upcomingEventsList.getItems().add(
                        event.getEventDate() + " - "
                                + event.getArtist() + " at "
                                + event.getVenue()
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Handles the button that opens the Library page.
     */
    @FXML
    public void openLibrary() {
        navigate("showLibrary");
    }

    /**
     * Handles the button that opens the Events page.
     */
    @FXML
    public void openEvents() {
        navigate("showEvents");
    }

    /**
     * Reloads the main window for the current user and shows the requested page.
     *
     * @param destination "showLibrary" for the Library page, anything else
     *                    for the Events page
     */
    private void navigate(String destination) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/mediavault/mediavault/main.fxml"
                    )
            );

            Parent root = loader.load();

            MainController controller = loader.getController();

            controller.setCurrentUser(currentUserId, currentEmail);

            if (destination.equals("showLibrary")) {
                controller.showLibrary();
            } else {
                controller.showEvents();
            }

            Stage stage = (Stage) recentMediaList.getScene().getWindow();
            stage.setScene(new Scene(root));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Handles the Add Media button. Opens the add-media form.
     */
    @FXML
    public void openAddMedia() {
        openForm("add-media.fxml", true);
    }

    /**
     * Handles the Add Event button. Opens the add-event form.
     */
    @FXML
    public void openAddEvent() {
        openForm("add-event.fxml", false);
    }

    /**
     * Loads an add form and shows it for the current user.
     *
     * @param filename  the FXML file of the form to open
     * @param mediaForm true for the add-media form, false for the add-event form
     */
    private void openForm(String filename, boolean mediaForm) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/mediavault/mediavault/" + filename
                    )
            );

            Parent root = loader.load();

            if (mediaForm) {
                AddMediaController controller =
                        loader.getController();

                controller.setCurrentUser(
                        currentUserId, currentEmail
                );

            } else {
                AddEventController controller =
                        loader.getController();

                controller.setCurrentUser(
                        currentUserId, currentEmail
                );
            }

            Stage stage = (Stage) recentMediaList.getScene().getWindow();
            stage.setScene(new Scene(root));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}