package sdams.ui.student;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Read-only view of one line of data/classes.txt:
 *   CLASS_ID|NAME|DISCIPLINE|INSTRUCTOR_ID|FEE   (+ optional CAPACITY|START|END|STATUS)
 * A class is a template; the booking carries the date. When the optional columns are missing:
 * capacity = DEFAULT_CAPACITY, no start/end time (so the time-clash check is skipped), status ACTIVE.
 */
public class ClassInfo {
    public static final int DEFAULT_CAPACITY = 20;

    private final String id, name, discipline, instructorId, status;
    private final double fee;
    private final int capacity;
    private final LocalTime startTime, endTime; // may be null
    private LocalDate date;                       // the session date (Instructor format), or null

    public ClassInfo(String id, String name, String discipline, String instructorId, double fee,
                     int capacity, LocalTime startTime, LocalTime endTime, String status) {
        this.id = id; this.name = name; this.discipline = discipline; this.instructorId = instructorId;
        this.fee = fee; this.capacity = capacity; this.startTime = startTime; this.endTime = endTime;
        this.status = status;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDiscipline() { return discipline; }
    public String getInstructorId() { return instructorId; }
    public double getFee() { return fee; }
    public int getCapacity() { return capacity; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public boolean hasTimes() { return startTime != null && endTime != null; }
    public boolean isCancelled() { return "CANCELLED".equalsIgnoreCase(status); }
    /** The one date this class runs on (classes.txt from the Instructor module), or null for a weekly template. */
    public LocalDate getDate() { return date; }

    /**
     * Parses one line; throws on a malformed line.
     * Accepts the shared format written by the Instructor module (ClassSessionRepository):
     *   CLASS_ID|DISCIPLINE|INSTRUCTOR_ID|DATE|START|END|ROOM|CAPACITY|FEE|STATUS
     * and the older student-only format CLASS_ID|NAME|DISCIPLINE|INSTRUCTOR_ID|FEE[...].
     */
    public static ClassInfo fromLine(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length == 10 && p[3].trim().matches("\\d{4}-\\d{2}-\\d{2}")) {
            for (int i = 0; i < p.length; i++) p[i] = p[i].trim();
            String name = p[1] + " (" + p[3] + " " + p[4] + ", " + p[6] + ")";
            ClassInfo c = new ClassInfo(p[0], name, p[1], p[2], Double.parseDouble(p[8]),
                    Integer.parseInt(p[7]), LocalTime.parse(p[4]), LocalTime.parse(p[5]), p[9]);
            c.date = LocalDate.parse(p[3]);
            return c;
        }
        if (p.length < 5) throw new IllegalArgumentException("Expected at least 5 fields but found " + p.length);
        for (int i = 0; i < p.length; i++) p[i] = p[i].trim();
        int capacity = (p.length > 5 && !p[5].isEmpty()) ? Integer.parseInt(p[5]) : DEFAULT_CAPACITY;
        LocalTime start = (p.length > 6 && !p[6].isEmpty()) ? LocalTime.parse(p[6]) : null;
        LocalTime end = (p.length > 7 && !p[7].isEmpty()) ? LocalTime.parse(p[7]) : null;
        String status = (p.length > 8 && !p[8].isEmpty()) ? p[8] : "ACTIVE";
        return new ClassInfo(p[0], p[1], p[2], p[3], Double.parseDouble(p[4]), capacity, start, end, status);
    }
}
