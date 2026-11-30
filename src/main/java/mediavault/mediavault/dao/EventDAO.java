
package mediavault.mediavault.dao;

import mediavault.mediavault.models.Event;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class EventDAO {

    private static final String FILE = "concerts.csv";

    private static final String HEADER =
            "id,userId,artist,venue,city,date";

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

    public int deleteAllEventsForUser(int userId)
            throws SQLException {

        List<String[]> rows = readSafely();
        int before = rows.size();

        rows.removeIf(row -> number(row, 1) == userId);

        writeSafely(rows);
        return before - rows.size();
    }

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

    private int nextId(List<String[]> rows) {
        int max = 0;

        for (String[] row : rows) {
            max = Math.max(max, number(row, 0));
        }

        return max + 1;
    }

    private List<String[]> readRows() throws IOException {
        return CSVUtil.read(FILE, HEADER);
    }

    private List<String[]> readSafely() throws SQLException {
        try {
            return readRows();
        } catch (IOException e) {
            throw new SQLException("Could not read concerts.", e);
        }
    }

    private void writeRows(List<String[]> rows) throws IOException {
        CSVUtil.write(FILE, HEADER, rows);
    }

    private void writeSafely(List<String[]> rows)
            throws SQLException {
        try {
            writeRows(rows);
        } catch (IOException e) {
            throw new SQLException("Could not update concerts.", e);
        }
    }

    private int number(String[] row, int index) {
        try {
            return Integer.parseInt(row[index]);
        } catch (Exception e) {
            return -1;
        }
    }

    private String get(String[] row, int index) {
        return row.length > index && row[index] != null
                ? row[index] : "";
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}

