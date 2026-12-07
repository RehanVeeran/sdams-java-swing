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
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import sdams.exception.DataAccessException;
import sdams.model.Equipment;
import sdams.model.Equipment.Status;
import sdams.repository.EquipmentRepository;
import sdams.util.IdGenerator;
import sdams.util.Validator;

public class EquipmentPanel extends JPanel {

    private static final String ALL = "All";
    private static final String[] COLUMNS = {
        "ID", "Name", "Category", "Quantity", "Minimum", "Location", "Status"
    };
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
    private final JTextField searchField = new JTextField(15);
    private final JComboBox<String> statusFilter = new JComboBox<>();

    public EquipmentPanel() {
        setLayout(new BorderLayout(8, 8));

        statusFilter.addItem(ALL);
        for (Status s : Status.values()) {
            statusFilter.addItem(s.name());
        }
        statusFilter.setSelectedItem(Status.ACTIVE.name());   // hide inactive items by default

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Search:"));
        top.add(searchField);
        top.add(new JLabel("Status:"));
        top.add(statusFilter);
        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear");
        top.add(searchButton);
        top.add(clearButton);
        add(top, BorderLayout.NORTH);

        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setDefaultRenderer(Object.class, new LowStockRenderer());
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addButton = new JButton("Add");
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");
        bottom.add(addButton);
        bottom.add(editButton);
        bottom.add(deleteButton);
        add(bottom, BorderLayout.SOUTH);

        searchButton.addActionListener(e -> loadTable());
        searchField.addActionListener(e -> loadTable());
        statusFilter.addActionListener(e -> loadTable());
        clearButton.addActionListener(e -> clearFilters());
        addButton.addActionListener(e -> openForm(null));
        editButton.addActionListener(e -> editSelected());
        deleteButton.addActionListener(e -> deleteSelected());

        loadTable();
        Theme.style(this);   // shared SDAMS look (UI_GUIDE.md)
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
        JTextField nameField = new JTextField(isNew ? "" : existing.getName(), 20);
        JTextField categoryField = new JTextField(isNew ? "" : existing.getCategory(), 20);
        JTextField quantityField = new JTextField(isNew ? "" : String.valueOf(existing.getQuantity()), 20);
        JTextField minimumField = new JTextField(isNew ? "" : String.valueOf(existing.getMinimumStock()), 20);
        JTextField locationField = new JTextField(isNew ? "" : existing.getLocation(), 20);
        JComboBox<Status> statusBox = new JComboBox<>(Status.values());
        if (!isNew) {
            statusBox.setSelectedItem(existing.getStatus());
        }

        Object[] form = isNew
                ? new Object[] { "Name:", nameField, "Category:", categoryField,
                                 "Quantity:", quantityField, "Minimum stock:", minimumField,
                                 "Location:", locationField }
                : new Object[] { "Name:", nameField, "Category:", categoryField,
                                 "Quantity:", quantityField, "Minimum stock:", minimumField,
                                 "Location:", locationField, "Status:", statusBox };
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

    /** Red rows = below minimum stock, grey text = inactive item. */
    private class LowStockRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
            if (isSelected) {
                return c;
            }
            int quantity = (Integer) tableModel.getValueAt(row, QUANTITY_COLUMN);
            int minimum = (Integer) tableModel.getValueAt(row, MINIMUM_COLUMN);
            boolean inactive = tableModel.getValueAt(row, STATUS_COLUMN) == Status.INACTIVE;

            c.setForeground(inactive ? Theme.TEXT_MUTED : Theme.TEXT);
            if (!inactive && quantity < minimum) {
                c.setBackground(Theme.DANGER_SOFT);
            } else {
                c.setBackground(Theme.SURFACE);
            }
            return c;
        }
    }
}
