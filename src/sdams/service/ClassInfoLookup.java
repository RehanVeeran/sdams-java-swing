package sdams.service;

/** Gives the attendance/rating screens details about a class.
 *  Later, implement this using Member 3's real Class data. */
public interface ClassInfoLookup {
    String getClassName(String classId);
    String getInstructorId(String classId);
    String getDiscipline(String classId);
}