package mediavault.mediavault.dao;

import mediavault.mediavault.models.Event;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Data access class for concerts and other events, stored in
 * data/concerts.csv (columns: id, userId, artist, venue, city, date).
 * Every method only works with the events of the user it is given.
 */
public class EventDAO {

    private static final String FILE = "concerts.csv";

    private static final String HEADER =
            "id,userId,artist,venue,city,date";

    /**
     * Saves a new event for its user and gives it the next free id.
     *
     * @param event the event to save (its id is ignored)
     * @return true if the event was saved, false if the event or its date is null
     * @throws SQLException if the file cannot be written
     */
    public boolean addEvent(Event event) throws SQLException {
        if (event == null || event.getEventDate() == null) {
            return false;
        }

        try {
            List<String[]> rows = readRows();
            int id = nextId(rows);

            rows.add(new String[]{
                    String.valueOf(id),
                    String.valueOf(event.getUserId()),
                    safe(event.getArtist()),
                    safe(event.getVenue()),
                    safe(event.getCity()),
                    event.getEventDate().toString()
            });

            writeRows(rows);
            return true;

        } catch (IOException e) {
            throw new SQLException("Could not save event.", e);
        }
    }

    /**
     * Returns all of a user's events, earliest date first. Rows with an
     * unreadable date are skipped.
     *
     * @param userId the id of the user
     * @return the user's events
     * @throws SQLException if the file cannot be read
     */
    public List<Event> getAllEvents(int userId)
            throws SQLException {

        List<Event> result = new ArrayList<>();

        for (String[] row : readSafely()) {
            if (number(row, 1) == userId) {
                Event event = toEvent(row);
                if (event != null) {
                    result.add(event);
                }
            }
        }

        result.sort(Comparator.comparing(Event::getEventDate));
        return result;
    }

    /**
     * Returns the user's next events, starting from today.
     *
     * @param userId the id of the user
     * @return up to five events, earliest first
     * @throws SQLException if the file cannot be read
     */
    public List<Event> getUpcomingEvents(int userId)
            throws SQLException {

        List<Event> result = new ArrayList<>();

        for (Event event : getAllEvents(userId)) {
            if (!event.getEventDate().isBefore(LocalDate.now())) {
                result.add(event);
            }
        }

        return new ArrayList<>(
                result.subList(0, Math.min(5, result.size()))
        );
    }

    /**
     * Returns the user's events on one date.
     *
     * @param userId the id of the user
     * @param date   the date to look for; null gives an empty list
     * @return the events on that date
     * @throws SQLException if the file cannot be read
     */
    public List<Event> getEventsByDate(int userId, LocalDate date)
            throws SQLException {

        List<Event> result = new ArrayList<>();

        if (date == null) {
            return result;
        }

        for (Event event : getAllEvents(userId)) {
            if (event.getEventDate().equals(date)) {
                result.add(event);
            }
        }

        return result;
    }

    /**
     * Returns the user's events in one month.
     *
     * @param userId the id of the user
     * @param year   the year, for example 2026
     * @param month  the month number, 1 to 12
     * @return the events in that month, earliest first
     * @throws SQLException if the file cannot be read
     */
    public List<Event> getEventsByMonth(int userId, int year, int month)
            throws SQLException {

        List<Event> result = new ArrayList<>();

        for (Event event : getAllEvents(userId)) {
            LocalDate date = event.getEventDate();

            if (date.getYear() == year &&
                    date.getMonthValue() == month) {
                result.add(event);
            }
        }

        return result;
    }

    /**
     * Deletes one of a user's events.
     *
     * @param id     the id of the event to delete
     * @param userId the id of the user
     * @return true if an event was deleted
     * @throws SQLException if the file cannot be read or written
     */
    public boolean deleteEvent(int id, int userId)
            throws SQLException {

        List<String[]> rows = readSafely();

        boolean removed = rows.removeIf(row ->
                number(row, 0) == id &&
                        number(row, 1) == userId
        );

        if (removed) {
            writeSafely(rows);
        }

        return removed;
    }

    /**
     * Deletes every event that belongs to a user. Used when an account is
     * deleted.
     *
     * @param userId the id of the user
     * @return how many events were deleted
     * @throws SQLException if the file cannot be read or written
     */
    public int deleteAllEventsForUser(int userId)
            throws SQLException {

        List<String[]> rows = readSafely();
        int before = rows.size();

        rows.removeIf(row -> number(row, 1) == userId);

        writeSafely(rows);
        return before - rows.size();
    }

    /**
     * Converts one row of the file into an Event object.
     *
     * @param row the row
     * @return the event, or null if the row cannot be read (for example, a bad
     *         date)
     */
    private Event toEvent(String[] row) {
        try {
            return new Event(
                    number(row, 0),
                    number(row, 1),
                    get(row, 2),
                    get(row, 3),
                    get(row, 4),
                    LocalDate.parse(get(row, 5))
            );
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Works out the next free id: one more than the highest id in use.
     *
     * @param rows the existing rows
     * @return the next id (1 if there are no rows)
     */
    private int nextId(List<String[]> rows) {
        int max = 0;

        for (String[] row : rows) {
            max = Math.max(max, number(row, 0));
        }

        return max + 1;
    }

    /**
     * Reads all rows of the concerts file.
     *
     * @return the rows of the file, without the header
     * @throws IOException if the file cannot be read
     */
    private List<String[]> readRows() throws IOException {
        return CSVUtil.read(FILE, HEADER);
    }

    /**
     * Same as readRows(), but reports a read problem as a SQLException.
     *
     * @return the rows of the file, without the header
     * @throws SQLException if the file cannot be read
     */
    private List<String[]> readSafely() throws SQLException {
        try {
            return readRows();
        } catch (IOException e) {
            throw new SQLException("Could not read concerts.", e);
        }
    }

    /**
     * Writes all rows to the concerts file, replacing its contents.
     *
     * @param rows the rows to write
     * @throws IOException if the file cannot be written
     */
    private void writeRows(List<String[]> rows) throws IOException {
        CSVUtil.write(FILE, HEADER, rows);
    }

    /**
     * Same as writeRows(), but reports a write problem as a SQLException.
     *
     * @param rows the rows to write
     * @throws SQLException if the file cannot be written
     */
    private void writeSafely(List<String[]> rows)
            throws SQLException {
        try {
            writeRows(rows);
        } catch (IOException e) {
            throw new SQLException("Could not update concerts.", e);
        }
    }

    /**
     * Reads one column of a row as a whole number.
     *
     * @param row   the row
     * @param index the column number, starting at 0
     * @return the number, or -1 if the column is missing or is not a number
     */
    private int number(String[] row, int index) {
        try {
            return Integer.parseInt(row[index]);
        } catch (Exception e) {
            return -1;
        }
    }

    /**
     * Reads one text column of a row.
     *
     * @param row   the row
     * @param index the column number, starting at 0
     * @return the text, or an empty string if the row is too short or the
     *         column is null
     */
    private String get(String[] row, int index) {
        return row.length > index && row[index] != null
                ? row[index] : "";
    }

    /**
     * Replaces null text with an empty string.
     *
     * @param value text that may be null
     * @return the text, or an empty string if it is null
     */
    private String safe(String value) {
        return value == null ? "" : value;
    }
}