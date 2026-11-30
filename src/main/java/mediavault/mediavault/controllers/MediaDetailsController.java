
package mediavault.mediavault.controllers;

import mediavault.mediavault.dao.MediaDAO;
import mediavault.mediavault.models.Media;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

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

    private String value(String text) {
        return text == null || text.isBlank()
                ? "Not specified"
                : text;
    }

    @FXML
    public void goBack() {
        returnToLibrary();
    }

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


