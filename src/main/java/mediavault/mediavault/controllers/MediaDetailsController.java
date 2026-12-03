package mediavault.mediavault.controllers;

import mediavault.mediavault.dao.MediaDAO;
import mediavault.mediavault.models.Media;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

/**
 * Controller for the media details screen (media-details.fxml).
 * Shows every field of one media item and lets the user delete it or go
 * back to the library.
 */
public class MediaDetailsController {

    @FXML private Label titleLabel;
    @FXML private Label typeLabel;
    @FXML private Label genreLabel;
    @FXML private Label platformLabel;
    @FXML private Label statusLabel;
    @FXML private Label yearLabel;
    @FXML private TextArea notesArea;

    private final MediaDAO mediaDAO = new MediaDAO();

    private int mediaId;
    private int currentUserId;
    private String currentEmail;

    /**
     * Loads one media item and shows its details. Empty fields are shown as
     * "Not specified".
     *
     * @param id     the id of the media item to show
     * @param userId the id of the logged-in user
     * @param email  the email of the logged-in user
     */
    public void setMedia(int id, int userId, String email) {

        mediaId = id;
        currentUserId = userId;
        currentEmail = email;

        try {
            Media media = mediaDAO.getMediaById(id, userId);

            if (media == null) {
                titleLabel.setText("Media not found.");
                return;
            }

            titleLabel.setText(media.getTitle());
            typeLabel.setText(value(media.getType()));
            genreLabel.setText(value(media.getGenre()));
            platformLabel.setText(value(media.getPlatform()));
            statusLabel.setText(value(media.getStatus()));

            yearLabel.setText(
                    media.getReleaseYear() == null
                            ? "Not specified"
                            : media.getReleaseYear().toString()
            );

            notesArea.setText(value(media.getNotes()));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Returns the text to display for a field, or "Not specified" if it is empty.
     *
     * @param text the field value, which may be null
     * @return the text, or "Not specified" if it is null or blank
     */
    private String value(String text) {
        return text == null || text.isBlank()
                ? "Not specified"
                : text;
    }

    /**
     * Handles the Back button. Returns to the library page.
     */
    @FXML
    public void goBack() {
        returnToLibrary();
    }

    /**
     * Handles the Delete button. Asks for confirmation, deletes the item
     * through MediaDAO, then returns to the library page.
     */
    @FXML
    public void deleteMedia() {

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Delete this media item?",
                ButtonType.OK,
                ButtonType.CANCEL
        );

        alert.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {
                try {
                    mediaDAO.deleteMedia(mediaId, currentUserId);
                    returnToLibrary();

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    /**
     * Reloads the main window for the current user and shows the library page.
     */
    private void returnToLibrary() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/mediavault/mediavault/main.fxml"
                    )
            );

            Parent root = loader.load();

            MainController controller = loader.getController();

            controller.setCurrentUser(currentUserId, currentEmail);
            controller.showLibrary();

            Stage stage = (Stage) titleLabel.getScene().getWindow();
            stage.setScene(new Scene(root));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}