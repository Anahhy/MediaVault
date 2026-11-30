package mediavault.mediavault.controllers;


import mediavault.mediavault.dao.EventDAO;
import mediavault.mediavault.models.Event;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class AddEventController {

    @FXML private TextField artistField;
    @FXML private TextField venueField;
    @FXML private TextField cityField;
    @FXML private DatePicker eventDatePicker;
    @FXML private Label messageLabel;

    private final EventDAO eventDAO = new EventDAO();

    private int currentUserId;
    private String currentEmail;

    public void setCurrentUser(int id, String email) {
        currentUserId = id;
        currentEmail = email;
    }

    @FXML
    public void saveEvent() {

        String artist = artistField.getText().trim();
        String venue = venueField.getText().trim();
        String city = cityField.getText().trim();

        if (artist.isBlank() || venue.isBlank()
                || city.isBlank()
                || eventDatePicker.getValue() == null) {

            messageLabel.setText("Complete all fields.");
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
                messageLabel.setText("Concert added successfully!");
            } else {
                messageLabel.setText("Could not save concert.");
            }

        } catch (Exception e) {
            messageLabel.setText("Could not save concert.");
            e.printStackTrace();
        }
    }

    @FXML
    public void cancel() {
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
