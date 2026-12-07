package sdams.ui.common;

import javax.swing.JFrame;

import sdams.model.Role;
import sdams.ui.manager.ManagerFrame;

/**
 * TEAMMATES: this is the ONE place where the login opens your role's window.
 * Replace "return null;" in YOUR role's block with your frame, for example:
 *
 *     case ADMIN:
 *         return new AdminFrame(userName);
 *
 * Your frame extends BaseFrame (see UI_GUIDE.md). Edit only your own block.
 */
public final class RoleWindows {

    private RoleWindows() { }

    /** Returns the window for this role, or null if that role's screens are not connected yet. */
    public static JFrame create(Role role, String userName) {
        switch (role) {

            case MANAGER:
                return new ManagerFrame(userName);

            case ADMIN:
                // TODO Administrator teammate: return new AdminFrame(userName);
                return null;

            case INSTRUCTOR:
                // TODO Instructor teammate: return new InstructorFrame(userName);
                return null;

            case STUDENT:
                // TODO Student teammate: return new StudentFrame(userName);
                return null;

            case FACILITY:
                // TODO Facilities teammate: return new FacilityFrame(userName);
                return null;

            case ATTENDANCE:
                // TODO Attendance teammate: return new AttendanceFrame(userName);
                return null;

            default:
                return null;
        }
    }
}
