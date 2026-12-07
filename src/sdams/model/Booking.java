package sdams.model;

import java.time.LocalDate;

/**
 * A student's booking of one class on one date. Never deleted: a cancelled booking keeps status CANCELLED.
 * File line (data/bookings.txt): BOOKING_ID|STUDENT_ID|CLASS_ID|DATE|STATUS
 * Whether it is paid is kept in payments.txt, not here.
 */
public class Booking implements Storable {
    public static final String CONFIRMED = "CONFIRMED";
    public static final String CANCELLED = "CANCELLED";

    private final String id;
    private final String studentId;
    private String classId;
    private LocalDate date;
    private String status;

    public Booking(String id, String studentId, String classId, LocalDate date, String status) {
        this.id = id;
        this.studentId = studentId;
        this.classId = classId;
        this.date = date;
        this.status = status;
    }

    @Override public String getId() { return id; }
    public String getStudentId() { return studentId; }
    public String getClassId() { return classId; }
    public LocalDate getDate() { return date; }
    public String getStatus() { return status; }

    public void setClassId(String classId) { this.classId = classId; }
    public void setDate(LocalDate date) { this.date = date; }
    public void setStatus(String status) { this.status = status; }

    public boolean isActive() { return CONFIRMED.equalsIgnoreCase(status); }

    @Override
    public String toFileString() {
        return String.join("|", id, studentId, classId, date.toString(), status);
    }

    public static Booking fromLine(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length != 5) throw new IllegalArgumentException("Expected 5 fields but found " + p.length);
        return new Booking(p[0].trim(), p[1].trim(), p[2].trim(), LocalDate.parse(p[3].trim()), p[4].trim());
    }
}
