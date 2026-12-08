package sdams.ui.student;

import sdams.ui.common.Theme;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import sdams.exception.DataAccessException;
import sdams.util.Session;

/** The classes a student can book. Search by name, discipline, instructor, fee... then pick a date to book. */
public class AvailableClassesPanel extends SearchableTablePanel {
    private final BookingService service;
    private final Runnable onBooked;

    public AvailableClassesPanel(BookingService service, Runnable onBooked) {
        super(new String[]{"Class ID", "Class", "Discipline", "Instructor", "Fee (RM)", "Capacity"});
        this.service = service;
        this.onBooked = onBooked;
        JButton book = new JButton("Book Selected Class");
        book.addActionListener(e -> book());
        buttonBar.add(book);
        refresh();
        Theme.style(this);   // shared SDAMS look (UI_GUIDE.md)
    }

    @Override
    protected List<Object[]> fetchRows() throws DataAccessException {
        List<Object[]> rows = new ArrayList<>();
        for (ClassInfo c : service.availableClasses())
            rows.add(new Object[]{c.getId(), c.getName(), c.getDiscipline(),
                    service.instructorName(c.getInstructorId()),
                    String.format("%.2f", c.getFee()), c.getCapacity()});
        return rows;
    }

    private void book() {
        String classId = selectedId("class");
        if (classId == null) return;
        LocalDate classDate = null;
        try {
            classDate = service.findClass(classId).map(ClassInfo::getDate).orElse(null);
        } catch (DataAccessException ex) {
            // fall back to tomorrow
        }
        JTextField dateField = new JTextField(
                (classDate != null ? classDate : LocalDate.now().plusDays(1)).toString(), 10);
        int ok = JOptionPane.showConfirmDialog(this,
                new Object[]{"Class date for " + classId + " (yyyy-mm-dd):", dateField},
                "Choose date", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;
        try {
            var b = service.book(Session.getCurrentUser().getId(), classId, dateField.getText());
            showInfo("Booked! Your booking ID is " + b.getId() + " for " + b.getDate()
                    + ". Pay for it under Payments.");
            refresh();
            if (onBooked != null) onBooked.run();
        } catch (BookingException ex) {
            showError(ex.getMessage());
        } catch (DataAccessException ex) {
            showError("File problem: " + ex.getMessage());
        }
    }
}
