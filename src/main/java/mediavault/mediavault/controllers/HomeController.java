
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

public class HomeController {

    @FXML private Label mediaCountLabel;
    @FXML private Label eventCountLabel;
    @FXML private ListView<String> recentMediaList;
    @FXML private ListView<String> upcomingEventsList;

    private final MediaDAO mediaDAO = new MediaDAO();
    private final EventDAO eventDAO = new EventDAO();

    private int currentUserId;
    private String currentEmail;

    public void setCurrentUser(int id, String email) {
        currentUserId = id;
        currentEmail = email;
        loadDashboard();
    }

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

    @FXML
    public void openLibrary() {
        navigate("showLibrary");
    }

    @FXML
    public void openEvents() {
        navigate("showEvents");
    }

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

    @FXML
    public void openAddMedia() {
        openForm("add-media.fxml", true);
    }

    @FXML
    public void openAddEvent() {
        openForm("add-event.fxml", false);
    }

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

