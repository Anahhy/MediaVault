package mediavault.mediavault.controllers;


import mediavault.mediavault.dao.EventDAO;
import mediavault.mediavault.models.Event;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

/**
 * Controller for the "add concert" screen (add-event.fxml).
 * Validates the form, saves a new concert through EventDAO, and returns to
 * the events page once the concert has been saved.
 */
public class AddEventController {

    @FXML private TextField artistField;
    @FXML private TextField venueField;
    @FXML private TextField cityField;
    @FXML private DatePicker eventDatePicker;
    @FXML private Label errorLabel;

    private final EventDAO eventDAO = new EventDAO();

    private int currentUserId;
    private String currentEmail;

    /**
     * Stores the logged-in user so new concerts are saved under their account.
     *
     * @param id    the id of the logged-in user
     * @param email the email of the logged-in user
     */
    public void setCurrentUser(int id, String email) {
        currentUserId = id;
        currentEmail = email;
    }

    /**
     * Handles the Save button. Checks that every field is filled in, saves
     * the concert through EventDAO, and returns to the events page on
     * success. If anything fails, an error message is shown instead.
     */
    @FXML
    public void saveEvent() {

        String artist = artistField.getText().trim();
        String venue = venueField.getText().trim();
        String city = cityField.getText().trim();

        if (artist.isBlank() || venue.isBlank()
                || city.isBlank()
                || eventDatePicker.getValue() == null) {

            errorLabel.setText("Complete all fields.");
            return;
        }

        Event event = new Event(
                0,
                currentUserId,
                artist,
                venue,
                city,
                eventDatePicker.getValue()
        );

        try {
            if (eventDAO.addEvent(event)) {
                returnToEvents();
            } else {
                errorLabel.setText("Could not save concert.");
            }

        } catch (Exception e) {
            errorLabel.setText("Could not save concert.");
            e.printStackTrace();
        }
    }

    /**
     * Handles the Cancel button. Returns to the events page without saving.
     */
    @FXML
    public void cancel() {
        returnToEvents();
    }

    /**
     * Reloads the main window for the current user and shows the events page.
     */
    private void returnToEvents() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/mediavault/mediavault/main.fxml"
                    )
            );

            Parent root = loader.load();

            MainController controller = loader.getController();

            controller.setCurrentUser(currentUserId, currentEmail);
            controller.showEvents();

            Stage stage = (Stage) artistField.getScene().getWindow();
            stage.setScene(new Scene(root));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}