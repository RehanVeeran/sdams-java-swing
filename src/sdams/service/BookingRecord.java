package sdams.service;

import java.time.LocalDate;

/** One line of data/bookings.txt: bookingId|studentId|classId|classDate|status|paymentStatus */
public class BookingRecord {

    private final String bookingId;
    private final String studentId;
    private final String classId;
    private final LocalDate classDate;
    private final String status;
    private final String paymentStatus;

    public BookingRecord(String bookingId, String studentId, String classId,
                         LocalDate classDate, String status, String paymentStatus) {
        this.bookingId = bookingId;
        this.studentId = studentId;
        this.classId = classId;
        this.classDate = classDate;
        this.status = status;
        this.paymentStatus = paymentStatus;
    }

    public String getBookingId() { return bookingId; }
    public String getStudentId() { return studentId; }
    public String getClassId() { return classId; }
    public LocalDate getClassDate() { return classDate; }
    public String getStatus() { return status; }
    public String getPaymentStatus() { return paymentStatus; }

    /** Parses one pipe-separated line. Throws if the line is malformed. */
    public static BookingRecord fromFileString(String line) {
        String[] p = line.split("\\|", -1);
        return new BookingRecord(p[0].trim(), p[1].trim(), p[2].trim(),
                LocalDate.parse(p[3].trim()), p[4].trim(),
                p.length > 5 ? p[5].trim() : "");
    }
}
