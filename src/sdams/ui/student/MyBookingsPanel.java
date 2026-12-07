package sdams.ui.student;

import sdams.ui.common.Theme;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.swing.*;
import sdams.exception.DataAccessException;
import sdams.model.Booking;
import sdams.util.Session;

/** The student's bookings: search, cancel (before start) and reschedule (another class and/or date). */
public class MyBookingsPanel extends SearchableTablePanel {
    private final BookingService service;
    private final Runnable onChanged;

    public MyBookingsPanel(BookingService service, Runnable onChanged) {
        super(new String[]{"Booking ID", "Class ID", "Class", "Discipline", "Instructor", "Date",
                "Status", "Payment"});
        this.service = service;
        this.onChanged = onChanged;
        JButton cancel = new JButton("Cancel Booking");
        JButton resched = new JButton("Reschedule");
        cancel.addActionListener(e -> cancel());
        resched.addActionListener(e -> reschedule());
        buttonBar.add(cancel);
        buttonBar.add(resched);
        refresh();
        Theme.style(this);   // shared SDAMS look (UI_GUIDE.md)
    }

    @Override
    protected List<Object[]> fetchRows() throws DataAccessException {
        List<Object[]> rows = new ArrayList<>();
        Map<String, String> pay = service.paymentStatusByBooking();
        for (Booking b : service.myBookings(Session.getCurrentUser().getId())) {
            Optional<ClassInfo> c = service.findClass(b.getClassId());
            rows.add(new Object[]{b.getId(), b.getClassId(),
                    c.map(ClassInfo::getName).orElse("?"),
                    c.map(ClassInfo::getDiscipline).orElse("?"),
                    c.map(x -> service.instructorName(x.getInstructorId())).orElse("?"),
                    b.getDate(), b.getStatus(), service.paymentStatus(pay, b.getId())});
        }
        return rows;
    }

    private void cancel() {
        String id = selectedId("booking");
        if (id == null) return;
        int ok = JOptionPane.showConfirmDialog(this,
                "Cancel booking " + id + "? If it was paid, the payment will be marked REFUNDED.",
                "Confirm cancel", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            service.cancel(Session.getCurrentUser().getId(), id);
            showInfo("Booking " + id + " cancelled.");
            changed();
        } catch (BookingException ex) {
            showError(ex.getMessage());
        } catch (DataAccessException ex) {
            showError("File problem: " + ex.getMessage());
        }
    }

    private void reschedule() {
        String id = selectedId("booking");
        if (id == null) return;
        try {
            List<ClassInfo> options = service.availableClasses();
            if (options.isEmpty()) { showError("There are no classes to move to."); return; }
            JComboBox<String> combo = new JComboBox<>();
            for (ClassInfo c : options)
                combo.addItem(c.getId() + " - " + c.getName() + " (" + c.getDiscipline() + ", RM "
                        + String.format("%.2f", c.getFee()) + ")");
            JTextField dateField = new JTextField(LocalDate.now().plusDays(1).toString(), 10);
            int ok = JOptionPane.showConfirmDialog(this,
                    new Object[]{"Move booking " + id + " to class:", combo,
                            "New date (yyyy-mm-dd):", dateField},
                    "Reschedule", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (ok != JOptionPane.OK_OPTION) return;
            String newClassId = options.get(combo.getSelectedIndex()).getId();
            service.reschedule(Session.getCurrentUser().getId(), id, newClassId, dateField.getText());
            showInfo("Booking " + id + " moved to " + newClassId + " on " + dateField.getText().trim() + ".");
            changed();
        } catch (BookingException ex) {
            showError(ex.getMessage());
        } catch (DataAccessException ex) {
            showError("File problem: " + ex.getMessage());
        }
    }

    private void changed() {
        refresh();
        if (onChanged != null) onChanged.run();
    }
}
