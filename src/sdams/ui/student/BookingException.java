package sdams.ui.student;

/** Thrown when a booking/payment business rule is broken; the message is shown to the user. */
public class BookingException extends Exception {
    public BookingException(String message) { super(message); }
}
