package sdams.ui.manager;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import sdams.service.AuditLog;
import sdams.ui.common.Card;
import sdams.ui.common.Theme;
import sdams.util.ImageExporter;

/**
 * EXTRA FEATURE: Activity Log.
 * Shows who logged in, who failed to log in and who added, changed or deleted an
 * administrator or changed the target, newest first. It can be filtered and saved as an image.
 * The layout is written in the constructor (opens in WindowBuilder); data is loaded in refresh().
 */
public class ActivityLogPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final String ALL = "All actions";

    private List<String[]> events = new ArrayList<>();

    private JComboBox<String> actionBox;
    private JTextField searchField;
    private JButton searchBtn;
    private JButton resetBtn;
    private JButton imageBtn;
    private JScrollPane scrollPane;
    private JTable table;
    private JLabel footerLabel;

    public ActivityLogPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));

        Card toolbar = new Card();
        toolbar.setBorder(new EmptyBorder(12, 16, 12, 16));
        toolbar.setLayout(new BorderLayout(16, 0));
        add(toolbar, BorderLayout.NORTH);

        JPanel toolbarLeft = new JPanel();
        toolbarLeft.setOpaque(false);
        toolbarLeft.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.add(toolbarLeft, BorderLayout.WEST);

        actionBox = new JComboBox<String>();
        actionBox.setModel(new DefaultComboBoxModel<String>(new String[] {ALL}));
        toolbarLeft.add(actionBox);

        searchField = new JTextField();
        searchField.setColumns(18);
        toolbarLeft.add(searchField);

        searchBtn = new JButton("Search");
        toolbarLeft.add(searchBtn);

        resetBtn = new JButton("Reset");
        toolbarLeft.add(resetBtn);

        JPanel toolbarRight = new JPanel();
        toolbarRight.setOpaque(false);
        toolbarRight.setLayout(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        toolbar.add(toolbarRight, BorderLayout.EAST);

        imageBtn = new JButton("Save as image");
        toolbarRight.add(imageBtn);

        Card tableCard = new Card();
        tableCard.setBorder(new EmptyBorder(8, 8, 8, 8));
        tableCard.setLayout(new BorderLayout(0, 0));
        add(tableCard, BorderLayout.CENTER);

        scrollPane = new JScrollPane();
        tableCard.add(scrollPane, BorderLayout.CENTER);

        table = new JTable();
        table.setModel(new DefaultTableModel(
                new Object[][] {},
                new String[] {"Date & time", "User", "Action", "Details"}
        ) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        scrollPane.setViewportView(table);

        footerLabel = new JLabel(" ");
        add(footerLabel, BorderLayout.SOUTH);

        applyTheme();
        wireEvents();
    }

    /** Colours and fonts come from the shared Theme class. */
    private void applyTheme() {
        Theme.combo(actionBox);
        Theme.field(searchField);
        Theme.primary(searchBtn);
        Theme.secondary(resetBtn);
        Theme.dark(imageBtn);
        Theme.table(table);
        Theme.columnWidths(table, 170, 160, 150, 330);
        Theme.scroll(scrollPane);
        Theme.muted(footerLabel);
    }

    private void wireEvents() {
        searchBtn.addActionListener(e -> applyFilter());
        searchField.addActionListener(e -> applyFilter());
        actionBox.addActionListener(e -> applyFilter());
        resetBtn.addActionListener(e -> {
            actionBox.setSelectedIndex(0);
            searchField.setText("");
            applyFilter();
        });
        imageBtn.addActionListener(e -> saveImage());
    }

    private DefaultTableModel model() {
        return (DefaultTableModel) table.getModel();
    }

    /** Loads data/audit_log.txt. Called by ManagerModule. */
    public void refresh() {
        try {
            events = AuditLog.readAll();
        } catch (IOException ex) {
            events = new ArrayList<>();
            Theme.error(this, "Cannot read the activity log: " + ex.getMessage());
        }
        Set<String> actions = new LinkedHashSet<>();
        for (String[] e : events) {
            actions.add(e[2]);
        }
        List<String> items = new ArrayList<>();
        items.add(ALL);
        items.addAll(actions);
        actionBox.setModel(new DefaultComboBoxModel<String>(items.toArray(new String[0])));
        applyFilter();
    }

    private void applyFilter() {
        String action = (String) actionBox.getSelectedItem();
        String keyword = searchField.getText().trim().toLowerCase();
        model().setRowCount(0);
        int shown = 0;
        for (String[] e : events) {
            if (action != null && !ALL.equals(action) && !action.equals(e[2])) {
                continue;
            }
            String text = (e[0] + " " + e[1] + " " + e[2] + " " + e[3]).toLowerCase();
            if (!keyword.isEmpty() && !text.contains(keyword)) {
                continue;
            }
            model().addRow(new Object[] {e[0], e[1], e[2], e[3]});
            shown++;
        }
        footerLabel.setText(shown == 0 ? "No activity matches your filter."
                : shown + " of " + events.size() + " events shown, newest first.");
    }

    private void saveImage() {
        List<String> summary = new ArrayList<>();
        summary.add("Action: " + actionBox.getSelectedItem()
                + (searchField.getText().trim().isEmpty() ? "" : "     Search: " + searchField.getText().trim()));
        summary.add("Events shown: " + model().getRowCount());
        ImageExporter.saveReport(this, "Activity Log", summary, table,
                "activity-log-" + LocalDate.now());
    }
}
