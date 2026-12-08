package sdams.service;

import java.util.ArrayList;
import java.util.List;

import sdams.exception.DataAccessException;
import sdams.model.Role;
import sdams.model.User;

/** Administrator: manage Instructor and Facilities Officer accounts. */
public class StaffService extends UserAccountService {

    /** Classes file owned by the Instructor module; read only, to protect delete. */
    static final String CLASSES_FILE = "classes.txt";

    @Override
    public String getEntityName() {
        return "Staff";
    }

    @Override
    public List<Role> getManagedRoles() {
        return List.of(Role.INSTRUCTOR, Role.FACILITY);
    }

    @Override
    protected String idPrefix(Role role) {
        return role == Role.INSTRUCTOR ? "INS" : "FAC";
    }

    /** An instructor who still owns classes cannot be removed, or those classes would have no teacher. */
    @Override
    public String deleteBlockReason(User user) throws DataAccessException {
        if (user.getRole() != Role.INSTRUCTOR) {
            return null;
        }
        DataTable classes = DataTable.read(CLASSES_FILE);
        List<String> owned = new ArrayList<>();
        for (String[] row : classes.getRows()) {
            if (user.getId().equals(classes.get(row, "INSTRUCTOR_ID"))) {
                owned.add(classes.get(row, "CLASS_ID"));
            }
        }
        if (owned.isEmpty()) {
            return null;
        }
        return user.getId() + " still teaches " + owned.size() + " class(es): "
                + String.join(", ", owned) + ".\nReassign or cancel those classes first.";
    }
}
