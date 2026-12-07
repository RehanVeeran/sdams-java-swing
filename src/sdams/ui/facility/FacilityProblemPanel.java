package sdams.ui.facility;

import sdams.ui.common.Theme;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import sdams.exception.DataAccessException;
import sdams.model.FacilityProblem;
import sdams.model.FacilityProblem.Priority;
import sdams.model.FacilityProblem.Status;
import sdams.repository.FacilityProblemRepository;
import sdams.util.Validator;

public class FacilityProblemPanel extends JPanel {

    private static final String ALL = "All";
    private static final String[] COLUMNS = {
        "ID", "Title", "Location", "Priority", "Status", "Reported", "Remarks"
    };
    private static final int PRIORITY_COLUMN = 3;

    private final FacilityProblemRepository repo = new FacilityProblemRepository();

    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;   // the table is for viewing only
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JTextField searchField = new JTextField(15);
    private final JComboBox<String> statusFilter = new JComboBox<>();
    private final JComboBox<String> priorityFilter = new JComboBox<>();

    public FacilityProblemPanel() {
        setLayout(new BorderLayout(8, 8));

        statusFilter.addItem(ALL);
        for (Status s : Status.values()) {
            statusFilter.addItem(s.name());
        }
        priorityFilter.addItem(ALL);
        for (Priority p : Priority.values()) {
            priorityFilter.addItem(p.name());
        }

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Search:"));
        top.add(searchField);
        top.add(new JLabel("Status:"));
        top.add(statusFilter);
        top.add(new JLabel("Priority:"));
        top.add(priorityFilter);
        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear");
        top.add(searchButton);
        top.add(clearButton);
        add(top, BorderLayout.NORTH);

        table.setRowHeight(24);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(PRIORITY_COLUMN).setCellRenderer(new PriorityRenderer());
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton updateButton = new JButton("Update Status");
        bottom.add(updateButton);
        add(bottom, BorderLayout.SOUTH);

        searchButton.addActionListener(e -> loadTable());
        statusFilter.addActionListener(e -> loadTable());
        priorityFilter.addActionListener(e -> loadTable());
        searchField.addActionListener(e -> loadTable());
        clearButton.addActionListener(e -> clearFilters());
        updateButton.addActionListener(e -> updateSelected());

        loadTable();
        Theme.style(this);   // shared SDAMS look (UI_GUIDE.md)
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
            JTextField remarksField = new JTextField(fp.getRemarks(), 20);
            Object[] form = { "Status:", statusBox, "Remarks:", remarksField };

            int choice = JOptionPane.showConfirmDialog(this, form, "Update " + id,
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

    /** Colours the Priority cell so urgent problems stand out. */
    private static class PriorityRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
            if (!isSelected && value instanceof Priority) {
                c.setForeground(Theme.TEXT);
                switch ((Priority) value) {
                    case CRITICAL: c.setBackground(Theme.DANGER_SOFT); break;
                    case HIGH:     c.setBackground(Theme.ORANGE_SOFT); break;
                    case MEDIUM:   c.setBackground(Theme.WARNING_SOFT); break;
                    default:       c.setBackground(Theme.SUCCESS_SOFT); break;
                }
            } else if (!isSelected) {
                c.setBackground(Theme.SURFACE);
            }
            return c;
        }
    }
}
