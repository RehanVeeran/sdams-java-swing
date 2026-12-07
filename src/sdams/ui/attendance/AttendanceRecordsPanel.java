package sdams.ui.attendance;

import sdams.ui.common.Theme;
import sdams.model.Attendance;
import sdams.model.Attendance.Status;
import sdams.repository.AttendanceRepository;
import sdams.service.ClassInfoLookup;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Search attendance records using any combination of filters. */
public class AttendanceRecordsPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final String[] COLUMNS = {
        "Attendance ID", "Booking", "Student", "Class", "Instructor",
        "Discipline", "Date", "Status"
    };

    private final AttendanceRepository repo;
    private final ClassInfoLookup lookup;

    private final JTextField studentField = new JTextField(7);
    private final JTextField classField = new JTextField(7);
    private final JTextField instructorField = new JTextField(7);
    private final JTextField disciplineField = new JTextField(8);
    private final JTextField dateField = new JTextField(9);
    private final JComboBox<String> statusBox =
            new JComboBox<>(new String[] {"All", "PRESENT", "ABSENT", "LATE"});
    private final JLabel countLabel = new JLabel(" ");

    private final DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };

    public AttendanceRecordsPanel(AttendanceRepository repo, ClassInfoLookup lookup) {
        this.repo = repo;
        this.lookup = lookup;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        filters.add(new JLabel("Student:"));
        filters.add(studentField);
        filters.add(new JLabel("Class:"));
        filters.add(classField);
        filters.add(new JLabel("Instructor:"));
        filters.add(instructorField);
        filters.add(new JLabel("Discipline:"));
        filters.add(disciplineField);
        filters.add(new JLabel("Date (yyyy-MM-dd):"));
        filters.add(dateField);
        filters.add(new JLabel("Status:"));
        filters.add(statusBox);

        JButton searchBtn = new JButton("Search");
        JButton clearBtn = new JButton("Clear");
        filters.add(searchBtn);
        filters.add(clearBtn);

        add(filters, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        add(countLabel, BorderLayout.SOUTH);

        searchBtn.addActionListener(e -> search());
        clearBtn.addActionListener(e -> clear());

        search();
        Theme.style(this);   // shared SDAMS look (UI_GUIDE.md)
    }

    /** Reload results (call this when the tab is shown). */
    public void refresh() {
        search();
    }

    private void clear() {
        studentField.setText("");
        classField.setText("");
        instructorField.setText("");
        disciplineField.setText("");
        dateField.setText("");
        statusBox.setSelectedIndex(0);
        search();
    }

    private void search() {
        String student = blankToNull(studentField.getText());
        String classId = blankToNull(classField.getText());
        String instructor = blankToNull(instructorField.getText());
        String discipline = blankToNull(disciplineField.getText());

        LocalDate date = null;
        String dateText = blankToNull(dateField.getText());
        if (dateText != null) {
            try {
                date = LocalDate.parse(dateText);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this,
                        "Date must be in yyyy-MM-dd format, e.g. 2026-11-17.",
                        "Invalid date", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        Status status = statusBox.getSelectedIndex() == 0
                ? null : Status.valueOf((String) statusBox.getSelectedItem());

        List<Attendance> found = repo.search(student, classId, date, status);

        model.setRowCount(0);
        int shown = 0;
        for (Attendance a : found) {
            String instr = lookup.getInstructorId(a.getClassId());
            String disc = lookup.getDiscipline(a.getClassId());
            if (instructor != null && !instructor.equalsIgnoreCase(instr)) continue;
            if (discipline != null && !discipline.equalsIgnoreCase(disc)) continue;
            model.addRow(new Object[] {
                a.getAttendanceId(), a.getBookingId(), a.getStudentId(),
                a.getClassId(), instr, disc, a.getClassDate(), a.getStatus()
            });
            shown++;
        }
        countLabel.setText(shown + " record(s) found");
    }

    private static String blankToNull(String s) {
        String t = s == null ? "" : s.trim();
        return t.isEmpty() ? null : t;
    }
}
