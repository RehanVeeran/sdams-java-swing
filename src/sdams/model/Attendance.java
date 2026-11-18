package sdams.model;

import java.time.LocalDate;

public class Attendance implements Storable {

    public enum Status { PRESENT, ABSENT, LATE }

    private String attendanceId;
    private String bookingId;
    private String studentId;
    private String classId;
    private LocalDate classDate;
    private Status status;

    public Attendance(String attendanceId, String bookingId, String studentId,
                      String classId, LocalDate classDate, Status status) {
        this.attendanceId = attendanceId;
        this.bookingId = bookingId;
        this.studentId = studentId;
        this.classId = classId;
        this.classDate = classDate;
        this.status = status;
    }

    @Override
    public String getId() { return attendanceId; }

    public String getAttendanceId() { return attendanceId; }
    public String getBookingId() { return bookingId; }
    public String getStudentId() { return studentId; }
    public String getClassId() { return classId; }
    public LocalDate getClassDate() { return classDate; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    @Override
    public String toFileString() {
        return String.join("|", attendanceId, bookingId, studentId, classId,
                classDate.toString(), status.name());
    }

    /** Rebuilds an Attendance from one line written by toFileString(). */
    public static Attendance fromFileString(String line) {
        String[] p = line.split("\\|", -1);
        return new Attendance(p[0], p[1], p[2], p[3],
                LocalDate.parse(p[4]), Status.valueOf(p[5]));
    }
}