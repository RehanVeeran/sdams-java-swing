package sdams.ui.facility;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import sdams.exception.DataAccessException;
import sdams.model.Equipment;
import sdams.model.Equipment.Status;
import sdams.repository.EquipmentRepository;
import sdams.ui.facility.FacilityTheme.CellRenderer;
import sdams.ui.facility.FacilityTheme.Kind;
import sdams.util.IdGenerator;
import sdams.util.Validator;

public class EquipmentPanel extends JPanel {

    private static final String ALL = "All";
    private static final String[] COLUMNS = {
        "ID", "Name", "Category", "Quantity", "Minimum", "Location", "Status"
    };
    private static final int[] WIDTHS = { 70, 220, 140, 90, 90, 150, 110 };
    private static final int QUANTITY_COLUMN = 3;
    private static final int MINIMUM_COLUMN = 4;
    private static final int STATUS_COLUMN = 6;

    private final EquipmentRepository repo = new EquipmentRepository();

    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;   // changes only go through the Add / Edit forms
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JTextField searchField = FacilityTheme.field(16);
    private final JComboBox<String> statusFilter = new JComboBox<>();

    public EquipmentPanel() {
        FacilityTheme.stylePage(this, "Equipment Inventory",
                "Manage equipment and watch for low stock (red rows)");

        statusFilter.addItem(ALL);
        for (Status s : Status.values()) {
            statusFilter.addItem(s.name());
        }
        statusFilter.setSelectedItem(Status.ACTIVE.name());   // hide inactive items by default
        FacilityTheme.styleCombo(statusFilter);

        JButton searchButton = FacilityTheme.button("Search", Kind.OUTLINE);
        JButton clearButton = FacilityTheme.button("Clear", Kind.OUTLINE);
        JButton addButton = FacilityTheme.button("Add", Kind.PRIMARY);
        JButton editButton = FacilityTheme.button("Edit", Kind.DARK);
        JButton deleteButton = FacilityTheme.button("Delete", Kind.DANGER);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);
        filters.add(FacilityTheme.label("Search"));
        filters.add(searchField);
        filters.add(FacilityTheme.label("Status"));
        filters.add(statusFilter);
        filters.add(searchButton);
        filters.add(clearButton);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(addButton);
        actions.add(editButton);
        actions.add(deleteButton);

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(filters, BorderLayout.CENTER);
        toolbar.add(actions, BorderLayout.EAST);

        JPanel card = FacilityTheme.card();
        card.add(toolbar, BorderLayout.NORTH);
        card.add(FacilityTheme.styleTable(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        // low-stock rows get a red tint; the status column shows a coloured badge
        FacilityTheme.RowTint lowStockTint = row -> isLowStockRow(row) ? FacilityTheme.LOW_ROW : null;
        for (int i = 0; i < COLUMNS.length; i++) {
            boolean badge = (i == STATUS_COLUMN);
            table.getColumnModel().getColumn(i).setCellRenderer(new CellRenderer(badge, lowStockTint));
            table.getColumnModel().getColumn(i).setPreferredWidth(WIDTHS[i]);
        }

        searchButton.addActionListener(e -> loadTable());
        searchField.addActionListener(e -> loadTable());
        statusFilter.addActionListener(e -> loadTable());
        clearButton.addActionListener(e -> clearFilters());
        addButton.addActionListener(e -> openForm(null));
        editButton.addActionListener(e -> editSelected());
        deleteButton.addActionListener(e -> deleteSelected());

        loadTable();
    }

    private boolean isLowStockRow(int row) {
        int quantity = (Integer) tableModel.getValueAt(row, QUANTITY_COLUMN);
        int minimum = (Integer) tableModel.getValueAt(row, MINIMUM_COLUMN);
        boolean inactive = tableModel.getValueAt(row, STATUS_COLUMN) == Status.INACTIVE;
        return !inactive && quantity < minimum;
    }

    private void clearFilters() {
        searchField.setText("");
        statusFilter.setSelectedItem(Status.ACTIVE.name());
        loadTable();
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        String keyword = searchField.getText().trim().toLowerCase();
        String status = (String) statusFilter.getSelectedItem();
        try {
            for (Equipment eq : repo.findAll()) {
                if (!ALL.equals(status) && !eq.getStatus().name().equals(status)) {
                    continue;
                }
                if (!keyword.isEmpty() && !matches(eq, keyword)) {
                    continue;
                }
                tableModel.addRow(new Object[] {
                    eq.getEquipmentId(), eq.getName(), eq.getCategory(),
                    eq.getQuantity(), eq.getMinimumStock(), eq.getLocation(), eq.getStatus()
                });
            }
        } catch (DataAccessException ex) {
            showError(ex.getMessage());
        }
    }

    private boolean matches(Equipment eq, String keyword) {
        return eq.getEquipmentId().toLowerCase().contains(keyword)
                || eq.getName().toLowerCase().contains(keyword)
                || eq.getCategory().toLowerCase().contains(keyword)
                || eq.getLocation().toLowerCase().contains(keyword);
    }

    private String selectedId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an item first.");
            return null;
        }
        return (String) tableModel.getValueAt(row, 0);
    }

    private void editSelected() {
        String id = selectedId();
        if (id == null) {
            return;
        }
        try {
            Equipment eq = repo.findById(id).orElse(null);
            if (eq == null) {
                showError("Item " + id + " no longer exists.");
                loadTable();
                return;
            }
            openForm(eq);
        } catch (DataAccessException ex) {
            showError(ex.getMessage());
        }
    }

    /** Delete never removes the record: it sets the status to INACTIVE so the ID stays valid. */
    private void deleteSelected() {
        String id = selectedId();
        if (id == null) {
            return;
        }
        try {
            Equipment eq = repo.findById(id).orElse(null);
            if (eq == null) {
                showError("Item " + id + " no longer exists.");
                loadTable();
                return;
            }
            if (eq.getStatus() == Status.INACTIVE) {
                JOptionPane.showMessageDialog(this, eq.getName() + " is already inactive.");
                return;
            }
            int choice = JOptionPane.showConfirmDialog(this,
                    "Remove " + eq.getName() + " from the inventory?\n"
                    + "It will be marked INACTIVE (you can re-activate it with Edit).",
                    "Confirm delete", JOptionPane.YES_NO_OPTION);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
            eq.setStatus(Status.INACTIVE);
            repo.update(eq);
            loadTable();
        } catch (DataAccessException ex) {
            showError(ex.getMessage());
        }
    }

    /** One form for both Add (existing == null) and Edit. */
    private void openForm(Equipment existing) {
        boolean isNew = (existing == null);
        JTextField nameField = FacilityTheme.field(20);
        JTextField categoryField = FacilityTheme.field(20);
        JTextField quantityField = FacilityTheme.field(20);
        JTextField minimumField = FacilityTheme.field(20);
        JTextField locationField = FacilityTheme.field(20);
        JComboBox<Status> statusBox = new JComboBox<>(Status.values());
        FacilityTheme.styleCombo(statusBox);
        if (!isNew) {
            nameField.setText(existing.getName());
            categoryField.setText(existing.getCategory());
            quantityField.setText(String.valueOf(existing.getQuantity()));
            minimumField.setText(String.valueOf(existing.getMinimumStock()));
            locationField.setText(existing.getLocation());
            statusBox.setSelectedItem(existing.getStatus());
        }

        JPanel form = isNew
                ? FacilityTheme.form(
                        new String[] { "Name", "Category", "Quantity", "Minimum stock", "Location" },
                        new JComponent[] { nameField, categoryField, quantityField, minimumField, locationField })
                : FacilityTheme.form(
                        new String[] { "Name", "Category", "Quantity", "Minimum stock", "Location", "Status" },
                        new JComponent[] { nameField, categoryField, quantityField, minimumField, locationField, statusBox });
        String title = isNew ? "Add equipment" : "Edit " + existing.getEquipmentId();

        while (true) {
            int choice = JOptionPane.showConfirmDialog(this, form, title,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) {
                return;
            }
            String error = firstError(
                    Validator.required(nameField.getText(), "Name"),
                    Validator.required(categoryField.getText(), "Category"),
                    Validator.intInRange(quantityField.getText(), 0, 100000, "Quantity"),
                    Validator.intInRange(minimumField.getText(), 0, 100000, "Minimum stock"),
                    Validator.required(locationField.getText(), "Location"));
            if (error != null) {
                JOptionPane.showMessageDialog(this, error, "Invalid input", JOptionPane.WARNING_MESSAGE);
                continue;    // show the form again with what the user already typed
            }
            break;
        }

        String name = nameField.getText().trim();
        String category = categoryField.getText().trim();
        int quantity = Integer.parseInt(quantityField.getText().trim());
        int minimum = Integer.parseInt(minimumField.getText().trim());
        String location = locationField.getText().trim();

        try {
            if (isNew) {
                String id = IdGenerator.nextId("EQ", repo.findAllIds());
                repo.add(new Equipment(id, name, category, quantity, minimum, location, Status.ACTIVE));
            } else {
                existing.setName(name);
                existing.setCategory(category);
                existing.setQuantity(quantity);
                existing.setMinimumStock(minimum);
                existing.setLocation(location);
                existing.setStatus((Status) statusBox.getSelectedItem());
                repo.update(existing);
            }
            loadTable();
        } catch (DataAccessException ex) {
            showError(ex.getMessage());
        }
    }

    private String firstError(String... errors) {
        for (String e : errors) {
            if (e != null) {
                return e;
            }
        }
        return null;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
