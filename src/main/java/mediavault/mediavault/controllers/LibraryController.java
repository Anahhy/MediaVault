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
import java.util.Random;

/**
 * Controller for the My Library page.
 * Manages media searching, filtering, editing, deletion,
 * collection statistics, and random media recommendations.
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
    private final Random random = new Random();

    private int currentUserId;
    private String currentEmail;

    /**
     * Initializes the media table and statistics components.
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
     * @param id the logged-in user's ID
     * @param email the logged-in user's email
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
     * Determines whether a media item has been completed.
     *
     * @param media the media item to check
     * @return true if the media is completed
     */
    private boolean isCompleted(Media media) {

        return media.getStatus() != null
                && media.getStatus().trim()
                .equalsIgnoreCase("Completed");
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

        for (Media media : mediaList) {
            if (isCompleted(media)) {
                completed++;
            }
        }

        int remaining = total - completed;

        // Avoid division by zero for an empty collection.
        double progress = total == 0
                ? 0.0
                : (double) completed / total;

        int percentage = (int) Math.round(progress * 100);

        totalMediaLabel.setText(String.valueOf(total));
        completedMediaLabel.setText(String.valueOf(completed));
        remainingMediaLabel.setText(String.valueOf(remaining));

        completionLabel.setText(
                "Collection Completion: " + percentage + "%"
        );

        completionProgressBar.setProgress(progress);
    }

    /**
     * Randomly recommends an unfinished media item from
     * the logged-in user's collection.
     *
     * Allows the user to generate another recommendation
     * without closing the recommendation window.
     */
    @FXML
    public void recommendRandomMedia() {

        try {

            List<Media> allMedia =
                    mediaDAO.getAllMedia(currentUserId);

            List<Media> unfinishedMedia = new ArrayList<>();

            // Only recommend media that has not been completed.
            for (Media media : allMedia) {
                if (!isCompleted(media)) {
                    unfinishedMedia.add(media);
                }
            }

            // Handle an empty media collection.
            if (allMedia.isEmpty()) {

                Alert alert = new Alert(
                        Alert.AlertType.INFORMATION
                );

                alert.setTitle("Surprise Me");
                alert.setHeaderText("Your library is empty!");
                alert.setContentText(
                        "Add some media to your library first."
                );

                alert.showAndWait();
                return;
            }

            // Handle a fully completed collection.
            if (unfinishedMedia.isEmpty()) {

                Alert alert = new Alert(
                        Alert.AlertType.INFORMATION
                );

                alert.setTitle("Surprise Me");
                alert.setHeaderText(
                        "You've completed your entire collection!"
                );

                alert.setContentText(
                        "Add some new media to receive a recommendation."
                );

                alert.showAndWait();
                return;
            }

            // Select the initial random recommendation.
            final int[] selectedIndex = {
                    random.nextInt(unfinishedMedia.size())
            };

            Alert recommendation = new Alert(
                    Alert.AlertType.INFORMATION
            );

            recommendation.setTitle("Surprise Me");

            ButtonType tryAgain = new ButtonType(
                    "Try Again",
                    ButtonBar.ButtonData.OTHER
            );

            ButtonType closeButton = new ButtonType(
                    "Close",
                    ButtonBar.ButtonData.CANCEL_CLOSE
            );

            recommendation.getButtonTypes().setAll(
                    tryAgain, closeButton
            );

            displayRecommendation(
                    recommendation,
                    unfinishedMedia.get(selectedIndex[0])
            );

            // Generate another recommendation without
            // closing the dialog.
            Button tryAgainButton = (Button)
                    recommendation.getDialogPane()
                            .lookupButton(tryAgain);

            tryAgainButton.setDisable(
                    unfinishedMedia.size() <= 1
            );

            tryAgainButton.addEventFilter(
                    javafx.event.ActionEvent.ACTION,
                    event -> {

                        event.consume();

                        if (unfinishedMedia.size() > 1) {

                            int nextIndex;

                            // Avoid recommending the same
                            // item twice in a row.
                            do {
                                nextIndex = random.nextInt(
                                        unfinishedMedia.size()
                                );

                            } while (
                                    nextIndex == selectedIndex[0]
                            );

                            selectedIndex[0] = nextIndex;

                            displayRecommendation(
                                    recommendation,
                                    unfinishedMedia.get(nextIndex)
                            );
                        }
                    }
            );

            recommendation.showAndWait();

        } catch (Exception e) {

            e.printStackTrace();

            new Alert(
                    Alert.AlertType.ERROR,
                    "Unable to generate a media recommendation."
            ).showAndWait();
        }
    }

    /**
     * Displays the details of a recommended media item.
     *
     * @param alert the recommendation dialog
     * @param media the selected media item
     */
    private void displayRecommendation(
            Alert alert, Media media) {

        alert.setHeaderText(
                "Your next experience: " +
                        displayValue(media.getTitle())
        );

        alert.setContentText(
                "Type: " + displayValue(media.getType()) +
                        "\nGenre: " + displayValue(media.getGenre()) +
                        "\nPlatform: " + displayValue(media.getPlatform()) +
                        "\nStatus: " + displayValue(media.getStatus()) +
                        "\n\nGive it a try!"
        );
    }

    /**
     * Provides a readable value when media information
     * is missing.
     *
     * @param value the original media information
     * @return the original value or a default message
     */
    private String displayValue(String value) {

        return value == null || value.isBlank()
                ? "Not specified"
                : value;
    }

    /**
     * Reloads the user's media collection, updates statistics,
     * and displays items matching the search and type filter.
     */
    private void loadMedia() {

        try {

            String search = searchField.getText() == null
                    ? ""
                    : searchField.getText().trim().toLowerCase();

            String selectedType = typeFilter.getValue();

            List<Media> allMedia =
                    mediaDAO.getAllMedia(currentUserId);

            updateStatistics(allMedia);

            List<Media> filtered = new ArrayList<>();

            for (Media media : allMedia) {

                if (media.getTitle() == null
                        || !media.getTitle().toLowerCase()
                        .contains(search)) {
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

            Stage stage =
                    (Stage) mediaTable.getScene().getWindow();

            stage.setScene(new Scene(root));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Opens the selected media item for editing.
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

            Stage stage =
                    (Stage) mediaTable.getScene().getWindow();

            stage.setScene(new Scene(root));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Confirms and deletes selected media items.
     * Refreshes the library and collection statistics.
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
