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
 * Controller for the "Add to Your Library" screen (add-media.fxml).
 * Used both to add a new media item and, through setMediaToEdit(), to edit an
 * existing one. Validates the form, saves the item through MediaDAO, and
 * returns to the library once the item has been saved.
 */
public class AddMediaController {

    @FXML private TextField titleField;
    @FXML private ComboBox<String> typeComboBox;
    @FXML private TextField genreField;
    @FXML private TextField platformField;
    @FXML private ComboBox<String> statusComboBox;
    @FXML private TextField releaseYearField;
    @FXML private TextArea notesArea;
    @FXML private Label errorLabel;
    @FXML private Label pageTitleLabel;
    @FXML private Label subtitleLabel;

    private final MediaDAO mediaDAO = new MediaDAO();

    private int currentUserId;
    private String currentEmail;

    private Media editingMedia;

    /**
     * Stores the logged-in user and fills the type and status drop-downs.
     *
     * @param id    the id of the logged-in user
     * @param email the email of the logged-in user
     */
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

    /**
     * Switches the form to edit mode: fills every field with the details of the
     * given item and changes the heading. Saving then updates that item
     * instead of adding a new one. Call setCurrentUser() first so the
     * drop-downs are filled in.
     *
     * @param media the item to edit
     */
    public void setMediaToEdit(Media media) {

        editingMedia = media;

        pageTitleLabel.setText("Edit Item");
        subtitleLabel.setText("Update the details of this item.");

        titleField.setText(media.getTitle());

        if (media.getType() != null && !media.getType().isBlank()
                && !typeComboBox.getItems().contains(media.getType())) {
            typeComboBox.getItems().add(media.getType());
        }
        typeComboBox.setValue(media.getType());

        genreField.setText(media.getGenre());
        platformField.setText(media.getPlatform());

        if (media.getStatus() != null && !media.getStatus().isBlank()
                && !statusComboBox.getItems().contains(media.getStatus())) {
            statusComboBox.getItems().add(media.getStatus());
        }
        statusComboBox.setValue(media.getStatus());

        releaseYearField.setText(
                media.getReleaseYear() == null
                        ? "" : media.getReleaseYear().toString()
        );

        notesArea.setText(media.getNotes());
    }

    /**
     * Opens a dialog that lets the user create a custom media type and
     * selects it in the type drop-down.
     */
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

    /**
     * Handles the Save Media button. Checks the title, type and release
     * year, then adds a new item, or updates the item being edited, through
     * MediaDAO and returns to the library on success. If anything fails, an
     * error message is shown instead.
     */
    @FXML
    public void saveMedia() {

        String title = titleField.getText().trim();
        String type = typeComboBox.getValue();

        if (title.isBlank() || type == null) {
            errorLabel.setText(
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
            errorLabel.setText("Enter a valid release year.");
            return;
        }

        int id = editingMedia == null ? 0 : editingMedia.getId();

        Media media = new Media(
                id,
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
            boolean saved = editingMedia == null
                    ? mediaDAO.addMedia(media)
                    : mediaDAO.updateMedia(media);

            if (saved) {
                returnToMain();
            } else {
                errorLabel.setText("Could not save media.");
            }

        } catch (Exception e) {
            errorLabel.setText("Could not save media.");
            e.printStackTrace();
        }
    }

    /**
     * Handles the Cancel button. Returns to the library without saving.
     */
    @FXML
    public void cancel() {
        returnToMain();
    }

    /**
     * Reloads the main window for the current user and shows the library page.
     */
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