package mediavault.mediavault.dao;

import mediavault.mediavault.models.Media;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Data access class for media items, stored in data/media.csv (columns: id,
 * user_id, title, type, genre, platform, status, release_year, notes).
 * Every method only works with the items of the user it is given.
 */
public class MediaDAO {

    private static final String FILE = "Media.csv";

    private static final String HEADER =
            "id,user_id,title,type,genre,platform,status,release_year,notes";

    /**
     * Saves a new media item for its user and gives it the next free id.
     *
     * @param media the item to save (its id is ignored)
     * @return true when the item has been saved
     * @throws SQLException if the file cannot be written
     */
    public boolean addMedia(Media media) throws SQLException {
        try {
            List<String[]> rows = readRows();

            int id = nextId(rows);

            rows.add(new String[]{
                    String.valueOf(id),
                    String.valueOf(media.getUserId()),
                    safe(media.getTitle()),
                    safe(media.getType()),
                    safe(media.getGenre()),
                    safe(media.getPlatform()),
                    safe(media.getStatus()),
                    media.getReleaseYear() == null
                            ? "" : media.getReleaseYear().toString(),
                    safe(media.getNotes())
            });

            writeRows(rows);
            return true;

        } catch (IOException e) {
            throw new SQLException("Could not save media", e);
        }
    }

    /**
     * Returns all of a user's media items, newest (highest id) first.
     *
     * @param userId the id of the user
     * @return the user's items
     * @throws SQLException if the file cannot be read
     */
    public List<Media> getAllMedia(int userId) throws SQLException {
        List<Media> result = new ArrayList<>();

        for (String[] row : readSafely()) {
            if (number(row, 1) == userId) {
                result.add(toMedia(row));
            }
        }

        result.sort(
                Comparator.comparingInt(Media::getId).reversed()
        );

        return result;
    }

    /**
     * Returns the user's items whose title contains the given text, ignoring
     * upper and lower case.
     *
     * @param userId the id of the user
     * @param title  the text to look for; null is treated as empty
     * @return the matching items, newest first
     * @throws SQLException if the file cannot be read
     */
    public List<Media> searchMedia(int userId, String title)
            throws SQLException {

        String search = title == null ? "" : title.toLowerCase();
        List<Media> result = new ArrayList<>();

        for (Media media : getAllMedia(userId)) {
            if (media.getTitle() != null
                    && media.getTitle().toLowerCase().contains(search)) {
                result.add(media);
            }
        }

        return result;
    }

    /**
     * Returns the user's items of one type, ignoring upper and lower case.
     *
     * @param userId the id of the user
     * @param type   the media type to look for
     * @return the matching items, newest first
     * @throws SQLException if the file cannot be read
     */
    public List<Media> getMediaByType(int userId, String type)
            throws SQLException {

        List<Media> result = new ArrayList<>();

        for (Media media : getAllMedia(userId)) {
            if (media.getType() != null
                    && media.getType().equalsIgnoreCase(type)) {
                result.add(media);
            }
        }

        return result;
    }

    /**
     * Finds one of a user's items by its id.
     *
     * @param id     the id of the item
     * @param userId the id of the user
     * @return the item, or null if the user has no item with that id
     * @throws SQLException if the file cannot be read
     */
    public Media getMediaById(int id, int userId)
            throws SQLException {

        for (Media media : getAllMedia(userId)) {
            if (media.getId() == id) {
                return media;
            }
        }

        return null;
    }

    /**
     * Replaces the saved details of one of a user's items. The item to replace
     * is found by the id and user id of the given item.
     *
     * @param media the item holding the new details
     * @return true if the item was found and updated, false if the user has no
     *         item with that id
     * @throws SQLException if the file cannot be read or written
     */
    public boolean updateMedia(Media media) throws SQLException {

        List<String[]> rows = readSafely();
        boolean updated = false;

        for (int i = 0; i < rows.size(); i++) {

            String[] row = rows.get(i);

            if (number(row, 0) == media.getId()
                    && number(row, 1) == media.getUserId()) {

                rows.set(i, new String[]{
                        String.valueOf(media.getId()),
                        String.valueOf(media.getUserId()),
                        safe(media.getTitle()),
                        safe(media.getType()),
                        safe(media.getGenre()),
                        safe(media.getPlatform()),
                        safe(media.getStatus()),
                        media.getReleaseYear() == null
                                ? "" : media.getReleaseYear().toString(),
                        safe(media.getNotes())
                });

                updated = true;
                break;
            }
        }

        if (updated) {
            writeSafely(rows);
        }

        return updated;
    }

    /**
     * Deletes one of a user's items.
     *
     * @param id     the id of the item to delete
     * @param userId the id of the user
     * @return true if an item was deleted
     * @throws SQLException if the file cannot be read or written
     */
    public boolean deleteMedia(int id, int userId)
            throws SQLException {

        List<String[]> rows = readSafely();

        boolean removed = rows.removeIf(row ->
                number(row, 0) == id &&
                        number(row, 1) == userId
        );

        writeSafely(rows);
        return removed;
    }

    /**
     * Deletes several of a user's items at once.
     *
     * @param ids    the ids of the items to delete
     * @param userId the id of the user
     * @return how many items were deleted (0 if ids is null or empty)
     * @throws SQLException if the file cannot be read or written
     */
    public int deleteMultipleMedia(List<Integer> ids, int userId)
            throws SQLException {

        if (ids == null || ids.isEmpty()) {
            return 0;
        }

        List<String[]> rows = readSafely();
        int before = rows.size();

        rows.removeIf(row ->
                number(row, 1) == userId &&
                        ids.contains(number(row, 0))
        );

        writeSafely(rows);
        return before - rows.size();
    }

    /**
     * Returns the five items a user added most recently.
     *
     * @param userId the id of the user
     * @return up to five items, newest first
     * @throws SQLException if the file cannot be read
     */
    public List<Media> getRecentMedia(int userId)
            throws SQLException {

        List<Media> result = getAllMedia(userId);

        return new ArrayList<>(
                result.subList(0, Math.min(5, result.size()))
        );
    }

    /**
     * Deletes every item that belongs to a user. Used when an account is
     * deleted.
     *
     * @param userId the id of the user
     * @return how many items were deleted
     * @throws SQLException if the file cannot be read or written
     */
    public int deleteAllMediaForUser(int userId)
            throws SQLException {

        List<String[]> rows = readSafely();
        int before = rows.size();

        rows.removeIf(row -> number(row, 1) == userId);

        writeSafely(rows);
        return before - rows.size();
    }

    /**
     * Reads all rows of the media file.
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
            throw new SQLException("Could not read media", e);
        }
    }

    /**
     * Writes all rows to the media file, replacing its contents.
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
    private void writeSafely(List<String[]> rows) throws SQLException {
        try {
            writeRows(rows);
        } catch (IOException e) {
            throw new SQLException("Could not update media", e);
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
     * Replaces null text with an empty string.
     *
     * @param value text that may be null
     * @return the text, or an empty string if it is null
     */
    private String safe(String value) {
        return value == null ? "" : value;
    }

    /**
     * Converts one row of the file into a Media object. Missing columns become
     * empty text and an empty release year becomes null.
     *
     * @param r the row
     * @return the Media object
     * @throws NumberFormatException if the release year column is not a number
     */
    private Media toMedia(String[] r) {
        Integer year = r.length > 7 && !r[7].isBlank()
                ? Integer.valueOf(r[7]) : null;

        return new Media(
                number(r, 0),
                number(r, 1),
                get(r, 2),
                get(r, 3),
                get(r, 4),
                get(r, 5),
                get(r, 6),
                year,
                get(r, 8)
        );
    }

    /**
     * Reads one text column of a row.
     *
     * @param row the row
     * @param i   the column number, starting at 0
     * @return the text, or an empty string if the row is too short
     */
    private String get(String[] row, int i) {
        return row.length > i ? row[i] : "";
    }
}