package sdams.service;

import sdams.model.Role;
import sdams.model.User;

/**
 * A read-only snapshot of one User, for the screens.
 *
 * It is built from User.toFileString(), which is always ID|NAME|EMAIL|PHONE|PASSWORD|STATUS|ROLE
 * (the format UserRepository reads and writes), so it works whatever getters the model has.
 */
public class UserView {

    /** The staff roles shown in the Staff Report. */
    public static final Role[] STAFF_ROLES = {
        Role.ADMIN, Role.INSTRUCTOR, Role.FACILITY, Role.ATTENDANCE
    };

    public final String id;
    public final String name;
    public final String email;
    public final String phone;
    public final String password;
    public final String status;
    public final Role role;

    public UserView(User user) {
        String[] p = user.toFileString().split("\\|", -1);
        this.id = p[0];
        this.name = p[1];
        this.email = p[2];
        this.phone = p[3];
        this.password = p[4];
        this.status = p[5];
        this.role = Role.valueOf(p[6].trim());
    }

    public boolean isActive() {
        return "ACTIVE".equalsIgnoreCase(status.trim());
    }

    public String roleLabel() {
        return label(role);
    }

    /** ADMIN becomes "Administrator", FACILITY becomes "Facilities Officer", and so on. */
    public static String label(Role role) {
        switch (role) {
            case MANAGER:
                return "Manager";
            case ADMIN:
                return "Administrator";
            case INSTRUCTOR:
                return "Instructor";
            case STUDENT:
                return "Student";
            case FACILITY:
                return "Facilities Officer";
            case ATTENDANCE:
                return "Attendance Officer";
            default:
                return role.name();
        }
    }
}
