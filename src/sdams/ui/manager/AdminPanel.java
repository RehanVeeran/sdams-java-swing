package sdams.ui.manager;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import sdams.exception.DataAccessException;
import sdams.service.AdminValidator;
import sdams.service.AuditLog;
import sdams.service.ManagerService;
import sdams.service.UserView;
import sdams.ui.common.Card;
import sdams.ui.common.StatCard;
import sdams.ui.common.Theme;

/**
 * Manage Administrators: search, then add, edit or delete administrator accounts.
 * The layout is written in the constructor (opens in WindowBuilder); data is loaded in refresh().
 */
public class AdminPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private String managerName = "Manager";
    private final ManagerService users = new ManagerService();
    private List<UserView> all = new ArrayList<>();

    private StatCard totalCard;
    private StatCard activeCard;
    private StatCard inactiveCard;
    private JTextField searchField;
    private JComboBox<String> statusFilterBox;
    private JButton searchBtn;
    private JButton resetBtn;
    private JButton addBtn;
    private JScrollPane scrollPane;
    private JTable table;
    private JLabel footerLabel;
    private JButton editBtn;
    private JButton deleteBtn;

    public AdminPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));

        // ---------------- top: three number cards and the search toolbar
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BorderLayout(0, 14));
        add(top, BorderLayout.NORTH);

        JPanel statsRow = new JPanel();
        statsRow.setOpaque(false);
        statsRow.setLayout(new GridLayout(1, 3, 16, 0));
        top.add(statsRow, BorderLayout.NORTH);

        totalCard = new StatCard();
        totalCard.setCaption("Total administrators");
        totalCard.setStripe(Theme.ACCENT);
        statsRow.add(totalCard);

        activeCard = new StatCard();
        activeCard.setCaption("Active");
        activeCard.setStripe(Theme.SUCCESS);
        statsRow.add(activeCard);

        inactiveCard = new StatCard();
        inactiveCard.setCaption("Inactive");
        inactiveCard.setStripe(Theme.NAVY);
        statsRow.add(inactiveCard);

        Card toolbar = new Card();
        toolbar.setBorder(new EmptyBorder(12, 16, 12, 16));
        toolbar.setLayout(new BorderLayout(16, 0));
        top.add(toolbar, BorderLayout.CENTER);

        JPanel toolbarLeft = new JPanel();
        toolbarLeft.setOpaque(false);
        toolbarLeft.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.add(toolbarLeft, BorderLayout.WEST);

        searchField = new JTextField();
        searchField.setColumns(18);
        toolbarLeft.add(searchField);

        statusFilterBox = new JComboBox<String>();
        statusFilterBox.setModel(new DefaultComboBoxModel<String>(
                new String[] {"All statuses", "ACTIVE", "INACTIVE"}));
        toolbarLeft.add(statusFilterBox);

        searchBtn = new JButton("Search");
        toolbarLeft.add(searchBtn);

        resetBtn = new JButton("Reset");
        toolbarLeft.add(resetBtn);

        JPanel toolbarRight = new JPanel();
        toolbarRight.setOpaque(false);
        toolbarRight.setLayout(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        toolbar.add(toolbarRight, BorderLayout.EAST);

        addBtn = new JButton("+ Add administrator");
        toolbarRight.add(addBtn);

        // ---------------- centre: the table inside a card
        Card tableCard = new Card();
        tableCard.setBorder(new EmptyBorder(8, 8, 8, 8));
        tableCard.setLayout(new BorderLayout(0, 0));
        add(tableCard, BorderLayout.CENTER);

        scrollPane = new JScrollPane();
        tableCard.add(scrollPane, BorderLayout.CENTER);

        table = new JTable();
        table.setModel(new DefaultTableModel(
                new Object[][] {},
                new String[] {"ID", "Name", "Email", "Phone", "Status"}
        ) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        scrollPane.setViewportView(table);

        // ---------------- bottom: message and Edit / Delete
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BorderLayout(0, 0));
        add(bottom, BorderLayout.SOUTH);

        footerLabel = new JLabel(" ");
        bottom.add(footerLabel, BorderLayout.WEST);

        JPanel bottomButtons = new JPanel();
        bottomButtons.setOpaque(false);
        bottomButtons.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottom.add(bottomButtons, BorderLayout.EAST);

        editBtn = new JButton("Edit");
        bottomButtons.add(editBtn);

        deleteBtn = new JButton("Delete");
        bottomButtons.add(deleteBtn);

        applyTheme();
        wireEvents();
    }

    /** Colours and fonts come from the shared Theme class. */
    private void applyTheme() {
        Theme.field(searchField);
        Theme.combo(statusFilterBox);
        Theme.primary(searchBtn);
        Theme.secondary(resetBtn);
        Theme.primary(addBtn);
        Theme.secondary(editBtn);
        Theme.danger(deleteBtn);
        Theme.table(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Theme.columnWidths(table, 80, 190, 260, 140, 100);
        Theme.scroll(scrollPane);
        Theme.muted(footerLabel);
        editBtn.setEnabled(false);
        deleteBtn.setEnabled(false);
    }

    private void wireEvents() {
        searchBtn.addActionListener(e -> applyFilter());
        searchField.addActionListener(e -> applyFilter());
        statusFilterBox.addActionListener(e -> applyFilter());
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            statusFilterBox.setSelectedIndex(0);
            applyFilter();
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            boolean selected = table.getSelectedRow() >= 0;
            editBtn.setEnabled(selected);
            deleteBtn.setEnabled(selected);
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    onEdit();
                }
            }
        });

        addBtn.addActionListener(e -> openForm(null));
        editBtn.addActionListener(e -> onEdit());
        deleteBtn.addActionListener(e -> onDelete());
    }

    public void setManagerName(String name) {
        this.managerName = name;
    }

    private DefaultTableModel model() {
        return (DefaultTableModel) table.getModel();
    }

    // ------------------------------------------------------------ data
    /** Loads the administrators through the UserRepository. Called by ManagerModule. */
    public void refresh() {
        try {
            all = users.administrators();
        } catch (DataAccessException ex) {
            all = new ArrayList<>();
            Theme.error(this, ex.getMessage());
        }
        applyFilter();
    }

    private void applyFilter() {
        String keyword = searchField.getText().trim().toLowerCase();
        String status = (String) statusFilterBox.getSelectedItem();
        boolean anyStatus = statusFilterBox.getSelectedIndex() == 0;
        model().setRowCount(0);
        int shown = 0;
        int active = 0;
        for (UserView a : all) {
            if (a.isActive()) {
                active++;
            }
            if (!anyStatus && !status.equalsIgnoreCase(a.status)) {
                continue;
            }
            String text = (a.id + " " + a.name + " " + a.email + " " + a.phone).toLowerCase();
            if (!keyword.isEmpty() && !text.contains(keyword)) {
                continue;
            }
            model().addRow(new Object[] {a.id, a.name, a.email, a.phone, a.status});
            shown++;
        }
        totalCard.setValue(String.valueOf(all.size()));
        activeCard.setValue(String.valueOf(active));
        inactiveCard.setValue(String.valueOf(all.size() - active));
        setFooter(shown + " of " + all.size() + " administrators shown. Double-click a row to edit it.", false);
    }

    private void setFooter(String text, boolean success) {
        footerLabel.setText(text);
        footerLabel.setForeground(success ? Theme.SUCCESS : Theme.TEXT_MUTED);
    }

    private UserView selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return null;
        }
        String id = String.valueOf(model().getValueAt(row, 0));
        for (UserView a : all) {
            if (a.id.equals(id)) {
                return a;
            }
        }
        return null;
    }

    // ------------------------------------------------------------ actions
    private void onEdit() {
        UserView current = selected();
        if (current == null) {
            Theme.warn(this, "Select an administrator from the table first.");
            return;
        }
        openForm(current);
    }

    /** existing == null means Add. */
    private void openForm(UserView existing) {
        final boolean isNew = existing == null;
        Window owner = SwingUtilities.getWindowAncestor(this);
        AdminDialog dialog = new AdminDialog();
        dialog.prepare(owner, isNew ? "Add administrator" : "Edit administrator", existing,
                (name, email, phone, password, status) -> {
                    String error = AdminValidator.validate(isNew, name, email, phone, password);
                    if (error != null) {
                        return error;
                    }
                    try {
                        if (users.emailTaken(email, isNew ? "" : existing.id)) {
                            return "This email is already registered. Use another one.";
                        }
                    } catch (DataAccessException ex) {
                        return "Cannot check the email: " + ex.getMessage();
                    }
                    return null;
                });
        dialog.setVisible(true);
        if (!dialog.isSaved()) {
            return;
        }
        try {
            if (isNew) {
                String id = users.addAdministrator(dialog.nameValue(), dialog.emailValue(),
                        dialog.phoneValue(), dialog.passwordValue(), dialog.statusValue());
                AuditLog.record(managerName, "ADD ADMIN", id + " " + dialog.nameValue());
                refresh();
                setFooter("Administrator " + id + " added.", true);
            } else {
                users.updateAdministrator(existing.id, dialog.nameValue(), dialog.emailValue(),
                        dialog.phoneValue(), dialog.passwordValue(), dialog.statusValue());
                AuditLog.record(managerName, "UPDATE ADMIN", existing.id + " " + dialog.nameValue());
                refresh();
                setFooter("Administrator " + existing.id + " updated.", true);
            }
        } catch (DataAccessException ex) {
            Theme.error(this, "Could not save: " + ex.getMessage());
        }
    }

    private void onDelete() {
        UserView current = selected();
        if (current == null) {
            Theme.warn(this, "Select an administrator from the table first.");
            return;
        }
        if (!Theme.confirm(this, "Delete administrator " + current.id + " (" + current.name
                + ")?\nThis cannot be undone.")) {
            return;
        }
        try {
            users.deleteAdministrator(current.id);
            AuditLog.record(managerName, "DELETE ADMIN", current.id + " " + current.name);
            refresh();
            setFooter("Administrator " + current.id + " deleted.", true);
        } catch (DataAccessException ex) {
            Theme.error(this, "Could not delete: " + ex.getMessage());
        }
    }
}
