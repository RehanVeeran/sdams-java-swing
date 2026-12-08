package sdams.ui.student;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import sdams.exception.DataAccessException;

/**
 * Shared parent for the student screens (inheritance + polymorphism): a search bar, a read-only
 * table and a button bar. Subclasses only say which columns to show and where the rows come from.
 */
public abstract class SearchableTablePanel extends JPanel {
    protected final DefaultTableModel model;
    protected final JTable table;
    protected final JTextField searchField = new JTextField(18);
    protected final JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
    protected final JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.LEFT));

    protected SearchableTablePanel(String[] columns) {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);

        JButton searchBtn = new JButton("Search");
        JButton clearBtn = new JButton("Clear");
        searchBtn.addActionListener(e -> refresh());
        searchField.addActionListener(e -> refresh());
        clearBtn.addActionListener(e -> { searchField.setText(""); resetFilters(); refresh(); });
        filterBar.add(new JLabel("Search:"));
        filterBar.add(searchField);
        filterBar.add(searchBtn);
        filterBar.add(clearBtn);

        add(filterBar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttonBar, BorderLayout.SOUTH);
    }

    /** Rows to display (before filtering). */
    protected abstract List<Object[]> fetchRows() throws DataAccessException;

    /** Extra filters of a subclass (date range, method, ...). */
    protected boolean extraFilter(Object[] row) { return true; }

    protected void resetFilters() { }

    /** Reloads from the file and applies the search text plus the extra filters. */
    public void refresh() {
        try {
            List<Object[]> rows = fetchRows();
            String text = searchField.getText().trim().toLowerCase();
            model.setRowCount(0);
            for (Object[] row : rows) {
                if (!extraFilter(row)) continue;
                if (!text.isEmpty() && !matches(row, text)) continue;
                model.addRow(row);
            }
        } catch (DataAccessException ex) {
            showError("Could not read the data file: " + ex.getMessage());
        }
    }

    private static boolean matches(Object[] row, String text) {
        for (Object cell : row)
            if (cell != null && cell.toString().toLowerCase().contains(text)) return true;
        return false;
    }

    /** ID (column 0) of the selected row, or null after warning the user. */
    protected String selectedId(String what) {
        int r = table.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Select a " + what + " first.",
                    "Nothing selected", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return model.getValueAt(r, 0).toString();
    }

    protected void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    protected void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "SDAMS", JOptionPane.INFORMATION_MESSAGE);
    }
}
