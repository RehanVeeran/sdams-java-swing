package sdams.ui.admin;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import sdams.exception.DataAccessException;
import sdams.exception.ValidationException;
import sdams.model.Role;
import sdams.model.User;
import sdams.service.StaffService;
import sdams.service.UserAccountService;
import sdams.ui.common.Theme;

/**
 * Add / view / search / update / delete screen for user accounts.
 *
 * The same panel serves "Manage Staff" and "Manage Students": it is given a
 * UserAccountService (StaffService or StudentService) and only talks to that
 * abstract type, so the behaviour changes with the service passed in (polymorphism).
 */
public class UserAccountPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final String[] STATUS_FILTERS = { "All", UserAccountService.ACTIVE, UserAccountService.INACTIVE };
    private static final String[] STATUSES = { UserAccountService.ACTIVE, UserAccountService.INACTIVE };

    private final UserAccountService service;
    private final List<Role> roles;
    private final boolean multiRole;

    /** Accounts currently in the table, same order as the table model rows. */
    private List<User> shownUsers = new ArrayList<>();
    /** ID of the account being edited; null while adding a new one. */
    private String selectedId;
    private boolean loading;

    private JLabel titleLabel;
    private JLabel subtitleLabel;
    private JLabel searchLabel;
    private JTextField searchField;
    private JComboBox<String> roleFilterBox;
    private JComboBox<String> statusFilterBox;
    private JButton resetBtn;

    private JTable accountTable;
    private DefaultTableModel tableModel;
    private JScrollPane scrollPane;

    private JPanel formPanel;
    private JLabel formTitleLabel;
    private JTextField idField;
    private JComboBox<String> roleBox;
    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JPasswordField passwordField;
    private JCheckBox showPasswordBox;
    private JLabel passwordHintLabel;
    private JComboBox<String> statusBox;
    private final List<JLabel> formLabels = new ArrayList<>();

    private JLabel countLabel;
    private JButton clearBtn;
    private JButton updateBtn;
    private JButton addBtn;
    private JButton deleteBtn;

    /** Used by WindowBuilder's Design view. */
    public UserAccountPanel() {
        this(new StaffService());
    }

    public UserAccountPanel(UserAccountService service) {
        this.service = service;
        this.roles = service.getManagedRoles();
        this.multiRole = roles.size() > 1;
        setLayout(new BorderLayout(Theme.GAP, Theme.GAP));
        buildHeader();
        buildCenter();
        buildFooter();
        wireEvents();
        applyTheme();
    }

    // =====================================================================
    // Layout
    // =====================================================================

    private void buildHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout(Theme.GAP, 0));
        Theme.transparent(headerPanel);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        Theme.transparent(titlePanel);
        titleLabel = new JLabel(service.getScreenTitle());
        subtitleLabel = new JLabel(multiRole
                ? "Create and maintain instructor and facilities officer accounts."
                : "Create and maintain student accounts.");
        titlePanel.add(titleLabel);
        titlePanel.add(subtitleLabel);
        headerPanel.add(titlePanel, BorderLayout.WEST);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.GAP, 0));
        Theme.transparent(filterPanel);
        searchField = new JTextField(16);
        searchField.setToolTipText("Search by ID, name, email or phone");
        searchLabel = new JLabel("Search");
        filterPanel.add(searchLabel);
        filterPanel.add(searchField);
        if (multiRole) {
            roleFilterBox = new JComboBox<>();
            roleFilterBox.addItem("All roles");
            for (Role r : roles) {
                roleFilterBox.addItem(UserAccountService.roleLabel(r));
            }
            filterPanel.add(roleFilterBox);
        }
        statusFilterBox = new JComboBox<>(STATUS_FILTERS);
        filterPanel.add(statusFilterBox);
        resetBtn = new JButton("Reset");
        filterPanel.add(resetBtn);
        headerPanel.add(filterPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);
    }

    private void buildCenter() {
        JPanel centerPanel = new JPanel(new BorderLayout(Theme.GAP, 0));
        Theme.transparent(centerPanel);

        List<String> columns = new ArrayList<>(List.of("ID", "Name"));
        if (multiRole) {
            columns.add("Role");
        }
        columns.addAll(List.of("Email", "Phone", "Status"));
        tableModel = new DefaultTableModel(columns.toArray(), 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;                       // edit through the form only
            }
        };
        accountTable = new JTable(tableModel);
        accountTable.setAutoCreateRowSorter(true);  // click a header to sort
        scrollPane = new JScrollPane(accountTable);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        centerPanel.add(buildForm(), BorderLayout.EAST);
        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel buildForm() {
        formPanel = new JPanel(new GridBagLayout());
        formPanel.setPreferredSize(new Dimension(320, 10));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;

        formTitleLabel = new JLabel("New account");
        c.insets = new Insets(0, 0, 12, 0);
        formPanel.add(formTitleLabel, c);

        idField = new JTextField();
        idField.setEditable(false);
        addRow("ID (auto-generated)", idField, c);

        roleBox = new JComboBox<>();
        for (Role r : roles) {
            roleBox.addItem(UserAccountService.roleLabel(r));
        }
        if (multiRole) {
            addRow("Role", roleBox, c);
        }

        nameField = new JTextField();
        addRow("Full name", nameField, c);
        emailField = new JTextField();
        addRow("Email (used to log in)", emailField, c);
        phoneField = new JTextField();
        addRow("Phone", phoneField, c);

        passwordField = new JPasswordField();
        addRow("Password", passwordField, c);
        showPasswordBox = new JCheckBox("Show password");
        showPasswordBox.setOpaque(false);
        c.gridy++;
        c.insets = new Insets(2, 0, 0, 0);
        formPanel.add(showPasswordBox, c);
        passwordHintLabel = new JLabel(" ");
        c.gridy++;
        c.insets = new Insets(0, 0, 0, 0);
        formPanel.add(passwordHintLabel, c);

        statusBox = new JComboBox<>(STATUSES);
        addRow("Status", statusBox, c);

        c.gridy++;
        c.weighty = 1;                               // push everything to the top
        JPanel filler = new JPanel();
        filler.setOpaque(false);
        formPanel.add(filler, c);
        return formPanel;
    }

    private void addRow(String text, java.awt.Component field, GridBagConstraints c) {
        JLabel label = new JLabel(text);
        formLabels.add(label);
        c.gridy++;
        c.insets = new Insets(8, 0, 3, 0);
        formPanel.add(label, c);
        c.gridy++;
        c.insets = new Insets(0, 0, 0, 0);
        formPanel.add(field, c);
    }

    private void buildFooter() {
        JPanel footerPanel = new JPanel(new BorderLayout());
        Theme.transparent(footerPanel);
        countLabel = new JLabel(" ");
        footerPanel.add(countLabel, BorderLayout.WEST);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.GAP, 0));
        Theme.transparent(buttonPanel);
        clearBtn = new JButton("Clear");
        updateBtn = new JButton("Update");
        addBtn = new JButton("Add");
        deleteBtn = new JButton("Delete");
        buttonPanel.add(clearBtn);      // secondary, primary, danger (UI guide order)
        buttonPanel.add(updateBtn);
        buttonPanel.add(addBtn);
        buttonPanel.add(deleteBtn);
        footerPanel.add(buttonPanel, BorderLayout.EAST);
        add(footerPanel, BorderLayout.SOUTH);
    }

    private void applyTheme() {
        Theme.page(this);
        titleLabel.setVisible(false);   // the window already shows the page title
        Theme.subtitle(subtitleLabel);
        Theme.label(searchLabel);
        Theme.field(searchField);
        if (roleFilterBox != null) {
            Theme.field(roleFilterBox);
        }
        Theme.field(statusFilterBox);
        Theme.secondary(resetBtn);

        Theme.table(accountTable);
        Theme.scroll(scrollPane);
        accountTable.getColumn("Status").setCellRenderer(new StatusCellRenderer());

        Theme.card(formPanel);
        Theme.heading(formTitleLabel);
        for (JLabel label : formLabels) {
            Theme.label(label);
        }
        Theme.field(idField);
        idField.setBackground(Theme.BACKGROUND);
        Theme.field(roleBox);
        Theme.field(nameField);
        Theme.field(emailField);
        Theme.field(phoneField);
        Theme.field(passwordField);
        Theme.field(statusBox);
        showPasswordBox.setFont(Theme.FONT_CAPTION);
        showPasswordBox.setForeground(Theme.TEXT_MUTED);
        Theme.muted(passwordHintLabel);

        Theme.muted(countLabel);
        Theme.secondary(clearBtn);
        Theme.secondary(updateBtn);
        Theme.primary(addBtn);
        Theme.danger(deleteBtn);
    }

    // =====================================================================
    // Events
    // =====================================================================

    private void wireEvents() {
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { loadTable(); }
            @Override public void removeUpdate(DocumentEvent e)  { loadTable(); }
            @Override public void changedUpdate(DocumentEvent e) { loadTable(); }
        });
        if (roleFilterBox != null) {
            roleFilterBox.addActionListener(e -> loadTable());
        }
        statusFilterBox.addActionListener(e -> loadTable());
        resetBtn.addActionListener(e -> resetFilters());

        accountTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !loading) {
                onRowSelected();
            }
        });
        roleBox.addActionListener(e -> {
            if (selectedId == null && !loading) {
                showNextId();
            }
        });
        showPasswordBox.addActionListener(e ->
                passwordField.setEchoChar(showPasswordBox.isSelected() ? (char) 0 : '•'));

        clearBtn.addActionListener(e -> clearForm());
        addBtn.addActionListener(e -> onAdd());
        updateBtn.addActionListener(e -> onUpdate());
        deleteBtn.addActionListener(e -> onDelete());
    }

    /** Called by AdminModule after construction. Loads data from users.txt. */
    public void refresh() {
        loadTable();
        clearForm();
    }

    private void loadTable() {
        try {
            Role roleFilter = null;
            if (roleFilterBox != null && roleFilterBox.getSelectedIndex() > 0) {
                roleFilter = roles.get(roleFilterBox.getSelectedIndex() - 1);
            }
            String status = (String) statusFilterBox.getSelectedItem();
            shownUsers = service.search(searchField.getText(), roleFilter, status);

            loading = true;
            tableModel.setRowCount(0);
            for (User u : shownUsers) {
                List<Object> row = new ArrayList<>(List.of(u.getId(), u.getName()));
                if (multiRole) {
                    row.add(UserAccountService.roleLabel(u.getRole()));
                }
                row.addAll(List.of(u.getEmail(), u.getPhone(), u.getStatus()));
                tableModel.addRow(row.toArray());
            }
            loading = false;
            reselect();

            int total = service.findAll().size();
            countLabel.setText("Showing " + shownUsers.size() + " of " + total + " "
                    + service.getEntityName().toLowerCase() + " account(s)");
        } catch (DataAccessException ex) {
            loading = false;
            Theme.error(this, "Could not load accounts.\n" + ex.getMessage());
        }
    }

    private void resetFilters() {
        loading = true;
        searchField.setText("");
        if (roleFilterBox != null) {
            roleFilterBox.setSelectedIndex(0);
        }
        statusFilterBox.setSelectedIndex(0);
        loading = false;
        loadTable();
    }

    private void onRowSelected() {
        int viewRow = accountTable.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        User u = shownUsers.get(accountTable.convertRowIndexToModel(viewRow));
        selectedId = u.getId();
        loading = true;
        formTitleLabel.setText("Edit " + u.getId());
        idField.setText(u.getId());
        roleBox.setSelectedIndex(roles.indexOf(u.getRole()));
        roleBox.setEnabled(false);                  // role decides the ID prefix, so it cannot change
        nameField.setText(u.getName());
        emailField.setText(u.getEmail());
        phoneField.setText(u.getPhone());
        passwordField.setText("");
        passwordHintLabel.setText("Leave blank to keep the current password.");
        statusBox.setSelectedItem(u.getStatus().toUpperCase());
        loading = false;
        setEditMode(true);
    }

    /** Keeps the edited row highlighted after the table reloads. */
    private void reselect() {
        if (selectedId == null) {
            return;
        }
        for (int i = 0; i < shownUsers.size(); i++) {
            if (shownUsers.get(i).getId().equals(selectedId)) {
                int viewRow = accountTable.convertRowIndexToView(i);
                loading = true;
                accountTable.setRowSelectionInterval(viewRow, viewRow);
                loading = false;
                return;
            }
        }
    }

    private void clearForm() {
        selectedId = null;
        loading = true;
        accountTable.clearSelection();
        formTitleLabel.setText("New " + service.getEntityName().toLowerCase() + " account");
        roleBox.setSelectedIndex(0);
        roleBox.setEnabled(true);
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        passwordField.setText("");
        showPasswordBox.setSelected(false);
        passwordField.setEchoChar('•');
        passwordHintLabel.setText("At least 6 characters.");
        statusBox.setSelectedItem(UserAccountService.ACTIVE);
        loading = false;
        showNextId();
        setEditMode(false);
        nameField.requestFocusInWindow();
    }

    private void showNextId() {
        try {
            idField.setText(service.previewNextId(selectedRole()));
        } catch (DataAccessException ex) {
            idField.setText("(auto)");
        }
    }

    private void setEditMode(boolean editing) {
        addBtn.setEnabled(!editing);
        updateBtn.setEnabled(editing);
        deleteBtn.setEnabled(editing);
    }

    private Role selectedRole() {
        return roles.get(Math.max(0, roleBox.getSelectedIndex()));
    }

    // =====================================================================
    // Actions
    // =====================================================================

    private void onAdd() {
        try {
            User created = service.create(selectedRole(), nameField.getText(), emailField.getText(),
                    phoneField.getText(), new String(passwordField.getPassword()),
                    (String) statusBox.getSelectedItem());
            Theme.info(this, UserAccountService.roleLabel(created.getRole()) + " account "
                    + created.getId() + " created for " + created.getName() + ".");
            loadTable();
            clearForm();
        } catch (ValidationException ex) {
            Theme.error(this, ex.getMessage());
        } catch (DataAccessException ex) {
            Theme.error(this, "Could not save the account.\n" + ex.getMessage());
        }
    }

    private void onUpdate() {
        if (selectedId == null) {
            Theme.warn(this, "Select an account in the table first.");
            return;
        }
        try {
            User updated = service.update(selectedId, nameField.getText(), emailField.getText(),
                    phoneField.getText(), new String(passwordField.getPassword()),
                    (String) statusBox.getSelectedItem());
            Theme.info(this, "Account " + updated.getId() + " updated.");
            loadTable();
            onRowSelected();
        } catch (ValidationException ex) {
            Theme.error(this, ex.getMessage());
        } catch (DataAccessException ex) {
            Theme.error(this, "Could not update the account.\n" + ex.getMessage());
        }
    }

    private void onDelete() {
        if (selectedId == null) {
            Theme.warn(this, "Select an account in the table first.");
            return;
        }
        try {
            User user = shownUsers.stream().filter(u -> u.getId().equals(selectedId))
                    .findFirst().orElse(null);
            if (user == null) {
                Theme.warn(this, "That account is hidden by the current filter. Reset the filter and try again.");
                return;
            }
            String reason = service.deleteBlockReason(user);
            if (reason != null) {
                // Cannot delete: offer the safe alternative instead.
                if (UserAccountService.INACTIVE.equalsIgnoreCase(user.getStatus())) {
                    Theme.warn(this, reason + "\n\nThe account is already INACTIVE.");
                } else if (Theme.confirm(this, reason + "\n\nSet " + user.getId()
                        + " to INACTIVE instead? They will no longer be able to log in.")) {
                    service.deactivate(user.getId());
                    Theme.info(this, user.getId() + " is now INACTIVE.");
                    loadTable();
                    onRowSelected();
                }
                return;
            }
            if (Theme.confirm(this, "Delete " + user.getId() + " (" + user.getName()
                    + ")?\nThis cannot be undone.")) {
                service.delete(user.getId());
                Theme.info(this, "Account " + user.getId() + " deleted.");
                loadTable();
                clearForm();
            }
        } catch (ValidationException ex) {
            Theme.error(this, ex.getMessage());
        } catch (DataAccessException ex) {
            Theme.error(this, "Could not delete the account.\n" + ex.getMessage());
        }
    }
}
