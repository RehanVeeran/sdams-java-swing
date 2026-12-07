package sdams.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import sdams.util.FileTable;

/**
 * Builds the revenue figures from the files owned by your teammates.
 * Only PAID payments count; refunds are ignored.
 *
 * The columns are found by the NAMES in each file's header line, so the files can have
 * their columns in any order. What it looks for:
 *   payments.txt : first column = payment id; a column with BOOKING, AMOUNT, DATE, STATUS in its name
 *   bookings.txt : first column = booking id; a column with STUDENT and one with CLASS in its name
 *   classes.txt  : first column = class id; a column with NAME (or TITLE) and one with DISCIPLINE (or TYPE)
 *   students.txt : first column = student id; a column with NAME (optional)
 *   users.txt    : student names (ID|NAME|...), used when students.txt is missing
 * classes.txt from the Instructor module has no NAME column, so the class is shown as
 * "Discipline (date start)".
 * If a file has no header line, the default positions are 1, 2, 3, 4 as listed above.
 */
public class RevenueService {

    public static final Path PAYMENTS = Paths.get("data", "payments.txt");
    public static final Path BOOKINGS = Paths.get("data", "bookings.txt");
    public static final Path CLASSES = Paths.get("data", "classes.txt");
    public static final Path STUDENTS = Paths.get("data", "students.txt");
    public static final Path USERS = Paths.get("data", "users.txt");

    /** One counted payment, already joined with the student and class. */
    public static class Line {
        public final LocalDate date;
        public final String paymentId;
        public final String student;
        public final String className;
        public final String discipline;
        public final double amount;

        Line(LocalDate date, String paymentId, String student, String className,
             String discipline, double amount) {
            this.date = date;
            this.paymentId = paymentId;
            this.student = student;
            this.className = className;
            this.discipline = discipline;
            this.amount = amount;
        }
    }

    /** All PAID payments, newest first. */
    public List<Line> paidLines() throws IOException {
        requireFile(PAYMENTS);

        Map<String, String> studentNames = new HashMap<>();
        if (Files.exists(USERS)) {
            for (String[] r : FileTable.read(USERS)) {
                studentNames.put(col(r, 0), col(r, 1));
            }
        }
        if (Files.exists(STUDENTS)) {
            FileTable.Table t = FileTable.readTable(STUDENTS);
            int name = FileTable.column(t.header, 1, "NAME");
            for (String[] r : t.rows) {
                studentNames.put(col(r, 0), col(r, name));
            }
        }
        Map<String, String[]> classes = new HashMap<>();
        if (Files.exists(CLASSES)) {
            FileTable.Table t = FileTable.readTable(CLASSES);
            int name = FileTable.column(t.header, -1, "NAME", "TITLE");
            int discipline = FileTable.column(t.header, 2, "DISCIPLINE", "TYPE", "CATEGORY", "SPORT");
            int date = FileTable.column(t.header, -1, "DATE");
            int start = FileTable.column(t.header, -1, "START");
            for (String[] r : t.rows) {
                String label;
                if (name >= 0) {
                    label = col(r, name);
                } else if (date >= 0) {
                    label = col(r, discipline) + " (" + col(r, date)
                            + (start >= 0 ? " " + col(r, start) : "") + ")";
                } else {
                    label = col(r, discipline);
                }
                classes.put(col(r, 0), new String[] {label, col(r, discipline)});
            }
        }
        Map<String, String[]> bookings = new HashMap<>();
        if (Files.exists(BOOKINGS)) {
            FileTable.Table t = FileTable.readTable(BOOKINGS);
            int student = FileTable.column(t.header, 1, "STUDENT");
            int cls = FileTable.column(t.header, 2, "CLASS");
            for (String[] r : t.rows) {
                bookings.put(col(r, 0), new String[] {col(r, student), col(r, cls)});
            }
        }

        FileTable.Table payments = FileTable.readTable(PAYMENTS);
        int bookingCol = FileTable.column(payments.header, 1, "BOOKING");
        int amountCol = FileTable.column(payments.header, 2, "AMOUNT", "PRICE", "TOTAL");
        int dateCol = FileTable.column(payments.header, 3, "DATE", "PAID_ON");
        int statusCol = FileTable.column(payments.header, 4, "STATUS");

        List<Line> lines = new ArrayList<>();
        for (String[] p : payments.rows) {
            if (!isCounted(col(p, statusCol))) {
                continue;
            }
            String id = col(p, 0);
            LocalDate date;
            double amount;
            try {
                date = parseDate(col(p, dateCol));
                amount = Double.parseDouble(col(p, amountCol).replace("RM", "").trim());
            } catch (RuntimeException ex) {
                throw new IOException("Payment " + id + " in payments.txt has a bad date or amount.");
            }
            String[] booking = bookings.get(col(p, bookingCol));
            String student = "Unknown";
            String className = "Unknown";
            String discipline = "Unknown";
            if (booking != null) {
                String name = studentNames.get(booking[0]);
                student = name != null ? name : booking[0];
                String[] cls = classes.get(booking[1]);
                if (cls != null) {
                    className = cls[0];
                    discipline = cls[1];
                }
            }
            lines.add(new Line(date, id, student, className, discipline, amount));
        }
        Collections.sort(lines, (x, y) -> {
            int byDate = y.date.compareTo(x.date);
            return byDate != 0 ? byDate : y.paymentId.compareTo(x.paymentId);
        });
        return lines;
    }

    /** PAID (or COMPLETED / SUCCESS, or no status at all) counts. REFUNDED and the rest do not. */
    private static boolean isCounted(String status) {
        String s = status.trim().toUpperCase();
        return s.isEmpty() || s.equals("PAID") || s.equals("COMPLETED") || s.equals("SUCCESS");
    }

    // ---------------------------------------------------------------- helpers on a list

    public static List<Line> inMonth(List<Line> all, YearMonth month) {
        List<Line> result = new ArrayList<>();
        for (Line l : all) {
            if (YearMonth.from(l.date).equals(month)) {
                result.add(l);
            }
        }
        return result;
    }

    public static List<Line> inYear(List<Line> all, int year) {
        List<Line> result = new ArrayList<>();
        for (Line l : all) {
            if (l.date.getYear() == year) {
                result.add(l);
            }
        }
        return result;
    }

    public static double sum(List<Line> lines) {
        double total = 0;
        for (Line l : lines) {
            total += l.amount;
        }
        return total;
    }

    /** Revenue for January..December of one year. */
    public static double[] monthlyTotals(List<Line> all, int year) {
        double[] totals = new double[12];
        for (Line l : inYear(all, year)) {
            totals[l.date.getMonthValue() - 1] += l.amount;
        }
        return totals;
    }

    /** Number of counted payments for January..December of one year. */
    public static int[] monthlyCounts(List<Line> all, int year) {
        int[] counts = new int[12];
        for (Line l : inYear(all, year)) {
            counts[l.date.getMonthValue() - 1]++;
        }
        return counts;
    }

    /** The discipline with the highest revenue in these lines, or null if there are none. */
    public static String topDiscipline(List<Line> lines) {
        Map<String, Double> totals = new HashMap<>();
        for (Line l : lines) {
            Double old = totals.get(l.discipline);
            totals.put(l.discipline, (old == null ? 0 : old) + l.amount);
        }
        String best = null;
        for (Map.Entry<String, Double> e : totals.entrySet()) {
            if (best == null || e.getValue() > totals.get(best)) {
                best = e.getKey();
            }
        }
        return best;
    }

    public static double disciplineTotal(List<Line> lines, String discipline) {
        double total = 0;
        for (Line l : lines) {
            if (l.discipline.equals(discipline)) {
                total += l.amount;
            }
        }
        return total;
    }

    /** Years that have payments, oldest first. */
    public static List<Integer> yearsIn(List<Line> all) {
        TreeSet<Integer> years = new TreeSet<>();
        for (Line l : all) {
            years.add(l.date.getYear());
        }
        return new ArrayList<>(years);
    }

    // ---------------------------------------------------------------- private

    private static void requireFile(Path p) throws IOException {
        if (!Files.exists(p)) {
            throw new IOException("File not found: " + p);
        }
    }

    private static String col(String[] row, int i) {
        return i < row.length ? row[i] : "";
    }

    /** Accepts 2026-11-12, 12-11-2026, 12/11/2026 and 12/1/2026. */
    static LocalDate parseDate(String text) {
        String day = text.trim().split("[ T]")[0];
        String[] patterns = {"yyyy-MM-dd", "dd-MM-yyyy", "d/M/yyyy", "dd/MM/yyyy"};
        for (String p : patterns) {
            try {
                return LocalDate.parse(day, DateTimeFormatter.ofPattern(p));
            } catch (DateTimeParseException ignored) {
                // try the next pattern
            }
        }
        throw new IllegalArgumentException("Bad date: " + text);
    }
}
