package sdams.repository;

import sdams.model.Rating;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class RatingRepository {

    private static final Path FILE = Paths.get("data", "ratings.csv");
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

    // ---------- FIND BY INSTRUCTOR (useful for viewing an instructor's ratings) ----------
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
                // limit 6 so commas inside the comment are kept
                String[] p = line.split(",", 6);
                String comment = p.length > 5 ? p[5] : "";
                ratings.add(new Rating(p[0], p[1], p[2], p[3],
                        Integer.parseInt(p[4]), comment));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void persist() {
        try (BufferedWriter w = Files.newBufferedWriter(FILE)) {
            for (Rating r : ratings) {
                // newlines would break the one-record-per-line format
                String safeComment = r.getComment().replace("\r", " ").replace("\n", " ");
                w.write(String.join(",", r.getRatingId(), r.getStudentId(),
                        r.getInstructorId(), r.getClassId(),
                        String.valueOf(r.getScore()), safeComment));
                w.newLine();
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}