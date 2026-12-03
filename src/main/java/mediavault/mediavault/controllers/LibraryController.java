
package mediavault.mediavault.controllers;

import mediavault.mediavault.dao.MediaDAO;
import mediavault.mediavault.models.Media;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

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

        // Double-click a row to open its details page.
        // (Single click is left alone so rows can still be selected for delete.)
        mediaTable.setRowFactory(table -> {
            TableRow<Media> row = new TableRow<>();

            row.setOnMouseClicked(event -> {
                if (event.getButton() == MouseButton.PRIMARY
                        && event.getClickCount() == 2
                        && !row.isEmpty()) {
                    openMediaDetails(row.getItem());
                }
            });

            return row;
        });
    }

    private void openMediaDetails(Media media) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/mediavault/mediavault/media-details.fxml"
                    )
            );

            Parent root = loader.load();

            MediaDetailsController controller = loader.getController();

            controller.setMedia(
                    media.getId(), currentUserId, currentEmail
            );

            Stage stage = (Stage) mediaTable.getScene().getWindow();
            stage.setScene(new Scene(root));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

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

    @FXML
    public void searchMedia() {
        loadMedia();
    }

    @FXML
    public void filterMedia() {
        loadMedia();
    }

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



