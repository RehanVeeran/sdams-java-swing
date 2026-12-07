package sdams.ui.facility;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import sdams.exception.DataAccessException;
import sdams.model.FacilityProblem;
import sdams.model.FacilityProblem.Priority;
import sdams.model.FacilityProblem.Status;
import sdams.repository.FacilityProblemRepository;
import sdams.ui.facility.FacilityTheme.CellRenderer;
import sdams.ui.facility.FacilityTheme.Kind;
import sdams.util.Validator;

public class FacilityProblemPanel extends JPanel {

    private static final String ALL = "All";
    private static final String[] COLUMNS = {
        "ID", "Title", "Location", "Priority", "Status", "Reported", "Remarks"
    };
    private static final int[] WIDTHS = { 70, 220, 140, 100, 120, 100, 240 };
    private static final int PRIORITY_COLUMN = 3;
    private static final int STATUS_COLUMN = 4;

    private final FacilityProblemRepository repo = new FacilityProblemRepository();

    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;   // the table is for viewing only
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JTextField searchField = FacilityTheme.field(16);
    private final JComboBox<String> statusFilter = new JComboBox<>();
    private final JComboBox<String> priorityFilter = new JComboBox<>();

    public FacilityProblemPanel() {
        FacilityTheme.stylePage(this, "Facility Problems",
                "Track reported problems, their priority and progress");

        statusFilter.addItem(ALL);
        for (Status s : Status.values()) {
            statusFilter.addItem(s.name());
        }
        priorityFilter.addItem(ALL);
        for (Priority p : Priority.values()) {
            priorityFilter.addItem(p.name());
        }
        FacilityTheme.styleCombo(statusFilter);
        FacilityTheme.styleCombo(priorityFilter);

        JButton searchButton = FacilityTheme.button("Search", Kind.OUTLINE);
        JButton clearButton = FacilityTheme.button("Clear", Kind.OUTLINE);
        JButton updateButton = FacilityTheme.button("Update Status", Kind.DARK);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);
        filters.add(FacilityTheme.label("Search"));
        filters.add(searchField);
        filters.add(FacilityTheme.label("Status"));
        filters.add(statusFilter);
        filters.add(FacilityTheme.label("Priority"));
        filters.add(priorityFilter);
        filters.add(searchButton);
        filters.add(clearButton);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(updateButton);

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(filters, BorderLayout.CENTER);
        toolbar.add(actions, BorderLayout.EAST);

        JPanel card = FacilityTheme.card();
        card.add(toolbar, BorderLayout.NORTH);
        card.add(FacilityTheme.styleTable(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        for (int i = 0; i < COLUMNS.length; i++) {
            boolean badge = (i == PRIORITY_COLUMN || i == STATUS_COLUMN);
            table.getColumnModel().getColumn(i).setCellRenderer(new CellRenderer(badge, null));
            table.getColumnModel().getColumn(i).setPreferredWidth(WIDTHS[i]);
        }

        searchButton.addActionListener(e -> loadTable());
        statusFilter.addActionListener(e -> loadTable());
        priorityFilter.addActionListener(e -> loadTable());
        searchField.addActionListener(e -> loadTable());
        clearButton.addActionListener(e -> clearFilters());
        updateButton.addActionListener(e -> updateSelected());

        loadTable();
    }

    private void clearFilters() {
        searchField.setText("");
        statusFilter.setSelectedItem(ALL);     // each of these also reloads the table
        priorityFilter.setSelectedItem(ALL);
        loadTable();
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        String keyword = searchField.getText().trim().toLowerCase();
        String status = (String) statusFilter.getSelectedItem();
        String priority = (String) priorityFilter.getSelectedItem();
        try {
            for (FacilityProblem fp : repo.findAll()) {
                if (!ALL.equals(status) && !fp.getStatus().name().equals(status)) {
                    continue;
                }
                if (!ALL.equals(priority) && !fp.getPriority().name().equals(priority)) {
                    continue;
                }
                if (!keyword.isEmpty() && !matches(fp, keyword)) {
                    continue;
                }
                tableModel.addRow(new Object[] {
                    fp.getProblemId(), fp.getTitle(), fp.getLocation(),
                    fp.getPriority(), fp.getStatus(), fp.getReportedDate(), fp.getRemarks()
                });
            }
        } catch (DataAccessException ex) {
            showError(ex.getMessage());
        }
    }

    private boolean matches(FacilityProblem fp, String keyword) {
        return fp.getProblemId().toLowerCase().contains(keyword)
                || fp.getTitle().toLowerCase().contains(keyword)
                || fp.getLocation().toLowerCase().contains(keyword)
                || fp.getDescription().toLowerCase().contains(keyword);
    }

    private void updateSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a problem first.");
            return;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        try {
            FacilityProblem fp = repo.findById(id).orElse(null);
            if (fp == null) {
                showError("Problem " + id + " no longer exists.");
                loadTable();
                return;
            }

            JComboBox<Status> statusBox = new JComboBox<>(Status.values());
            statusBox.setSelectedItem(fp.getStatus());
            FacilityTheme.styleCombo(statusBox);
            JTextField remarksField = FacilityTheme.field(20);
            remarksField.setText(fp.getRemarks());

            JPanel form = FacilityTheme.form(
                    new String[] { "Status", "Remarks" },
                    new javax.swing.JComponent[] { statusBox, remarksField });

            int choice = JOptionPane.showConfirmDialog(this, form,
                    "Update " + id + " - " + fp.getTitle(),
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) {
                return;
            }

            String error = Validator.required(remarksField.getText(), "Remarks");
            if (error != null) {
                JOptionPane.showMessageDialog(this, error, "Invalid input", JOptionPane.WARNING_MESSAGE);
                return;
            }

            fp.setStatus((Status) statusBox.getSelectedItem());
            fp.setRemarks(remarksField.getText().trim());
            repo.update(fp);
            loadTable();
        } catch (DataAccessException ex) {
            showError(ex.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
