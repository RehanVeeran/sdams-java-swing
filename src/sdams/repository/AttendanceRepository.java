package sdams.repository;

import sdams.model.Attendance;
import sdams.model.Attendance.Status;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

public class AttendanceRepository {

    private static final Path FILE = Paths.get("data", "attendance.csv");
    private final List<Attendance> records = new ArrayList<>();

    public AttendanceRepository() {
        load();
    }

    // ---------- SAVE (rejects duplicate for the same booking) ----------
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

    // ---------- REPORT TOTALS: {present, absent, late} grouped by student or class ----------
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
        int[] t = totals.computeIfAbsent(key, k -> new int[3]);
        t[s.ordinal()]++;   // 0 = PRESENT, 1 = ABSENT, 2 = LATE
    }

    // ---------- FILE STORAGE ----------
    private void load() {
        if (!Files.exists(FILE)) return;
        try (BufferedReader r = Files.newBufferedReader(FILE)) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] p = line.split(",");
                records.add(new Attendance(p[0], p[1], p[2], p[3],
                        LocalDate.parse(p[4]), Status.valueOf(p[5])));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void persist() {
        try (BufferedWriter w = Files.newBufferedWriter(FILE)) {
            for (Attendance a : records) {
                w.write(String.join(",", a.getAttendanceId(), a.getBookingId(),
                        a.getStudentId(), a.getClassId(),
                        a.getClassDate().toString(), a.getStatus().name()));
                w.newLine();
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
