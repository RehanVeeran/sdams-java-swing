package sdams.ui.student;

import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import sdams.repository.AttendanceRepository;
import sdams.repository.RatingRepository;
import sdams.service.FileClassInfoLookup;
import sdams.ui.common.RoleModule;
import sdams.util.Session;

/** Student menu: Available Classes, My Bookings, Payments, Rate Instructor (Member 6). */
public class StudentModule implements RoleModule {
    private final BookingService service = new BookingService();
    private PaymentPanel paymentPanel;
    private MyBookingsPanel bookingsPanel;
    private AvailableClassesPanel classesPanel;

    @Override
    public String getModuleTitle() { return "Student"; }

    @Override
    public List<String> getMenuItems() {
        return List.of("Available Classes", "My Bookings", "Payments", "Rate Instructor");
    }

    @Override
    public JPanel getScreen(String menuItem) {
        switch (menuItem) {
            case "Available Classes":
                classesPanel = new AvailableClassesPanel(service, this::refreshOthers);
                return classesPanel;
            case "My Bookings":
                bookingsPanel = new MyBookingsPanel(service, this::refreshOthers);
                return bookingsPanel;
            case "Payments":
                paymentPanel = new PaymentPanel(service);
                return paymentPanel;
            case "Rate Instructor":
                return new InstructorRatingPanel(Session.getCurrentUser().getId(),
                        new AttendanceRepository(), new RatingRepository(), new FileClassInfoLookup());
            default:
                JPanel p = new JPanel();
                p.add(new JLabel("Unknown menu item: " + menuItem, SwingConstants.CENTER));
                return p;
        }
    }

    private void refreshOthers() {
        if (paymentPanel != null) paymentPanel.refresh();
    }
}
