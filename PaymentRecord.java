package sdams.model;

import java.time.LocalDate;

/**
 * One row of the Administrator's Payment Records screen: a payment joined with
 * its booking, student and class. Read-only (no setters), because the
 * Administrator can only view and search payments.
 */
public class PaymentRecord {

    private final String paymentId;
    private final String bookingId;
    private final LocalDate date;
    private final String studentId;
    private final String studentName;
    private final String classId;
    private final String className;
    private final String discipline;
    private final double amount;
    private final String status;

    public PaymentRecord(String paymentId, String bookingId, LocalDate date,
                         String studentId, String studentName, String classId,
                         String className, String discipline, double amount, String status) {
        this.paymentId = paymentId;
        this.bookingId = bookingId;
        this.date = date;
        this.studentId = studentId;
        this.studentName = studentName;
        this.classId = classId;
        this.className = className;
        this.discipline = discipline;
        this.amount = amount;
        this.status = status;
    }

    public String getPaymentId()   { return paymentId; }
    public String getBookingId()   { return bookingId; }
    public LocalDate getDate()     { return date; }
    public String getStudentId()   { return studentId; }
    public String getStudentName() { return studentName; }
    public String getClassId()     { return classId; }
    public String getClassName()   { return className; }
    public String getDiscipline()  { return discipline; }
    public double getAmount()      { return amount; }
    public String getStatus()      { return status; }

    public boolean isPaid()     { return "PAID".equalsIgnoreCase(status); }
    public boolean isRefunded() { return "REFUNDED".equalsIgnoreCase(status); }

    /** True if the keyword appears in the payment, booking, student or class fields. */
    public boolean matches(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return true;
        }
        String k = keyword.trim().toLowerCase();
        return paymentId.toLowerCase().contains(k)
                || bookingId.toLowerCase().contains(k)
                || studentId.toLowerCase().contains(k)
                || studentName.toLowerCase().contains(k)
                || classId.toLowerCase().contains(k)
                || className.toLowerCase().contains(k);
    }
}
