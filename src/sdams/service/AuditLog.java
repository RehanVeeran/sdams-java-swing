package sdams.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import sdams.util.FileTable;

/**
 * The Activity Log: who did what and when.
 * Each line of data/audit_log.txt:  date time | user | action | details
 */
public final class AuditLog {

    public static final Path FILE = Paths.get("data", "audit_log.txt");
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private AuditLog() { }

    /** Adds one event. Never throws: a logging problem must not stop the real action. */
    public static void record(String user, String action, String details) {
        String line = LocalDateTime.now().format(STAMP) + "|" + clean(user) + "|"
                + clean(action) + "|" + clean(details) + System.lineSeparator();
        try {
            Files.write(FILE, line.getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ex) {
            System.err.println("Could not write the activity log: " + ex.getMessage());
        }
    }

    /** All events, newest first. Each row: time, user, action, details. */
    public static List<String[]> readAll() throws IOException {
        List<String[]> rows = new ArrayList<>();
        if (!Files.exists(FILE)) {
            return rows;
        }
        for (String[] r : FileTable.read(FILE)) {
            String[] row = new String[4];
            for (int i = 0; i < 4; i++) {
                row[i] = i < r.length ? r[i] : "";
            }
            rows.add(row);
        }
        Collections.reverse(rows);
        return rows;
    }

    private static String clean(String s) {
        return s == null ? "" : s.replace('|', '/').replace('\n', ' ').replace('\r', ' ').trim();
    }
}
