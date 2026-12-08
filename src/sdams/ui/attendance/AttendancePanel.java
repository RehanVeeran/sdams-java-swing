package sdams.ui.attendance;

import sdams.ui.common.Theme;
import sdams.model.Attendance;
import sdams.model.Attendance.Status;
import sdams.repository.AttendanceRepository;
import sdams.service.BookingLookup;
import sdams.service.BookingRecord;
import sdams.service.ClassInfoLookup;

import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Attendance Officer screen: choose a class and date, see the booked students,
 * mark Present / Absent / Late, save, and correct earlier records.
 */
public class AttendancePanel extends JPanel {
	private static final long serialVersionUID = 1L;

    private static final String NOT_MARKED = "(not marked)";
    private static final int STATUS_COLUMN = 2;

    private final AttendanceRepository repo;
    private final BookingLookup bookings;
    private final ClassInfoLookup classInfo;

    private final JComboBox<String> classBox = new JComboBox<>();
    private final JComboBox<LocalDate> dateBox = new JComboBox<>();
    private final JLabel classNameLabel = new JLabel(" ");
    private final JLabel messageLabel = new JLabel(" ");

    private final DefaultTableModel model =
            new DefaultTableModel(new String[] {"Booking ID", "Student ID", "Status", "Recorded?"}, 0) {
                @Override
                public boolean isCellEditable(int row, int col) {
                    return col == STATUS_COLUMN;
                }
            };
    private final JTable table = new JTable(model);

    private boolean updating = false;   // true while combo boxes are being refilled

    public AttendancePanel(AttendanceRepository repo, BookingLookup bookings,
                           ClassInfoLookup classInfo) {
        this.repo = repo;
        this.bookings = bookings;
        this.classInfo = classInfo;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        top.add(new JLabel("Class:"));
        top.add(classBox);
        top.add(classNameLabel);
        top.add(new JLabel("Date:"));
        top.add(dateBox);
        JButton reloadBtn = new JButton("Reload bookings");
        top.add(reloadBtn);
        add(top, BorderLayout.NORTH);

        JComboBox<String> statusEditor = new JComboBox<>(new String[] {
            NOT_MARKED, Status.PRESENT.name(), Status.ABSENT.name(), Status.LATE.name()
        });
        table.getColumnModel().getColumn(STATUS_COLUMN)
                .setCellEditor(new DefaultCellEditor(statusEditor));
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton saveBtn = new JButton("Save attendance");
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(messageLabel, BorderLayout.CENTER);
        bottom.add(saveBtn, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        classBox.addActionListener(e -> { if (!updating) reloadDates(); });
        dateBox.addActionListener(e -> { if (!updating) loadStudents(); });
        reloadBtn.addActionListener(e -> refresh());
        saveBtn.addActionListener(e -> save());

        refresh();
        Theme.style(this);   // shared SDAMS look (UI_GUIDE.md)
    }

    /** Re-read the bookings and show the current class/date. */
    public void refresh() {
        updating = true;
        classBox.removeAllItems();
        for (String id : bookings.findClassIds()) classBox.addItem(id);
        updating = false;
        reloadDates();
    }

    private void reloadDates() {
        updating = true;
        dateBox.removeAllItems();
        String classId = (String) classBox.getSelectedItem();
        if (classId == null) {
            classNameLabel.setText(" ");
        } else {
            classNameLabel.setText("(" + classInfo.getClassName(classId) + ")");
            for (LocalDate d : bookings.findDates(classId)) dateBox.addItem(d);
        }
        updating = false;
        loadStudents();
    }

    private void loadStudents() {
        model.setRowCount(0);
        String classId = (String) classBox.getSelectedItem();
        LocalDate date = (LocalDate) dateBox.getSelectedItem();
        if (classId == null || date == null) {
            messageLabel.setText("No active bookings found.");
            return;
        }
        for (BookingRecord b : bookings.findBooked(classId, date)) {
            Attendance existing = repo.findByBooking(b.getBookingId());
            model.addRow(new Object[] {
                b.getBookingId(), b.getStudentId(),
                existing == null ? NOT_MARKED : existing.getStatus().name(),
                existing == null ? "No" : "Yes"
            });
        }
        messageLabel.setText(model.getRowCount() + " booked student(s). "
                + "Choose a status for each, then click Save.");
    }

    private void save() {
        if (table.isEditing()) table.getCellEditor().stopCellEditing();

        String classId = (String) classBox.getSelectedItem();
        LocalDate date = (LocalDate) dateBox.getSelectedItem();
        if (classId == null || date == null) {
            warn("Select a class and date first.");
            return;
        }
        if (date.isAfter(LocalDate.now())) {
            warn("Attendance can only be taken on or after the class date (" + date + ").");
            return;
        }

        int created = 0;
        int corrected = 0;
        List<String> errors = new ArrayList<>();

        for (int i = 0; i < model.getRowCount(); i++) {
            String bookingId = (String) model.getValueAt(i, 0);
            String studentId = (String) model.getValueAt(i, 1);
            String chosen = (String) model.getValueAt(i, STATUS_COLUMN);
            if (NOT_MARKED.equals(chosen)) continue;

            try {
                Status status = Status.valueOf(chosen);
                Attendance existing = repo.findByBooking(bookingId);
                if (existing == null) {
                    repo.save(new Attendance(repo.nextId(), bookingId, studentId,
                            classId, date, status));
                    created++;
                } else if (existing.getStatus() != status) {
                    repo.updateStatus(bookingId, status);   // correction, not a duplicate
                    corrected++;
                }
            } catch (RuntimeException ex) {
                errors.add(bookingId + ": " + ex.getMessage());
            }
        }

        loadStudents();
        String summary = created + " saved, " + corrected + " corrected.";
        if (errors.isEmpty()) {
            messageLabel.setText(summary);
            JOptionPane.showMessageDialog(this, summary);
        } else {
            StringBuilder sb = new StringBuilder(summary).append("\n\nProblems:");
            for (String err : errors) sb.append("\n- ").append(err);
            warn(sb.toString());
        }
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Attendance",
                JOptionPane.WARNING_MESSAGE);
    }
}
