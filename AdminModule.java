package sdams.ui.admin;

import java.util.List;

import javax.swing.JPanel;

import sdams.service.StaffService;
import sdams.service.StudentService;
import sdams.ui.common.RoleModule;

/** Administrator menu: only these screens are shown after an Administrator logs in. */
public class AdminModule implements RoleModule {

    public static final String DASHBOARD = "Dashboard";
    public static final String MANAGE_STAFF = "Manage Staff";
    public static final String MANAGE_STUDENTS = "Manage Students";
    public static final String PAYMENT_RECORDS = "Payment Records";

    @Override
    public String getModuleTitle() {
        return "Administrator";
    }

    @Override
    public List<String> getMenuItems() {
        return List.of(DASHBOARD, MANAGE_STAFF, MANAGE_STUDENTS, PAYMENT_RECORDS);
    }

    @Override
    public JPanel getScreen(String menuItem) {
        switch (menuItem) {
            case MANAGE_STAFF: {
                UserAccountPanel panel = new UserAccountPanel(new StaffService());
                panel.refresh();
                return panel;
            }
            case MANAGE_STUDENTS: {
                UserAccountPanel panel = new UserAccountPanel(new StudentService());
                panel.refresh();
                return panel;
            }
            case PAYMENT_RECORDS: {
                PaymentRecordsPanel panel = new PaymentRecordsPanel();
                panel.refresh();
                return panel;
            }
            case DASHBOARD:
            default: {
                AdminDashboardPanel panel = new AdminDashboardPanel();
                panel.refresh();
                return panel;
            }
        }
    }
}
