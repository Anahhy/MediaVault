package mediavault.mediavault.controllers;

import mediavault.mediavault.dao.MediaDAO;
import mediavault.mediavault.models.Media;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller for the My Library page (library.fxml).
 * Shows the user's media in a table that can be searched and filtered by
 * type, and lets them add, edit or delete items.
 */
public class LibraryController {

    @FXML private TextField searchField;
    @FXML private ComboBox<String> typeFilter;

    @FXML private TableView<Media> mediaTable;

    @FXML private TableColumn<Media, String> titleColumn;
    @FXML private TableColumn<Media, String> typeColumn;
    @FXML private TableColumn<Media, String> genreColumn;
    @FXML private TableColumn<Media, String> platformColumn;
    @FXML private TableColumn<Media, String> statusColumn;
    @FXML private TableColumn<Media, String> yearColumn;

    private final MediaDAO mediaDAO = new MediaDAO();

    private int currentUserId;
    private String currentEmail;

    /**
     * Called by JavaFX after the FXML is loaded. Allows several rows to be
     * selected at once and tells each table column which value of a Media
     * object to display.
     */
    @FXML
    public void initialize() {

        mediaTable.getSelectionModel().setSelectionMode(
                SelectionMode.MULTIPLE
        );

        titleColumn.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        c.getValue().getTitle()));

        typeColumn.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        c.getValue().getType()));

        genreColumn.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        c.getValue().getGenre()));

        platformColumn.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        c.getValue().getPlatform()));

        statusColumn.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        c.getValue().getStatus()));

        yearColumn.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        c.getValue().getReleaseYear() == null
                                ? ""
                                : c.getValue().getReleaseYear().toString()
                ));
    }

    /**
     * Stores the logged-in user, fills the type filter with "All" plus every
     * media type the user has, and loads the table.
     *
     * @param id    the id of the logged-in user
     * @param email the email of the logged-in user
     */
    public void setCurrentUser(int id, String email) {

        currentUserId = id;
        currentEmail = email;

        typeFilter.getItems().setAll("All");

        try {
            for (Media media : mediaDAO.getAllMedia(id)) {
                if (media.getType() != null
                        && !typeFilter.getItems().contains(media.getType())) {
                    typeFilter.getItems().add(media.getType());
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        typeFilter.setValue("All");
        loadMedia();
    }

    /**
     * Handles the search box. Reloads the table using the new search text.
     */
    @FXML
    public void searchMedia() {
        loadMedia();
    }

    /**
     * Handles the type filter. Reloads the table using the selected type.
     */
    @FXML
    public void filterMedia() {
        loadMedia();
    }

    /**
     * Reloads the table with the user's media that match the search text and
     * the selected type, newest first.
     */
    private void loadMedia() {

        try {
            String search = searchField.getText() == null
                    ? ""
                    : searchField.getText().trim().toLowerCase();

            String selectedType = typeFilter.getValue();

            List<Media> filtered = new ArrayList<>();

            for (Media media : mediaDAO.getAllMedia(currentUserId)) {

                if (media.getTitle() == null
                        || !media.getTitle().toLowerCase().contains(search)) {
                    continue;
                }

                if (selectedType != null
                        && !selectedType.equals("All")
                        && !selectedType.equals(media.getType())) {
                    continue;
                }

                filtered.add(media);
            }

            mediaTable.setItems(
                    FXCollections.observableArrayList(filtered)
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Handles the Add button. Opens the add-media form for the current user.
     */
    @FXML
    public void openAddMedia() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/mediavault/mediavault/add-media.fxml"
                    )
            );

            Parent root = loader.load();

            AddMediaController controller =
                    loader.getController();

            controller.setCurrentUser(
                    currentUserId, currentEmail
            );

            Stage stage = (Stage) mediaTable.getScene().getWindow();
            stage.setScene(new Scene(root));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Handles the Edit Selected button. Opens the add-media form filled in with
     * the selected item so it can be changed. Shows a message instead if no
     * row, or more than one row, is selected.
     */
    @FXML
    public void editSelected() {

        List<Media> selected = new ArrayList<>(
                mediaTable.getSelectionModel().getSelectedItems()
        );

        if (selected.size() != 1) {
            new Alert(
                    Alert.AlertType.INFORMATION,
                    "Select exactly one row to edit."
            ).showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/mediavault/mediavault/add-media.fxml"
                    )
            );

            Parent root = loader.load();

            AddMediaController controller =
                    loader.getController();

            controller.setCurrentUser(
                    currentUserId, currentEmail
            );

            controller.setMediaToEdit(selected.get(0));

            Stage stage = (Stage) mediaTable.getScene().getWindow();
            stage.setScene(new Scene(root));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Handles the Delete Selected button. Asks for confirmation, deletes the
     * selected rows through MediaDAO and refreshes the table. Shows a message
     * instead if no rows are selected.
     */
    @FXML
    public void deleteSelected() {

        List<Media> selected = new ArrayList<>(
                mediaTable.getSelectionModel().getSelectedItems()
        );

        if (selected.isEmpty()) {
            new Alert(
                    Alert.AlertType.INFORMATION,
                    "Select one or more rows to delete."
            ).showAndWait();
            return;
        }

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Delete " + selected.size() + " selected items?",
                ButtonType.OK,
                ButtonType.CANCEL
        );

        alert.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {
                try {
                    List<Integer> ids = selected.stream()
                            .map(Media::getId)
                            .toList();

                    mediaDAO.deleteMultipleMedia(
                            ids, currentUserId
                    );

                    loadMedia();

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }
}