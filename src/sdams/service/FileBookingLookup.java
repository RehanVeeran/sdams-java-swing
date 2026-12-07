package sdams.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * Reads data/bookings.txt directly. Only bookings whose status is CONFIRMED (or BOOKED) are
 * returned, so CANCELLED bookings never appear on the attendance screen.
 * The file is re-read on every call, so new bookings show up straight away.
 */
public class FileBookingLookup implements BookingLookup {

    // The Student module (Booking.CONFIRMED) writes CONFIRMED; BOOKED is kept for older lines.
    private static final String ACTIVE_STATUS = "CONFIRMED";
    private static final String OLD_ACTIVE_STATUS = "BOOKED";

    private final Path file;

    public FileBookingLookup() {
        this(Paths.get("data", "bookings.txt"));
    }

    public FileBookingLookup(Path file) {
        this.file = file;
    }

    @Override
    public List<String> findClassIds() {
        TreeSet<String> ids = new TreeSet<>();
        for (BookingRecord b : loadActive()) ids.add(b.getClassId());
        return new ArrayList<>(ids);
    }

    @Override
    public List<LocalDate> findDates(String classId) {
        TreeSet<LocalDate> dates = new TreeSet<>();
        for (BookingRecord b : loadActive()) {
            if (b.getClassId().equals(classId)) dates.add(b.getClassDate());
        }
        return new ArrayList<>(dates);
    }

    @Override
    public List<BookingRecord> findBooked(String classId, LocalDate date) {
        List<BookingRecord> result = new ArrayList<>();
        for (BookingRecord b : loadActive()) {
            if (b.getClassId().equals(classId) && b.getClassDate().equals(date)) {
                result.add(b);
            }
        }
        return result;
    }

    private List<BookingRecord> loadActive() {
        List<BookingRecord> result = new ArrayList<>();
        if (!Files.exists(file)) return result;
        try (BufferedReader r = Files.newBufferedReader(file)) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                try {
                    BookingRecord b = BookingRecord.fromFileString(line);
                    if (ACTIVE_STATUS.equalsIgnoreCase(b.getStatus())
                            || OLD_ACTIVE_STATUS.equalsIgnoreCase(b.getStatus())) result.add(b);
                } catch (RuntimeException badLine) {
                    // skip a malformed line instead of crashing the screen
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return result;
    }
}
