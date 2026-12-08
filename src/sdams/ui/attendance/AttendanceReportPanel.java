package sdams.ui.attendance;

import sdams.ui.common.Theme;
import sdams.repository.AttendanceRepository;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.Locale;
import java.util.Map;

/** Attendance totals grouped by student or class, with a warning below 75%. */
public class AttendanceReportPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    public static final double WARNING_THRESHOLD = 75.0;
    private static final int PERCENT_COLUMN = 5;

    private final AttendanceRepository repo;
    private final JRadioButton byStudent = new JRadioButton("By student", true);
    private final JRadioButton byClass = new JRadioButton("By class");
    private final JLabel warningLabel = new JLabel(" ");

    private final DefaultTableModel model = new DefaultTableModel(0, 6) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };

    public AttendanceReportPanel(AttendanceRepository repo) {
        this.repo = repo;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        ButtonGroup group = new ButtonGroup();
        group.add(byStudent);
        group.add(byClass);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Group report:"));
        top.add(byStudent);
        top.add(byClass);
        add(top, BorderLayout.NORTH);

        JTable table = new JTable(model);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(
                        t, value, selected, focus, row, col);
                if (!selected) {
                    if (isBelowThreshold(t.getModel().getValueAt(row, PERCENT_COLUMN))) {
                        c.setBackground(Theme.DANGER_SOFT);
                        c.setForeground(Theme.DANGER_TEXT);
                    } else {
                        c.setBackground(t.getBackground());
                        c.setForeground(t.getForeground());
                    }
                }
                return c;
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(warningLabel, BorderLayout.SOUTH);

        byStudent.addActionListener(e -> generate());
        byClass.addActionListener(e -> generate());

        generate();
        Theme.style(this);   // shared SDAMS look (UI_GUIDE.md)
    }

    /** Reload the report (call this when the tab is shown). */
    public void refresh() {
        generate();
    }

    private void generate() {
        boolean student = byStudent.isSelected();
        Map<String, int[]> totals = student ? repo.reportByStudent() : repo.reportByClass();

        model.setColumnIdentifiers(new Object[] {
            student ? "Student ID" : "Class ID",
            "Present", "Absent", "Late", "Total", "Attendance %"
        });
        model.setRowCount(0);

        int warnings = 0;
        for (Map.Entry<String, int[]> e : totals.entrySet()) {
            int[] t = e.getValue();                 // 0 = present, 1 = absent, 2 = late
            int total = t[0] + t[1] + t[2];
            double pct = total == 0 ? 0 : (t[0] + t[2]) * 100.0 / total;  // late counts as attended
            if (pct < WARNING_THRESHOLD) warnings++;
            model.addRow(new Object[] {
                e.getKey(), t[0], t[1], t[2], total,
                String.format(Locale.US, "%.1f%%", pct)
            });
        }
        warningLabel.setText(warnings == 0
                ? "No rows below " + (int) WARNING_THRESHOLD + "% attendance."
                : "Warning: " + warnings + " row(s) below " + (int) WARNING_THRESHOLD + "% attendance");
    }

    private static boolean isBelowThreshold(Object percentText) {
        try {
            double pct = Double.parseDouble(String.valueOf(percentText).replace("%", ""));
            return pct < WARNING_THRESHOLD;
        } catch (NumberFormatException ex) {
            return false;
        }
    }
}
