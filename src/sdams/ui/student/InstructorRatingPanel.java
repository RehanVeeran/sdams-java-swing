package sdams.ui.student;

import sdams.ui.common.Theme;
import sdams.model.Attendance;
import sdams.model.Attendance.Status;
import sdams.model.Rating;
import sdams.repository.AttendanceRepository;
import sdams.repository.RatingRepository;
import sdams.service.ClassInfoLookup;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/** Student-side panel: rate instructors for attended classes and view past ratings. */
public class InstructorRatingPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final int MAX_COMMENT = 200;

    private final String studentId;
    private final AttendanceRepository attendanceRepo;
    private final RatingRepository ratingRepo;
    private final ClassInfoLookup lookup;

    private final DefaultTableModel classModel = readOnlyModel(
            "Class ID", "Class", "Instructor", "Last attended", "Rated?");
    private final DefaultTableModel historyModel = readOnlyModel(
            "Rating ID", "Class", "Instructor", "Score", "Comment");
    private final JTable classTable = new JTable(classModel);
    private final JComboBox<Integer> scoreBox = new JComboBox<>(new Integer[] {1, 2, 3, 4, 5});
    private final JTextArea commentArea = new JTextArea(4, 30);
    private final JLabel counterLabel = new JLabel("0 / " + MAX_COMMENT);

    /**
     * @param studentId      ID of the logged-in student
     * @param attendanceRepo shared attendance repository
     * @param ratingRepo     shared rating repository
     * @param lookup         gives class name / instructor for a class ID
     */
    public InstructorRatingPanel(String studentId, AttendanceRepository attendanceRepo,
                                 RatingRepository ratingRepo, ClassInfoLookup lookup) {
        this.studentId = studentId;
        this.attendanceRepo = attendanceRepo;
        this.ratingRepo = ratingRepo;
        this.lookup = lookup;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        classTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel center = new JPanel(new GridLayout(3, 1, 0, 8));
        center.add(titled("Classes you attended (select one to rate)",
                new JScrollPane(classTable)));
        center.add(buildForm());
        center.add(titled("My past ratings", new JScrollPane(new JTable(historyModel))));
        add(center, BorderLayout.CENTER);

        refresh();
        Theme.style(this);   // shared SDAMS look (UI_GUIDE.md)
    }

    /** Reload both tables. */
    public void refresh() {
        loadAttendedClasses();
        loadHistory();
    }

    // ---------- UI building ----------
    private JPanel buildForm() {
        JPanel form = new JPanel(new BorderLayout(6, 6));
        form.setBorder(BorderFactory.createTitledBorder("Rate the selected class"));

        JPanel scoreRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        scoreRow.add(new JLabel("Score (1-5):"));
        scoreRow.add(scoreBox);
        form.add(scoreRow, BorderLayout.NORTH);

        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        commentArea.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateCounter(); }
            public void removeUpdate(DocumentEvent e) { updateCounter(); }
            public void changedUpdate(DocumentEvent e) { updateCounter(); }
        });
        form.add(new JScrollPane(commentArea), BorderLayout.CENTER);

        JButton submit = new JButton("Submit rating");
        submit.addActionListener(e -> submit());
        JPanel south = new JPanel(new BorderLayout());
        south.add(counterLabel, BorderLayout.WEST);
        south.add(submit, BorderLayout.EAST);
        form.add(south, BorderLayout.SOUTH);
        return form;
    }

    private static JPanel titled(String title, JScrollPane content) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(title));
        p.add(content, BorderLayout.CENTER);
        return p;
    }

    private static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
    }

    private void updateCounter() {
        int len = commentArea.getText().length();
        counterLabel.setText(len + " / " + MAX_COMMENT);
        counterLabel.setForeground(len > MAX_COMMENT
                ? Theme.DANGER : Theme.TEXT_MUTED);
    }

    // ---------- data loading ----------
    private void loadAttendedClasses() {
        classModel.setRowCount(0);
        // attended = PRESENT or LATE; one row per class, showing the latest date
        Map<String, LocalDate> lastDate = new LinkedHashMap<>();
        for (Attendance a : attendanceRepo.search(studentId, null, null, null)) {
            if (a.getStatus() == Status.ABSENT) continue;
            LocalDate prev = lastDate.get(a.getClassId());
            if (prev == null || a.getClassDate().isAfter(prev)) {
                lastDate.put(a.getClassId(), a.getClassDate());
            }
        }
        for (Map.Entry<String, LocalDate> e : lastDate.entrySet()) {
            String classId = e.getKey();
            classModel.addRow(new Object[] {
                classId, lookup.getClassName(classId), lookup.getInstructorId(classId),
                e.getValue(), ratingRepo.hasRated(studentId, classId) ? "Yes" : "No"
            });
        }
    }

    private void loadHistory() {
        historyModel.setRowCount(0);
        for (Rating r : ratingRepo.findByStudent(studentId)) {
            historyModel.addRow(new Object[] {
                r.getRatingId(), lookup.getClassName(r.getClassId()),
                r.getInstructorId(), r.getScore(), r.getComment()
            });
        }
    }

    // ---------- submit ----------
    private void submit() {
        int row = classTable.getSelectedRow();
        if (row < 0) {
            warn("Please select a class to rate.");
            return;
        }
        String classId = (String) classModel.getValueAt(row, 0);
        String instructorId = lookup.getInstructorId(classId);

        if (ratingRepo.hasRated(studentId, classId)) {
            warn("You have already rated this class.");
            return;
        }
        String comment = commentArea.getText().trim();
        if (comment.length() > MAX_COMMENT) {
            warn("Comment must be " + MAX_COMMENT + " characters or less.");
            return;
        }

        try {
            int score = (Integer) scoreBox.getSelectedItem();
            ratingRepo.save(new Rating(ratingRepo.nextId(), studentId,
                    instructorId, classId, score, comment));
            JOptionPane.showMessageDialog(this, "Thank you! Your rating was saved.");
            commentArea.setText("");
            scoreBox.setSelectedIndex(0);
            refresh();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            warn(ex.getMessage());
        }
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Cannot save rating",
                JOptionPane.WARNING_MESSAGE);
    }
}
