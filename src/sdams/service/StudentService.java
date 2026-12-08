package sdams.service;

import java.util.List;

import sdams.exception.DataAccessException;
import sdams.model.Role;
import sdams.model.User;

/** Administrator: manage Student accounts. */
public class StudentService extends UserAccountService {

    /** Bookings file owned by the Student module; read only, to protect delete. */
    static final String BOOKINGS_FILE = "bookings.txt";

    @Override
    public String getEntityName() {
        return "Student";
    }

    @Override
    public String getScreenTitle() {
        return "Manage Students";
    }

    @Override
    public List<Role> getManagedRoles() {
        return List.of(Role.STUDENT);
    }

    @Override
    protected String idPrefix(Role role) {
        return "STU";
    }

    /** A student with bookings has payment history; deleting them would break payment and revenue reports. */
    @Override
    public String deleteBlockReason(User user) throws DataAccessException {
        DataTable bookings = DataTable.read(BOOKINGS_FILE);
        long count = bookings.getRows().stream()
                .filter(row -> user.getId().equals(bookings.get(row, "STUDENT_ID")))
                .count();
        if (count == 0) {
            return null;
        }
        return user.getId() + " has " + count + " booking(s) and payment history.\n"
                + "Deleting would break the payment and revenue records.";
    }
}
