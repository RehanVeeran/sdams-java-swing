package sdams.ui.manager;

import sdams.ui.common.BaseFrame;
import sdams.ui.common.LoginFrame;

/** The Manager's window: the shared BaseFrame plus the Manager's menu. */
public class ManagerFrame extends BaseFrame {

    private static final long serialVersionUID = 1L;

    public ManagerFrame(String userName) {
        super(userName, "Manager");
        addModule(new ManagerModule(userName));
    }

    @Override
    protected void logout() {
        LoginFrame.logout(this);
    }
}
