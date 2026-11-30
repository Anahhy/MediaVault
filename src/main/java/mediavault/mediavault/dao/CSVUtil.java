package mediavault.mediavault.dao;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

public class CSVUtil {

    private static final Path DATA_FOLDER = Path.of("data");

    private CSVUtil() {
    }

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
