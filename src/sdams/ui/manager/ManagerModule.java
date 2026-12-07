package sdams.ui.manager;

import java.util.List;

import javax.swing.JPanel;

import sdams.ui.common.RoleModule;

/** The Manager's menu and the screen behind each menu item. */
public class ManagerModule implements RoleModule {

    private final String managerName;

    public ManagerModule(String managerName) {
        this.managerName = managerName;
    }

    /** Kept so older code that calls new ManagerModule() still compiles. */
    public ManagerModule() {
        this("Manager");
    }

    @Override
    public String getModuleTitle() {
        return "Manager";
    }

    @Override
    public List<String> getMenuItems() {
        return List.of("Dashboard", "Manage Administrators", "Staff Report",
                "Revenue Report", "Activity Log");
    }

    /**
     * A new panel is built on every click, so the data is always fresh.
     * The panel's constructor only draws the layout; refresh() then loads the data.
     */
    @Override
    public JPanel getScreen(String menuItem) {
        switch (menuItem) {
            case "Dashboard": {
                DashboardPanel panel = new DashboardPanel();
                panel.setManagerName(managerName);
                panel.refresh();
                return panel;
            }
            case "Manage Administrators": {
                AdminPanel panel = new AdminPanel();
                panel.setManagerName(managerName);
                panel.refresh();
                return panel;
            }
            case "Staff Report": {
                StaffReportPanel panel = new StaffReportPanel();
                panel.refresh();
                return panel;
            }
            case "Revenue Report": {
                RevenueReportPanel panel = new RevenueReportPanel();
                panel.refresh();
                return panel;
            }
            case "Activity Log": {
                ActivityLogPanel panel = new ActivityLogPanel();
                panel.refresh();
                return panel;
            }
            default:
                return new JPanel();
        }
    }
}
