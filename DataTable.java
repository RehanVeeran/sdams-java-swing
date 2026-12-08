package sdams.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import sdams.exception.DataAccessException;
import sdams.util.FileHandler;

/**
 * Read-only view of a pipe-separated data file owned by another module
 * (bookings.txt, classes.txt, payments.txt ...).
 *
 * Columns are looked up by their header name, not by position, so the file's
 * owner can add new columns later without breaking the Administrator screens.
 * A missing file is treated as empty and is never created here.
 */
public final class DataTable {

    private final List<String> columns;
    private final List<String[]> rows;

    private DataTable(List<String> columns, List<String[]> rows) {
        this.columns = columns;
        this.rows = rows;
    }

    public static DataTable read(String fileName) throws DataAccessException {
        Path path = Paths.get(FileHandler.DATA_DIR, fileName);
        if (Files.notExists(path)) {
            return new DataTable(Collections.emptyList(), Collections.emptyList());
        }
        try {
            List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
            if (lines.isEmpty()) {
                return new DataTable(Collections.emptyList(), Collections.emptyList());
            }
            List<String> header = Arrays.asList(lines.get(0).trim().split("\\|", -1));
            List<String[]> data = new ArrayList<>();
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);
                if (!line.isBlank()) {
                    data.add(line.split("\\|", -1));
                }
            }
            return new DataTable(header, data);
        } catch (IOException e) {
            throw new DataAccessException("Could not read file: " + path, e);
        }
    }

    public List<String[]> getRows() {
        return rows;
    }

    public boolean hasColumn(String column) {
        return columns.contains(column);
    }

    /** @return the value in the named column, or "" if the column or value is missing. */
    public String get(String[] row, String column) {
        int index = columns.indexOf(column);
        if (index < 0 || index >= row.length) {
            return "";
        }
        return row[index].trim();
    }
}
