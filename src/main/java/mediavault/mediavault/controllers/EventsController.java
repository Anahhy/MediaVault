package mediavault.mediavault.controllers;

import mediavault.mediavault.dao.EventDAO;
import mediavault.mediavault.models.Event;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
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

public class EventsController {

    @FXML private Label monthLabel;
    @FXML private GridPane calendarGrid;

    private final EventDAO eventDAO = new EventDAO();

    private int currentUserId;
    private String currentEmail;

    private YearMonth currentMonth = YearMonth.now();

    public void setCurrentUser(int id, String email) {
        currentUserId = id;
        currentEmail = email;
        displayCalendar();
    }

    @FXML
    public void previousMonth() {
        currentMonth = currentMonth.minusMonths(1);
        displayCalendar();
    }

    @FXML
    public void nextMonth() {
        currentMonth = currentMonth.plusMonths(1);
        displayCalendar();
    }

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

