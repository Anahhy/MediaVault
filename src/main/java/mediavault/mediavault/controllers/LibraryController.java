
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
 * Displays the user's media collection, collection statistics,
 * completion progress, and options to search, filter, add,
 * edit, and delete media.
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

    // Collection statistics components
    @FXML private Label totalMediaLabel;
    @FXML private Label completedMediaLabel;
    @FXML private Label remainingMediaLabel;
    @FXML private Label completionLabel;
    @FXML private ProgressBar completionProgressBar;

    private final MediaDAO mediaDAO = new MediaDAO();

    private int currentUserId;
    private String currentEmail;

    /**
     * Initializes the media table and collection statistics.
     * Allows multiple rows to be selected and assigns the
     * appropriate Media values to each table column.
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

        completionProgressBar.setProgress(0);
    }

    /**
     * Stores the logged-in user, fills the media type filter,
     * and loads the user's media collection.
     *
     * @param id the id of the logged-in user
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
     * Handles the search box and reloads the table.
     */
    @FXML
    public void searchMedia() {
        loadMedia();
    }

    /**
     * Handles the media type filter and reloads the table.
     */
    @FXML
    public void filterMedia() {
        loadMedia();
    }

    /**
     * Calculates and displays statistics for the user's
     * entire media collection.
     *
     * @param mediaList all media belonging to the current user
     */
    private void updateStatistics(List<Media> mediaList) {

        int total = mediaList.size();
        int completed = 0;

        // Count media items marked as completed.
        for (Media media : mediaList) {
            if (media.getStatus() != null
                    && media.getStatus().trim().equalsIgnoreCase("Completed")) {
                completed++;
            }
        }

        int remaining = total - completed;

        // Avoid division by zero when the collection is empty.
        double progress = total == 0
                ? 0.0
                : (double) completed / total;

        int percentage = (int) Math.round(progress * 100);

        // Update the statistics displayed in the interface.
        totalMediaLabel.setText(String.valueOf(total));
        completedMediaLabel.setText(String.valueOf(completed));
        remainingMediaLabel.setText(String.valueOf(remaining));

        completionLabel.setText(
                "Collection Completion: " + percentage + "%"
        );

        completionProgressBar.setProgress(progress);
    }

    /**
     * Reloads the user's media collection, updates collection
     * statistics, and displays items matching the search
     * text and selected media type.
     */
    private void loadMedia() {

        try {
            String search = searchField.getText() == null
                    ? ""
                    : searchField.getText().trim().toLowerCase();

            String selectedType = typeFilter.getValue();

            List<Media> allMedia =
                    mediaDAO.getAllMedia(currentUserId);

            // Update statistics using the entire collection.
            updateStatistics(allMedia);

            List<Media> filtered = new ArrayList<>();

            for (Media media : allMedia) {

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
     * Opens the add-media form for the current user.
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
     * Opens the add-media form with the selected item's
     * existing information so the user can edit it.
     * Requires exactly one selected row.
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
     * Asks for confirmation before deleting selected media.
     * Refreshes the table and collection statistics after
     * the selected items are deleted.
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
