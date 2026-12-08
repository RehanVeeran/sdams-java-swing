package sdams.ui.manager;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import sdams.exception.DataAccessException;
import sdams.service.ManagerService;
import sdams.service.UserView;
import sdams.ui.common.Card;
import sdams.ui.common.Pill;
import sdams.ui.common.Theme;
import sdams.util.ImageExporter;

/**
 * Staff Report: click a role chip to filter, search by name, save the list as an image.
 * The layout is written in the constructor (opens in WindowBuilder); data is loaded in refresh().
 */
public class StaffReportPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int ROLES = UserView.STAFF_ROLES.length;

    private final ManagerService users = new ManagerService();
    private List<UserView> staff = new ArrayList<>();

    private Card chipsCard;
    private Pill allPill;
    private Pill adminPill;
    private Pill instructorPill;
    private Pill facilityPill;
    private Pill attendancePill;
    private Pill[] rolePills;
    private JLabel nameCaption;
    private JTextField nameField;
    private JButton searchBtn;
    private JButton resetBtn;
    private JButton imageBtn;
    private JScrollPane scrollPane;
    private JTable table;
    private JLabel statusLabel;

    public StaffReportPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));

        // ---------------- top: role chips and the search toolbar
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BorderLayout(0, 14));
        add(top, BorderLayout.NORTH);

        chipsCard = new Card();
        chipsCard.setBorder(new EmptyBorder(12, 16, 12, 16));
        chipsCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        top.add(chipsCard, BorderLayout.NORTH);

        ButtonGroup chipGroup = new ButtonGroup();

        allPill = new Pill("All");
        allPill.setSelected(true);
        chipGroup.add(allPill);
        chipsCard.add(allPill);

        adminPill = new Pill("Administrators");
        chipGroup.add(adminPill);
        chipsCard.add(adminPill);

        instructorPill = new Pill("Instructors");
        chipGroup.add(instructorPill);
        chipsCard.add(instructorPill);

        facilityPill = new Pill("Facilities Officers");
        chipGroup.add(facilityPill);
        chipsCard.add(facilityPill);

        attendancePill = new Pill("Attendance Officers");
        chipGroup.add(attendancePill);
        chipsCard.add(attendancePill);

        // same order as UserView.STAFF_ROLES: admin, instructor, facility, attendance
        rolePills = new Pill[] {adminPill, instructorPill, facilityPill, attendancePill};

        Card toolbar = new Card();
        toolbar.setBorder(new EmptyBorder(12, 16, 12, 16));
        toolbar.setLayout(new BorderLayout(16, 0));
        top.add(toolbar, BorderLayout.CENTER);

        JPanel toolbarLeft = new JPanel();
        toolbarLeft.setOpaque(false);
        toolbarLeft.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.add(toolbarLeft, BorderLayout.WEST);

        nameCaption = new JLabel("Name");
        toolbarLeft.add(nameCaption);

        nameField = new JTextField();
        nameField.setColumns(18);
        toolbarLeft.add(nameField);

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
                new String[] {"ID", "Name", "Role", "Phone", "Email", "Status"}
        ) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        scrollPane.setViewportView(table);

        // ---------------- bottom: message
        statusLabel = new JLabel(" ");
        add(statusLabel, BorderLayout.SOUTH);

        applyTheme();
        wireEvents();
    }

    /** Colours and fonts come from the shared Theme class. */
    private void applyTheme() {
        Theme.caption(nameCaption);
        Theme.field(nameField);
        Theme.primary(searchBtn);
        Theme.secondary(resetBtn);
        Theme.dark(imageBtn);
        Theme.table(table);
        Theme.columnWidths(table, 80, 170, 160, 130, 230, 90);
        Theme.scroll(scrollPane);
        Theme.muted(statusLabel);
    }

    private void wireEvents() {
        allPill.addActionListener(e -> applyFilter());
        for (Pill p : rolePills) {
            p.addActionListener(e -> applyFilter());
        }
        searchBtn.addActionListener(e -> applyFilter());
        nameField.addActionListener(e -> applyFilter());
        resetBtn.addActionListener(e -> {
            allPill.setSelected(true);
            nameField.setText("");
            applyFilter();
        });
        imageBtn.addActionListener(e -> saveImage());
    }

    private DefaultTableModel model() {
        return (DefaultTableModel) table.getModel();
    }

    /** Loads the staff through the UserRepository. Called by ManagerModule. */
    public void refresh() {
        try {
            staff = users.staff();
        } catch (DataAccessException ex) {
            staff = new ArrayList<>();
            Theme.error(this, ex.getMessage());
        }
        applyFilter();
    }

    /** 0 = All, otherwise 1..ROLES. */
    private int selectedRole() {
        for (int i = 0; i < ROLES; i++) {
            if (rolePills[i].isSelected()) {
                return i + 1;
            }
        }
        return 0;
    }

    private void applyFilter() {
        String keyword = nameField.getText().trim().toLowerCase();
        int roleIndex = selectedRole();

        int[] perRole = new int[ROLES];
        int nameMatches = 0;
        model().setRowCount(0);
        int shown = 0;
        for (UserView a : staff) {
            if (!keyword.isEmpty() && !a.name.toLowerCase().contains(keyword)) {
                continue;
            }
            nameMatches++;
            for (int i = 0; i < ROLES; i++) {
                if (UserView.STAFF_ROLES[i] == a.role) {
                    perRole[i]++;
                }
            }
            if (roleIndex > 0 && UserView.STAFF_ROLES[roleIndex - 1] != a.role) {
                continue;
            }
            model().addRow(new Object[] {a.id, a.name, a.roleLabel(), a.phone, a.email, a.status});
            shown++;
        }
        // the chips show how many people each role has for the current name search
        allPill.setText("All  " + nameMatches);
        for (int i = 0; i < ROLES; i++) {
            rolePills[i].setText(UserView.label(UserView.STAFF_ROLES[i]) + "s  " + perRole[i]);
        }
        chipsCard.revalidate();
        chipsCard.repaint();
        statusLabel.setText(shown == 0 ? "No staff match your filter."
                : shown + " of " + staff.size() + " staff shown.");
    }

    private void saveImage() {
        List<String> summary = new ArrayList<>();
        int roleIndex = selectedRole();
        summary.add("Role: " + (roleIndex == 0 ? "All roles"
                : UserView.label(UserView.STAFF_ROLES[roleIndex - 1]))
                + (nameField.getText().trim().isEmpty() ? ""
                        : "     Name contains: " + nameField.getText().trim()));
        summary.add("Staff shown: " + model().getRowCount() + " of " + staff.size());
        ImageExporter.saveReport(this, "Staff Report", summary, table,
                "staff-report-" + LocalDate.now());
    }
}
