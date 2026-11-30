package sdams.ui.student;

import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import sdams.ui.common.RoleModule;

/** Student menu: Available Classes, My Bookings, Payments. */
public class StudentModule implements RoleModule {
    private final BookingService service = new BookingService();
    private PaymentPanel paymentPanel;
    private MyBookingsPanel bookingsPanel;
    private AvailableClassesPanel classesPanel;

    @Override
    public String getModuleTitle() { return "Student"; }

    @Override
    public List<String> getMenuItems() {
        // Rehan adds Member 6's "Rate Instructor" (InstructorRatingPanel) to this list when it lands.
        return List.of("Available Classes", "My Bookings", "Payments");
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
