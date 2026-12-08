package sdams.ui.student;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import sdams.exception.DataAccessException;
import sdams.model.Booking;
import sdams.model.Payment;
import sdams.model.User;
import sdams.repository.BookingRepository;
import sdams.repository.PaymentRepository;
import sdams.repository.UserRepository;
import sdams.util.IdGenerator;
import sdams.util.Validator;

/**
 * All student booking and payment rules in one place (the screens only call this).
 * Seats left = class capacity - confirmed bookings for that class on that date, so counts never drift.
 */
public class BookingService {
    public static final String UNPAID = "UNPAID";

    private final BookingRepository bookings = new BookingRepository();
    private final PaymentRepository payments = new PaymentRepository();
    private final ClassCatalog classes = new ClassCatalog();
    private final UserRepository users = new UserRepository();

    // ---------- queries ----------

    /** Classes a student can still book: not cancelled and, for a dated session, not started yet. */
    public List<ClassInfo> availableClasses() throws DataAccessException {
        return classes.search(c -> !c.isCancelled()
                && (c.getDate() == null || isUpcoming(c.getDate(), c.getStartTime())));
    }

    public Optional<ClassInfo> findClass(String classId) throws DataAccessException {
        return classes.findById(classId);
    }

    /** Instructor name from users.txt, or the ID itself when that instructor has no account. */
    public String instructorName(String instructorId) {
        try {
            return users.findById(instructorId).map(User::getName).orElse(instructorId);
        } catch (DataAccessException e) {
            return instructorId;
        }
    }

    public int seatsLeft(ClassInfo c, LocalDate date) throws DataAccessException {
        int taken = bookings.search(b -> b.isActive() && b.getClassId().equals(c.getId())
                && b.getDate().equals(date)).size();
        return c.getCapacity() - taken;
    }

    public List<Booking> myBookings(String studentId) throws DataAccessException {
        return bookings.findByStudent(studentId);
    }

    /** PAID / REFUNDED / UNPAID for every booking that has a payment record (one file read). */
    public Map<String, String> paymentStatusByBooking() throws DataAccessException {
        Map<String, String> map = new HashMap<>();
        for (Payment p : payments.findAll()) {
            String old = map.get(p.getBookingId());
            if (Payment.PAID.equals(p.getStatus()) || old == null) map.put(p.getBookingId(), p.getStatus());
        }
        return map;
    }

    public String paymentStatus(Map<String, String> byBooking, String bookingId) {
        return byBooking.getOrDefault(bookingId, UNPAID);
    }

    public List<Booking> unpaidBookings(String studentId) throws DataAccessException {
        Map<String, String> status = paymentStatusByBooking();
        return bookings.search(b -> b.getStudentId().equals(studentId) && b.isActive()
                && !Payment.PAID.equals(status.get(b.getId())));
    }

    /** The student's payments (a payment belongs to a student through its booking). */
    public List<Payment> myPayments(String studentId) throws DataAccessException {
        Set<String> mine = new HashSet<>();
        for (Booking b : bookings.findByStudent(studentId)) mine.add(b.getId());
        return payments.search(p -> mine.contains(p.getBookingId()));
    }

    // ---------- helpers ----------

    /** Upcoming = after today, or today with a known start time that has not passed. */
    public static boolean isUpcoming(LocalDate date, LocalTime start) {
        LocalDate today = LocalDate.now();
        if (date.isAfter(today)) return true;
        return date.equals(today) && start != null && start.isAfter(LocalTime.now());
    }

    private static LocalDate parseDate(String text) throws BookingException {
        String err = Validator.date(text);
        if (err != null) throw new BookingException(err);
        return LocalDate.parse(text.trim());
    }

    private static boolean overlap(ClassInfo a, ClassInfo b) {
        return a.hasTimes() && b.hasTimes()
                && a.getStartTime().isBefore(b.getEndTime()) && b.getStartTime().isBefore(a.getEndTime());
    }

    /** Booking rules: class open, date upcoming, seats left, no double booking, no time clash. */
    private void checkBookable(String studentId, ClassInfo target, LocalDate date, String ignoreBookingId)
            throws BookingException, DataAccessException {
        if (target.isCancelled())
            throw new BookingException("This class has been cancelled.");
        if (target.getDate() != null && !target.getDate().equals(date))
            throw new BookingException("This class runs only on " + target.getDate() + ".");
        if (!isUpcoming(date, target.getStartTime()))
            throw new BookingException("Choose an upcoming date (the class must not have started)."
                    + (target.getStartTime() == null ? " Without a stored start time, book from tomorrow." : ""));
        if (seatsLeft(target, date) <= 0)
            throw new BookingException("No seats left in this class on " + date + ".");
        for (Booking b : bookings.findByStudent(studentId)) {
            if (!b.isActive() || b.getId().equals(ignoreBookingId) || !b.getDate().equals(date)) continue;
            if (b.getClassId().equals(target.getId()))
                throw new BookingException("You have already booked this class on " + date + ".");
            Optional<ClassInfo> other = classes.findById(b.getClassId());
            if (other.isPresent() && overlap(target, other.get()))
                throw new BookingException("Time clash with your booking " + b.getId() + " ("
                        + other.get().getName() + ", " + other.get().getStartTime() + "-"
                        + other.get().getEndTime() + ").");
        }
    }

    private Booking ownActiveBooking(String studentId, String bookingId)
            throws BookingException, DataAccessException {
        Booking b = bookings.findById(bookingId)
                .orElseThrow(() -> new BookingException("Booking not found."));
        if (!b.getStudentId().equals(studentId))
            throw new BookingException("This booking belongs to another student.");
        if (!b.isActive())
            throw new BookingException("This booking is already cancelled.");
        return b;
    }

    private boolean isPaid(String bookingId) throws DataAccessException {
        return Payment.PAID.equals(paymentStatusByBooking().get(bookingId));
    }

    // ---------- actions ----------

    public Booking book(String studentId, String classId, String dateText)
            throws BookingException, DataAccessException {
        LocalDate date = parseDate(dateText);
        ClassInfo c = classes.findById(classId)
                .orElseThrow(() -> new BookingException("Class not found."));
        checkBookable(studentId, c, date, null);
        Booking b = new Booking(IdGenerator.nextId("BKG", bookings.findAllIds()), studentId, classId,
                date, Booking.CONFIRMED);
        bookings.add(b);
        return b;
    }

    /**
     * Used when an Instructor cancels a class: every active booking of that class is cancelled
     * and its paid payment becomes REFUNDED. Returns how many bookings were cancelled.
     */
    public int cancelAllForClass(String classId) throws DataAccessException {
        int count = 0;
        for (Booking b : bookings.findAll()) {
            if (!b.getClassId().equals(classId) || !b.isActive()) continue;
            for (Payment p : payments.findByBooking(b.getId())) {
                if (Payment.PAID.equals(p.getStatus())) {
                    p.setStatus(Payment.REFUNDED);
                    payments.update(p);
                }
            }
            b.setStatus(Booking.CANCELLED);
            bookings.update(b);
            count++;
        }
        return count;
    }

    /** Cancel only before the class starts. A paid booking's payment becomes REFUNDED. */
    public void cancel(String studentId, String bookingId) throws BookingException, DataAccessException {
        Booking b = ownActiveBooking(studentId, bookingId);
        LocalTime start = classes.findById(b.getClassId()).map(ClassInfo::getStartTime).orElse(null);
        if (!isUpcoming(b.getDate(), start))
            throw new BookingException("The class has started or is today, so it can no longer be cancelled.");
        for (Payment p : payments.findByBooking(bookingId)) {
            if (Payment.PAID.equals(p.getStatus())) {
                p.setStatus(Payment.REFUNDED);
                payments.update(p);
            }
        }
        b.setStatus(Booking.CANCELLED);
        bookings.update(b);
    }

    /** Move a booking to another upcoming class and/or date (all booking rules apply to the new slot). */
    public void reschedule(String studentId, String bookingId, String newClassId, String newDateText)
            throws BookingException, DataAccessException {
        Booking b = ownActiveBooking(studentId, bookingId);
        ClassInfo old = classes.findById(b.getClassId()).orElse(null);
        if (!isUpcoming(b.getDate(), old == null ? null : old.getStartTime()))
            throw new BookingException("The booked class has started or is today, so it cannot be rescheduled.");
        LocalDate newDate = parseDate(newDateText);
        if (b.getClassId().equals(newClassId) && b.getDate().equals(newDate))
            throw new BookingException("Choose a different class or date.");
        ClassInfo target = classes.findById(newClassId)
                .orElseThrow(() -> new BookingException("Class not found."));
        checkBookable(studentId, target, newDate, bookingId);
        if (old != null && isPaid(bookingId) && target.getFee() > old.getFee())
            throw new BookingException("The new class costs more than what you paid. "
                    + "Choose a class with the same or lower fee.");
        b.setClassId(newClassId);
        b.setDate(newDate);
        bookings.update(b);
    }

    /** Pay for an unpaid booking: validates method and amount, saves, and the booking counts as paid. */
    public Payment pay(String studentId, String bookingId, String method, String amountText)
            throws BookingException, DataAccessException {
        Booking b = ownActiveBooking(studentId, bookingId);
        if (isPaid(bookingId))
            throw new BookingException("This booking is already paid.");
        boolean validMethod = false;
        for (String m : Payment.METHODS) validMethod |= m.equals(method);
        if (!validMethod) throw new BookingException("Choose a payment method.");
        String amountError = Validator.positiveNumber(amountText, "Amount");
        if (amountError != null) throw new BookingException(amountError);
        double amount = Double.parseDouble(amountText.trim());
        ClassInfo c = classes.findById(b.getClassId())
                .orElseThrow(() -> new BookingException("Class not found."));
        if (Math.abs(amount - c.getFee()) > 0.005)
            throw new BookingException(String.format("Amount must be exactly RM %.2f.", c.getFee()));
        Payment p = new Payment(IdGenerator.nextId("PAY", payments.findAllIds()), bookingId, amount,
                LocalDate.now(), Payment.PAID, method);
        payments.add(p);
        return p;
    }
}
