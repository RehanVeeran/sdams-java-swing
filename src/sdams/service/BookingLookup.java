package sdams.service;

import java.time.LocalDate;
import java.util.List;

/** Gives the attendance screen the bookings it needs (only active, non-cancelled ones). */
public interface BookingLookup {

    /** IDs of classes that have at least one active booking. */
    List<String> findClassIds();

    /** Class dates that have active bookings for this class. */
    List<LocalDate> findDates(String classId);

    /** Active bookings for one class on one date. */
    List<BookingRecord> findBooked(String classId, LocalDate date);
}
