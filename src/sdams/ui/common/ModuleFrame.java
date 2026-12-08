package sdams.ui.common;

/**
 * A ready-made window for any role: the shared BaseFrame (sidebar, logo, page title)
 * filled with one RoleModule's menu. Used by RoleWindows for the Student, Attendance
 * and Facilities roles, so teammates do not need their own frame class.
 */
public class ModuleFrame extends BaseFrame {

    private static final long serialVersionUID = 1L;

    public ModuleFrame(String userName, String roleLabel, RoleModule module) {
        super(userName, roleLabel);
        addModule(module);
    }

    @Override
    protected void logout() {
        LoginFrame.logout(this);
    }
}
