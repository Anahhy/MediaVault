package mediavault.mediavault.dao;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

/**
 * Small helper for reading and writing the CSV files in the data folder
 * (users.csv, media.csv and concerts.csv). Every field is written inside
 * double quotes, with any quote inside a field doubled. Each record must fit
 * on one line, so line breaks inside a field are not supported.
 */
public class CSVUtil {

    private static final Path DATA_FOLDER = Path.of("data");

    /**
     * Private constructor. This is a utility class and is never instantiated.
     */
    private CSVUtil() {
    }

    /**
     * Finds a file in the data folder, ignoring upper and lower case in the
     * name, and creates the data folder if it does not exist. If no matching
     * file exists yet, returns the path where it will be created.
     *
     * @param filename the name of the file, for example "users.csv"
     * @return the path of the file
     * @throws IOException if the data folder cannot be created or listed
     */
    private static Path getFile(String filename) throws IOException {
        Files.createDirectories(DATA_FOLDER);


        try (var files = Files.list(DATA_FOLDER)) {
            Path existing = files
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString()
                            .equalsIgnoreCase(filename))
                    .findFirst()
                    .orElse(null);

            if (existing != null) {
                return existing;
            }
        }

        return DATA_FOLDER.resolve(filename);
    }

    /**
     * Reads a CSV file into a list of rows. If the file does not exist it is
     * created containing only the header. The first line (the header) is
     * skipped and blank lines are ignored.
     *
     * @param filename the name of the CSV file, for example "users.csv"
     * @param header   the header line to write if the file has to be created
     * @return one String array per record, in file order
     * @throws IOException if the file cannot be read or created
     */
    public static List<String[]> read(String filename, String header)
            throws IOException {

        Path file = getFile(filename);

        if (!Files.exists(file)) {
            Files.writeString(
                    file,
                    header + System.lineSeparator(),
                    StandardCharsets.UTF_8
            );
        }

        List<String> lines = Files.readAllLines(
                file, StandardCharsets.UTF_8
        );

        List<String[]> rows = new ArrayList<>();


        for (int i = 1; i < lines.size(); i++) {
            if (!lines.get(i).isBlank()) {
                rows.add(parseLine(lines.get(i)));
            }
        }

        return rows;
    }

    /**
     * Overwrites a CSV file with the header followed by the given rows.
     * Every field is wrapped in double quotes and null fields are written as
     * empty.
     *
     * @param filename the name of the CSV file, for example "users.csv"
     * @param header   the header line to write first
     * @param rows     the records to write, one String array per record
     * @throws IOException if the file cannot be written
     */
    public static void write(
            String filename,
            String header,
            List<String[]> rows
    ) throws IOException {

        Path file = getFile(filename);

        List<String> lines = new ArrayList<>();
        lines.add(header);

        for (String[] row : rows) {
            StringJoiner line = new StringJoiner(",");

            for (String field : row) {
                String value = field == null ? "" : field;

                value = value.replace("\"", "\"\"");

                line.add("\"" + value + "\"");
            }

            lines.add(line.toString());
        }

        Files.write(
                file,
                lines,
                StandardCharsets.UTF_8
        );
    }

    /**
     * Splits one line of a CSV file into its fields. Handles fields wrapped
     * in double quotes, commas inside quotes, and doubled quotes ("") that
     * stand for one quote character.
     *
     * @param line one line of the file
     * @return the fields of that line
     */
    private static String[] parseLine(String line) {

        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();

        boolean quoted = false;

        for (int i = 0; i < line.length(); i++) {

            char c = line.charAt(i);

            if (c == '"') {

                if (quoted && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {

                    field.append('"');
                    i++;

                } else {
                    quoted = !quoted;
                }

            } else if (c == ',' && !quoted) {

                fields.add(field.toString());
                field.setLength(0);

            } else {
                field.append(c);
            }
        }

        fields.add(field.toString());

        return fields.toArray(new String[0]);
    }
}