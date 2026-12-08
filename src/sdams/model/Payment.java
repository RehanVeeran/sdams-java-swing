package sdams.model;

import java.time.LocalDate;

/**
 * A payment for one booking; cancelling a paid booking marks it REFUNDED (never deleted).
 * File line (data/payments.txt): PAYMENT_ID|BOOKING_ID|AMOUNT|DATE|STATUS|METHOD
 * The METHOD column is new and optional when reading: older 5-field lines get method "-".
 */
public class Payment implements Storable {
    public static final String PAID = "PAID";
    public static final String REFUNDED = "REFUNDED";
    public static final String NO_METHOD = "-";
    public static final String[] METHODS = {"Cash", "Card", "E-Wallet"};

    private final String id;
    private final String bookingId;
    private final double amount;
    private final LocalDate date;
    private String status;
    private final String method;

    public Payment(String id, String bookingId, double amount, LocalDate date, String status, String method) {
        this.id = id;
        this.bookingId = bookingId;
        this.amount = amount;
        this.date = date;
        this.status = status;
        this.method = method;
    }

    @Override public String getId() { return id; }
    public String getBookingId() { return bookingId; }
    public double getAmount() { return amount; }
    public LocalDate getDate() { return date; }
    public String getStatus() { return status; }
    public String getMethod() { return method; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toFileString() {
        return String.join("|", id, bookingId, String.format("%.2f", amount), date.toString(), status, method);
    }

    public static Payment fromLine(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length != 5 && p.length != 6)
            throw new IllegalArgumentException("Expected 5 or 6 fields but found " + p.length);
        String method = (p.length == 6 && !p[5].isBlank()) ? p[5].trim() : NO_METHOD;
        return new Payment(p[0].trim(), p[1].trim(), Double.parseDouble(p[2].trim()),
                LocalDate.parse(p[3].trim()), p[4].trim(), method);
    }
}
