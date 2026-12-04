package mediavault.mediavault.controllers;

import mediavault.mediavault.dao.EventDAO;
import mediavault.mediavault.models.Event;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.List;

/**
 * Controller for the Artists &amp; Concerts page (events.fxml).
 * Shows a month calendar of the user's events and a list of all their
 * events, and lets the user add or delete events.
 */
public class EventsController {

    @FXML private Label monthLabel;
    @FXML private GridPane calendarGrid;
    @FXML private ListView<Event> eventsList;

    private final EventDAO eventDAO = new EventDAO();

    private int currentUserId;
    private String currentEmail;

    private YearMonth currentMonth = YearMonth.now();

    /**
     * Called by JavaFX after the FXML is loaded. Sets how each event is
     * displayed as a line of text in the events list.
     */
    @FXML
    public void initialize() {
        eventsList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Event event, boolean empty) {
                super.updateItem(event, empty);

                if (empty || event == null) {
                    setText(null);
                } else {
                    setText(event.getEventDate() + " - "
                            + event.getArtist() + " at "
                            + event.getVenue() + ", "
                            + event.getCity());
                }
            }
        });
    }

    /**
     * Stores the logged-in user and loads their calendar and events list.
     *
     * @param id    the id of the logged-in user
     * @param email the email of the logged-in user
     */
    public void setCurrentUser(int id, String email) {
        currentUserId = id;
        currentEmail = email;
        displayCalendar();
        loadEventList();
    }

    /**
     * Handles the previous-month arrow. Shows the calendar for the month
     * before the one currently displayed.
     */
    @FXML
    public void previousMonth() {
        currentMonth = currentMonth.minusMonths(1);
        displayCalendar();
    }

    /**
     * Handles the next-month arrow. Shows the calendar for the month after
     * the one currently displayed.
     */
    @FXML
    public void nextMonth() {
        currentMonth = currentMonth.plusMonths(1);
        displayCalendar();
    }

    /**
     * Fills the events list with all of the logged-in user's events,
     * ordered by date.
     */
    private void loadEventList() {
        try {
            eventsList.getItems().setAll(
                    eventDAO.getAllEvents(currentUserId)
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Handles the Delete Selected button. Asks the user to confirm, then
     * deletes the event selected in the events list and refreshes both the
     * list and the calendar.
     */
    @FXML
    public void deleteSelected() {

        Event selected = eventsList.getSelectionModel().getSelectedItem();

        if (selected == null) {
            new Alert(
                    Alert.AlertType.INFORMATION,
                    "Select an event to delete."
            ).showAndWait();
            return;
        }

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Delete \"" + selected.getArtist() + "\" on "
                        + selected.getEventDate() + "?",
                ButtonType.OK,
                ButtonType.CANCEL
        );

        alert.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {
                try {
                    eventDAO.deleteEvent(selected.getId(), currentUserId);

                    displayCalendar();
                    loadEventList();

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    /**
     * Redraws the calendar grid for the current month, showing each of the
     * user's events on its date.
     */
    private void displayCalendar() {

        calendarGrid.getChildren().clear();

        monthLabel.setText(
                currentMonth.getMonth().getDisplayName(
                        TextStyle.FULL, Locale.ENGLISH
                ) + " " + currentMonth.getYear()
        );

        String[] days = {
                "Sun", "Mon", "Tue", "Wed",
                "Thu", "Fri", "Sat"
        };

        for (int i = 0; i < 7; i++) {
            calendarGrid.add(new Label(days[i]), i, 0);
        }

        try {
            List<Event> events = eventDAO.getEventsByMonth(
                    currentUserId,
                    currentMonth.getYear(),
                    currentMonth.getMonthValue()
            );

            LocalDate firstDay = currentMonth.atDay(1);

            int offset = firstDay.getDayOfWeek().getValue() % 7;
            int totalDays = currentMonth.lengthOfMonth();

            for (int day = 1; day <= totalDays; day++) {

                LocalDate date = currentMonth.atDay(day);

                VBox cell = new VBox(3);

                cell.setStyle(
                        "-fx-background-color: white;" +
                                "-fx-padding: 6;" +
                                "-fx-border-color: #DDDDDD;"
                );

                cell.getChildren().add(
                        new Label(String.valueOf(day))
                );

                for (Event event : events) {
                    if (event.getEventDate().equals(date)) {

                        Label eventLabel = new Label(
                                event.getArtist()
                        );

                        eventLabel.setWrapText(true);

                        eventLabel.setStyle(
                                "-fx-background-color: #DCEAFE;" +
                                        "-fx-padding: 3;"
                        );

                        cell.getChildren().add(eventLabel);
                    }
                }

                int position = offset + day - 1;

                calendarGrid.add(
                        cell,
                        position % 7,
                        position / 7 + 1
                );

                cell.setMaxWidth(Double.MAX_VALUE);
                cell.setPrefHeight(85);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Handles the Add Event button. Opens the add-event screen for the
     * current user.
     */
    @FXML
    public void openAddEvent() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/mediavault/mediavault/add-event.fxml"
                    )
            );

            Parent root = loader.load();

            AddEventController controller = loader.getController();

            controller.setCurrentUser(currentUserId, currentEmail);

            Stage stage = (Stage) calendarGrid.getScene().getWindow();
            stage.setScene(new Scene(root));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}