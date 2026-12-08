package sdams.ui.common;

import javax.swing.JFrame;

import sdams.model.Role;
import sdams.ui.admin.AdminModule;
import sdams.ui.attendance.AttendanceModule;
import sdams.ui.facility.FacilityModule;
import sdams.ui.instructor.InstructorModule;
import sdams.ui.manager.ManagerFrame;
import sdams.ui.student.StudentModule;

/**
 * The ONE place where the login opens each role's window.
 * Every role gets a ModuleFrame (shared sidebar, logo and theme) with its RoleModule's menu;
 * the Manager has its own ManagerFrame.
 */
public final class RoleWindows {

    private RoleWindows() { }

    /** Returns the window for this role, or null if that role's screens are not connected yet. */
    public static JFrame create(Role role, String userName) {
        switch (role) {

            case MANAGER:
                return new ManagerFrame(userName);

            case STUDENT:
                return new ModuleFrame(userName, "Student", new StudentModule());

            case ATTENDANCE:
                return new ModuleFrame(userName, "Attendance Officer", new AttendanceModule());

            case FACILITY:
                return new ModuleFrame(userName, "Facilities Officer", new FacilityModule());

            case ADMIN:
                return new ModuleFrame(userName, "Administrator", new AdminModule());

            case INSTRUCTOR:
                return new ModuleFrame(userName, "Instructor", new InstructorModule());

            default:
                return null;
        }
    }
}
