package sdams.model;

import java.time.LocalDate;

public class Attendance {

    public enum Status { PRESENT, ABSENT, LATE }

    private String attendanceId;
    private String bookingId;   // links to Member 3's booking (prevents duplicates)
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

    public String getAttendanceId() { return attendanceId; }
    public String getBookingId() { return bookingId; }
    public String getStudentId() { return studentId; }
    public String getClassId() { return classId; }
    public LocalDate getClassDate() { return classDate; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; } // for corrections
}