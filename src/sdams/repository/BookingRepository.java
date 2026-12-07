package sdams.repository;

import java.util.List;
import sdams.exception.DataAccessException;
import sdams.model.Booking;

/** Stores bookings in data/bookings.txt through BaseRepository / FileHandler. */
public class BookingRepository extends BaseRepository<Booking> {

    public static final String FILE_NAME = "bookings.txt";
    public static final String HEADER = "BOOKING_ID|STUDENT_ID|CLASS_ID|DATE|STATUS";

    public BookingRepository() { super(FILE_NAME, HEADER); }

    @Override
    protected Booking parseLine(String line) { return Booking.fromLine(line); }

    public List<Booking> findByStudent(String studentId) throws DataAccessException {
        return search(b -> b.getStudentId().equals(studentId));
    }
}
