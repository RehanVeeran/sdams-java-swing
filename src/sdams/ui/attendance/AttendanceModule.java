package sdams.ui.attendance;

import java.util.List;

import javax.swing.JPanel;

import sdams.repository.AttendanceRepository;
import sdams.service.FileBookingLookup;
import sdams.service.FileClassInfoLookup;
import sdams.ui.common.RoleModule;

/** Attendance Officer menu: take attendance, view and correct records, attendance report. */
public class AttendanceModule implements RoleModule {

    private static final String TAKE = "Take Attendance";
    private static final String RECORDS = "Attendance Records";
    private static final String REPORT = "Attendance Report";

    @Override
    public String getModuleTitle() {
        return "Attendance";
    }

    @Override
    public List<String> getMenuItems() {
        return List.of(TAKE, RECORDS, REPORT);
    }

    /** A new repository each time, so the screen always shows what is in the files now. */
    @Override
    public JPanel getScreen(String menuItem) {
        AttendanceRepository repo = new AttendanceRepository();
        switch (menuItem) {
            case TAKE:
                return new AttendancePanel(repo, new FileBookingLookup(), new FileClassInfoLookup());
            case RECORDS:
                return new AttendanceRecordsPanel(repo, new FileClassInfoLookup());
            case REPORT:
                return new AttendanceReportPanel(repo);
            default:
                return new JPanel();
        }
    }
}
