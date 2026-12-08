package sdams.service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Collectors;

import sdams.exception.DataAccessException;
import sdams.model.PaymentRecord;
import sdams.model.Role;
import sdams.model.User;
import sdams.repository.UserRepository;

/**
 * Administrator: view and search past payments.
 *
 * payments.txt only stores PAYMENT_ID|BOOKING_ID|AMOUNT|DATE|STATUS, so each payment
 * is joined with bookings.txt (student, class), classes.txt (class name, discipline)
 * and users.txt (student name) to give a readable record.
 */
public class PaymentRecordService {

    static final String PAYMENTS_FILE = "payments.txt";
    static final String BOOKINGS_FILE = "bookings.txt";
    static final String CLASSES_FILE = "classes.txt";
    /** Older sample data kept student names here; used only if a student is missing from users.txt. */
    static final String STUDENTS_FILE = "students.txt";

    public static final String ALL = "All";

    private final UserRepository userRepository;

    public PaymentRecordService() {
        this(new UserRepository());
    }

    public PaymentRecordService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** All payment records, newest first. */
    public List<PaymentRecord> loadAll() throws DataAccessException {
        DataTable payments = DataTable.read(PAYMENTS_FILE);
        DataTable bookings = DataTable.read(BOOKINGS_FILE);
        DataTable classes = DataTable.read(CLASSES_FILE);

        Map<String, String[]> bookingById = index(bookings, "BOOKING_ID");
        Map<String, String[]> classById = index(classes, "CLASS_ID");
        Map<String, String> studentNames = studentNames();

        List<PaymentRecord> records = new ArrayList<>();
        for (String[] p : payments.getRows()) {
            String bookingId = payments.get(p, "BOOKING_ID");
            String[] booking = bookingById.get(bookingId);
            String studentId = booking == null ? "-" : bookings.get(booking, "STUDENT_ID");
            String classId = booking == null ? "-" : bookings.get(booking, "CLASS_ID");
            String[] cls = classById.get(classId);

            records.add(new PaymentRecord(
                    payments.get(p, "PAYMENT_ID"),
                    bookingId,
                    parseDate(payments.get(p, "DATE")),
                    studentId,
                    studentNames.getOrDefault(studentId, "(unknown)"),
                    classId,
                    cls == null ? "(unknown class)" : className(classes, cls),
                    cls == null ? "-" : classes.get(cls, "DISCIPLINE"),
                    parseAmount(payments.get(p, "AMOUNT")),
                    payments.get(p, "STATUS").toUpperCase()));
        }
        records.sort(Comparator.comparing(PaymentRecord::getDate,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return records;
    }

    /**
     * The class name. classes.txt from the Instructor module has no NAME column,
     * so the class is shown as "Discipline (date start)", like the rest of SDAMS.
     */
    private static String className(DataTable classes, String[] cls) {
        String name = classes.get(cls, "NAME");
        if (!name.isEmpty()) {
            return name;
        }
        String date = classes.get(cls, "DATE");
        String start = classes.get(cls, "START");
        String label = classes.get(cls, "DISCIPLINE");
        if (!date.isEmpty()) {
            label += " (" + date + (start.isEmpty() ? "" : " " + start) + ")";
        }
        return label;
    }

    /**
     * Filters records in memory.
     * @param month 1-12, or 0 for all months
     * @param year  e.g. 2026, or 0 for all years
     */
    public List<PaymentRecord> filter(List<PaymentRecord> records, String keyword, String discipline,
                                      String status, int month, int year) {
        return records.stream()
                .filter(r -> r.matches(keyword))
                .filter(r -> isAll(discipline) || r.getDiscipline().equalsIgnoreCase(discipline))
                .filter(r -> isAll(status) || r.getStatus().equalsIgnoreCase(status))
                .filter(r -> month == 0 || (r.getDate() != null && r.getDate().getMonthValue() == month))
                .filter(r -> year == 0 || (r.getDate() != null && r.getDate().getYear() == year))
                .collect(Collectors.toList());
    }

    public Summary summarise(List<PaymentRecord> records) {
        double paid = 0;
        double refunded = 0;
        for (PaymentRecord r : records) {
            if (r.isPaid()) {
                paid += r.getAmount();
            } else if (r.isRefunded()) {
                refunded += r.getAmount();
            }
        }
        return new Summary(records.size(), paid, refunded);
    }

    // ---------- Values for the filter drop-downs ----------

    public List<String> disciplines(List<PaymentRecord> records) {
        return distinct(records.stream().map(PaymentRecord::getDiscipline).collect(Collectors.toList()));
    }

    public List<String> statuses(List<PaymentRecord> records) {
        return distinct(records.stream().map(PaymentRecord::getStatus).collect(Collectors.toList()));
    }

    public List<Integer> years(List<PaymentRecord> records) {
        TreeSet<Integer> years = new TreeSet<>(Comparator.reverseOrder());
        for (PaymentRecord r : records) {
            if (r.getDate() != null) {
                years.add(r.getDate().getYear());
            }
        }
        return new ArrayList<>(years);
    }

    // ---------- Helpers ----------

    private Map<String, String> studentNames() throws DataAccessException {
        Map<String, String> names = new HashMap<>();
        DataTable legacy = DataTable.read(STUDENTS_FILE);
        for (String[] row : legacy.getRows()) {
            names.put(legacy.get(row, "STUDENT_ID"), legacy.get(row, "NAME"));
        }
        for (User u : userRepository.search(u -> u.getRole() == Role.STUDENT)) {
            names.put(u.getId(), u.getName());      // users.txt wins over the old file
        }
        return names;
    }

    private static Map<String, String[]> index(DataTable table, String keyColumn) {
        Map<String, String[]> map = new HashMap<>();
        for (String[] row : table.getRows()) {
            map.put(table.get(row, keyColumn), row);
        }
        return map;
    }

    private static List<String> distinct(List<String> values) {
        return new ArrayList<>(new TreeSet<>(values.stream()
                .filter(v -> v != null && !v.isBlank() && !"-".equals(v))
                .collect(Collectors.toList())));
    }

    private static boolean isAll(String value) {
        return value == null || value.isBlank() || ALL.equals(value);
    }

    private static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException e) {
            return null;                 // bad date: record still shown, sorted last
        }
    }

    private static double parseAmount(String text) {
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** Totals shown under the table. */
    public static final class Summary {
        private final int count;
        private final double paidTotal;
        private final double refundedTotal;

        public Summary(int count, double paidTotal, double refundedTotal) {
            this.count = count;
            this.paidTotal = paidTotal;
            this.refundedTotal = refundedTotal;
        }

        public int getCount()            { return count; }
        public double getPaidTotal()     { return paidTotal; }
        public double getRefundedTotal() { return refundedTotal; }
    }
}
