package sdams.repository;

import java.util.List;
import sdams.exception.DataAccessException;
import sdams.model.Payment;

/** Stores payments in data/payments.txt through BaseRepository / FileHandler. */
public class PaymentRepository extends BaseRepository<Payment> {

    public static final String FILE_NAME = "payments.txt";
    public static final String HEADER = "PAYMENT_ID|BOOKING_ID|AMOUNT|DATE|STATUS|METHOD";

    public PaymentRepository() { super(FILE_NAME, HEADER); }

    @Override
    protected Payment parseLine(String line) { return Payment.fromLine(line); }

    public List<Payment> findByBooking(String bookingId) throws DataAccessException {
        return search(p -> p.getBookingId().equals(bookingId));
    }
}
