package sdams.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Reads class details from data/classes.txt.
 * Line format: classId|discipline|instructor|date|start|end|room|capacity|fee|status
 * The file only stores the instructor's name, so the name is used as the instructor ID.
 */
public class FileClassInfoLookup implements ClassInfoLookup {

    private static final int ID = 0;
    private static final int DISCIPLINE = 1;
    private static final int INSTRUCTOR = 2;
    private static final int DATE = 3;
    private static final int START = 4;

    private final Path file;

    public FileClassInfoLookup() {
        this(Paths.get("data", "classes.txt"));
    }

    public FileClassInfoLookup(Path file) {
        this.file = file;
    }

    @Override
    public String getClassName(String classId) {
        String[] p = find(classId);
        if (p == null) return classId;
        return p[DISCIPLINE] + " (" + p[DATE] + " " + p[START] + ")";
    }

    @Override
    public String getInstructorId(String classId) {
        String[] p = find(classId);
        return p == null ? "" : p[INSTRUCTOR];
    }

    @Override
    public String getDiscipline(String classId) {
        String[] p = find(classId);
        return p == null ? "" : p[DISCIPLINE];
    }

    /** Returns the fields of the line for this class, or null if not found. */
    private String[] find(String classId) {
        if (classId == null || !Files.exists(file)) return null;
        try (BufferedReader r = Files.newBufferedReader(file)) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split("\\|", -1);
                if (p.length > START && p[ID].trim().equals(classId.trim())) {
                    for (int i = 0; i < p.length; i++) p[i] = p[i].trim();
                    return p;
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return null;
    }
}
