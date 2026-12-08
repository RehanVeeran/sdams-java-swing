package sdams.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads the data files of OTHER modules (payments, bookings, classes, students).
 * Columns are separated by | (or by a comma if the line has no |).
 * A header line such as ID|NAME|... is detected and returned separately.
 * Blank lines and lines starting with # are ignored.
 */
public final class FileTable {

    /** The content of one file: its header (or null) and its records. */
    public static final class Table {
        public final String[] header;
        public final List<String[]> rows;

        Table(String[] header, List<String[]> rows) {
            this.header = header;
            this.rows = rows;
        }
    }

    private FileTable() { }

    public static Table readTable(Path path) throws IOException {
        List<String[]> rows = new ArrayList<>();
        String[] header = null;
        for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
            String t = line.trim();
            if (t.isEmpty() || t.startsWith("#")) {
                continue;
            }
            String[] parts = t.split(t.contains("|") ? "\\|" : ",", -1);
            for (int i = 0; i < parts.length; i++) {
                parts[i] = parts[i].trim();
            }
            if (rows.isEmpty() && header == null && looksLikeHeader(parts)) {
                header = parts;
            } else {
                rows.add(parts);
            }
        }
        return new Table(header, rows);
    }

    /** Records only (the header is dropped). */
    public static List<String[]> read(Path path) throws IOException {
        return readTable(path).rows;
    }

    /** A header's first cell is words like ID or PAYMENT_ID. Real record IDs contain digits. */
    private static boolean looksLikeHeader(String[] cells) {
        return cells.length > 0 && cells[0].matches("^[A-Za-z_ ]+$");
    }

    /** Position of the first header cell containing one of the keywords, else the fallback. */
    public static int column(String[] header, int fallback, String... keywords) {
        if (header != null) {
            for (int i = 0; i < header.length; i++) {
                String h = header[i].toUpperCase().replace(' ', '_');
                for (String k : keywords) {
                    if (h.contains(k)) {
                        return i;
                    }
                }
            }
        }
        return fallback;
    }

    /** Writes all lines safely: to a temp file first, then replaces the real file. */
    public static void write(Path path, List<String> lines) throws IOException {
        Path tmp = Paths.get(path.toString() + ".tmp");
        Files.write(tmp, lines, StandardCharsets.UTF_8);
        Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING);
    }
}
