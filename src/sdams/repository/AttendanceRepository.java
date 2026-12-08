package sdams.repository;

import sdams.model.Attendance;
import sdams.model.Attendance.Status;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.TreeMap;

public class AttendanceRepository {

    private static final Path FILE = Paths.get("data", "attendance.txt");
    private final List<Attendance> records = new ArrayList<>();

    public AttendanceRepository() {
        load();
    }

    // ---------- SAVE (no duplicate booking, no future class date) ----------
    public void save(Attendance a) {
        if (findByBooking(a.getBookingId()) != null) {
            throw new IllegalStateException(
                "Attendance already recorded for booking " + a.getBookingId());
        }
        if (a.getClassDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                "Cannot take attendance before the class date.");
        }
        records.add(a);
        persist();
    }

    // ---------- UPDATE (corrections) ----------
    public void updateStatus(String bookingId, Status newStatus) {
        Attendance a = findByBooking(bookingId);
        if (a == null) {
            throw new NoSuchElementException("No record for booking " + bookingId);
        }
        a.setStatus(newStatus);
        persist();
    }

    // ---------- FIND BY BOOKING ----------
    public Attendance findByBooking(String bookingId) {
        for (Attendance a : records) {
            if (a.getBookingId().equals(bookingId)) return a;
        }
        return null;
    }

    // ---------- GET ALL ----------
    public List<Attendance> findAll() {
        return new ArrayList<>(records);
    }

    // ---------- COMBINED-FILTER SEARCH (pass null to skip a filter) ----------
    public List<Attendance> search(String studentId, String classId,
                                   LocalDate date, Status status) {
        List<Attendance> result = new ArrayList<>();
        for (Attendance a : records) {
            if (studentId != null && !a.getStudentId().equals(studentId)) continue;
            if (classId != null && !a.getClassId().equals(classId)) continue;
            if (date != null && !a.getClassDate().equals(date)) continue;
            if (status != null && a.getStatus() != status) continue;
            result.add(a);
        }
        return result;
    }

    // ---------- NEXT ID ----------
    public String nextId() {
        return "A" + (records.size() + 1);
    }

    // ---------- REPORTS: {present, absent, late} ----------
    public Map<String, int[]> reportByStudent() {
        Map<String, int[]> totals = new TreeMap<>();
        for (Attendance a : records) {
            addToTotals(totals, a.getStudentId(), a.getStatus());
        }
        return totals;
    }

    public Map<String, int[]> reportByClass() {
        Map<String, int[]> totals = new TreeMap<>();
        for (Attendance a : records) {
            addToTotals(totals, a.getClassId(), a.getStatus());
        }
        return totals;
    }

    private void addToTotals(Map<String, int[]> totals, String key, Status s) {
        int[] t = totals.get(key);
        if (t == null) {
            t = new int[3];
            totals.put(key, t);
        }
        t[s.ordinal()]++;   // 0 = PRESENT, 1 = ABSENT, 2 = LATE
    }

    // ---------- FILE STORAGE ----------
    private void load() {
        if (!Files.exists(FILE)) return;
        try (BufferedReader r = Files.newBufferedReader(FILE)) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                records.add(Attendance.fromFileString(line));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void persist() {
        try (BufferedWriter w = Files.newBufferedWriter(FILE)) {
            for (Attendance a : records) {
                w.write(a.toFileString());
                w.newLine();
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
