package sdams.repository;

import sdams.model.Rating;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class RatingRepository {

    private static final Path FILE = Paths.get("data", "ratings.txt");
    private final List<Rating> ratings = new ArrayList<>();

    public RatingRepository() {
        load();
    }

    // ---------- SAVE (one rating per student per class) ----------
    public void save(Rating r) {
        if (hasRated(r.getStudentId(), r.getClassId())) {
            throw new IllegalStateException(
                "Student " + r.getStudentId() + " has already rated class " + r.getClassId());
        }
        ratings.add(r);
        persist();
    }

    // ---------- CHECK DUPLICATE ----------
    public boolean hasRated(String studentId, String classId) {
        for (Rating r : ratings) {
            if (r.getStudentId().equals(studentId) && r.getClassId().equals(classId)) {
                return true;
            }
        }
        return false;
    }

    // ---------- FIND BY STUDENT ("my past ratings") ----------
    public List<Rating> findByStudent(String studentId) {
        List<Rating> result = new ArrayList<>();
        for (Rating r : ratings) {
            if (r.getStudentId().equals(studentId)) result.add(r);
        }
        return result;
    }

    // ---------- FIND BY INSTRUCTOR ----------
    public List<Rating> findByInstructor(String instructorId) {
        List<Rating> result = new ArrayList<>();
        for (Rating r : ratings) {
            if (r.getInstructorId().equals(instructorId)) result.add(r);
        }
        return result;
    }

    // ---------- NEXT ID ----------
    public String nextId() {
        return "R" + (ratings.size() + 1);
    }

    // ---------- FILE STORAGE ----------
    private void load() {
        if (!Files.exists(FILE)) return;
        try (BufferedReader reader = Files.newBufferedReader(FILE)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                ratings.add(Rating.fromFileString(line));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void persist() {
        try (BufferedWriter w = Files.newBufferedWriter(FILE)) {
            for (Rating r : ratings) {
                w.write(r.toFileString());
                w.newLine();
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}