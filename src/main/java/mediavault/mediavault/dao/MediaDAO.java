
package mediavault.mediavault.dao;

import mediavault.mediavault.models.Media;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MediaDAO {

    private static final String FILE = "Media.csv";

    private static final String HEADER =
            "id,user_id,title,type,genre,platform,status,release_year,notes";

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

    public Media getMediaById(int id, int userId)
            throws SQLException {

        for (Media media : getAllMedia(userId)) {
            if (media.getId() == id) {
                return media;
            }
        }

        return null;
    }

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

    public List<Media> getRecentMedia(int userId)
            throws SQLException {

        List<Media> result = getAllMedia(userId);

        return new ArrayList<>(
                result.subList(0, Math.min(5, result.size()))
        );
    }

    public int deleteAllMediaForUser(int userId)
            throws SQLException {

        List<String[]> rows = readSafely();
        int before = rows.size();

        rows.removeIf(row -> number(row, 1) == userId);

        writeSafely(rows);
        return before - rows.size();
    }

    private List<String[]> readRows() throws IOException {
        return CSVUtil.read(FILE, HEADER);
    }

    private List<String[]> readSafely() throws SQLException {
        try {
            return readRows();
        } catch (IOException e) {
            throw new SQLException("Could not read media", e);
        }
    }

    private void writeRows(List<String[]> rows) throws IOException {
        CSVUtil.write(FILE, HEADER, rows);
    }

    private void writeSafely(List<String[]> rows) throws SQLException {
        try {
            writeRows(rows);
        } catch (IOException e) {
            throw new SQLException("Could not update media", e);
        }
    }

    private int nextId(List<String[]> rows) {
        int max = 0;

        for (String[] row : rows) {
            max = Math.max(max, number(row, 0));
        }

        return max + 1;
    }

    private int number(String[] row, int index) {
        try {
            return Integer.parseInt(row[index]);
        } catch (Exception e) {
            return -1;
        }
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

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

    private String get(String[] row, int i) {
        return row.length > i ? row[i] : "";
    }
}



