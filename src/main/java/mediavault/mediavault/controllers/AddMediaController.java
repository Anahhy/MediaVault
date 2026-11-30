package mediavault.mediavault.controllers;

import mediavault.mediavault.dao.MediaDAO;
import mediavault.mediavault.models.Media;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class AddMediaController {

    @FXML private TextField titleField;
    @FXML private ComboBox<String> typeComboBox;
    @FXML private TextField genreField;
    @FXML private TextField platformField;
    @FXML private ComboBox<String> statusComboBox;
    @FXML private TextField releaseYearField;
    @FXML private TextArea notesArea;
    @FXML private Label messageLabel;

    private final MediaDAO mediaDAO = new MediaDAO();

    private int currentUserId;
    private String currentEmail;

    public void setCurrentUser(int id, String email) {

        currentUserId = id;
        currentEmail = email;

        typeComboBox.getItems().setAll(
                "Movies", "Books", "Games", "Music"
        );

        statusComboBox.getItems().setAll(
                "Want to Experience",
                "Currently Experiencing",
                "Completed",
                "Dropped"
        );
    }

    @FXML
    public void createNewType() {

        TextInputDialog dialog = new TextInputDialog();

        dialog.setTitle("New Media Type");
        dialog.setHeaderText("Create a custom media type");
        dialog.setContentText("Type name:");

        dialog.showAndWait().ifPresent(type -> {

            if (!type.isBlank()) {

                String value = type.trim();

                if (!typeComboBox.getItems().contains(value)) {
                    typeComboBox.getItems().add(value);
                }

                typeComboBox.setValue(value);
            }
        });
    }

    @FXML
    public void saveMedia() {

        String title = titleField.getText().trim();
        String type = typeComboBox.getValue();

        if (title.isBlank() || type == null) {
            messageLabel.setText(
                    "Title and media type are required."
            );
            return;
        }

        Integer year = null;

        try {
            if (!releaseYearField.getText().isBlank()) {
                year = Integer.parseInt(releaseYearField.getText());

                if (year < 1 || year > 9999) {
                    throw new NumberFormatException();
                }
            }

        } catch (NumberFormatException e) {
            messageLabel.setText("Enter a valid release year.");
            return;
        }

        Media media = new Media(
                0,
                currentUserId,
                title,
                type,
                genreField.getText(),
                platformField.getText(),
                statusComboBox.getValue(),
                year,
                notesArea.getText()
        );

        try {
            if (mediaDAO.addMedia(media)) {
                messageLabel.setText("Media added successfully!");
            } else {
                messageLabel.setText("Could not save media.");
            }

        } catch (Exception e) {
            messageLabel.setText("Could not save media.");
            e.printStackTrace();
        }
    }

    @FXML
    public void cancel() {
        returnToMain();
    }

    private void returnToMain() {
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

            Stage stage = (Stage) titleField.getScene().getWindow();
            stage.setScene(new Scene(root));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

