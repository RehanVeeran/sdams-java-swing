package sdams.ui.admin;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import sdams.exception.DataAccessException;
import sdams.model.PaymentRecord;
import sdams.model.Role;
import sdams.model.User;
import sdams.service.PaymentRecordService;
import sdams.service.PaymentRecordService.Summary;
import sdams.service.StaffService;
import sdams.service.StudentService;
import sdams.ui.common.Theme;
import sdams.util.Session;

/** Extra feature: Administrator home screen with account counts and the latest payments. */
public class AdminDashboardPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int RECENT_ROWS = 8;

    private final StaffService staffService = new StaffService();
    private final StudentService studentService = new StudentService();
    private final PaymentRecordService paymentService = new PaymentRecordService();

    private JLabel titleLabel;
    private JLabel subtitleLabel;
    private final List<JLabel> statValues = new ArrayList<>();
    private final List<JLabel> statCaptions = new ArrayList<>();
    private final List<JPanel> statCards = new ArrayList<>();
    private JLabel recentLabel;
    private JTable recentTable;
    private DefaultTableModel recentModel;
    private JScrollPane scrollPane;

    public AdminDashboardPanel() {
        setLayout(new BorderLayout(Theme.GAP, Theme.GAP));

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        Theme.transparent(titlePanel);
        titleLabel = new JLabel("Administrator Dashboard");
        subtitleLabel = new JLabel("Overview of accounts and student payments.");
        titlePanel.add(titleLabel);
        titlePanel.add(subtitleLabel);
        add(titlePanel, BorderLayout.NORTH);

        JPanel bodyPanel = new JPanel(new BorderLayout(0, Theme.GAP * 2));
        Theme.transparent(bodyPanel);

        JPanel statsPanel = new JPanel(new GridLayout(2, 3, Theme.GAP, Theme.GAP));
        Theme.transparent(statsPanel);
        for (int i = 0; i < 6; i++) {
            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            JLabel value = new JLabel("-");
            JLabel caption = new JLabel(" ");
            card.add(value);
            card.add(caption);
            statsPanel.add(card);
            statCards.add(card);
            statValues.add(value);
            statCaptions.add(caption);
        }
        bodyPanel.add(statsPanel, BorderLayout.NORTH);

        JPanel recentPanel = new JPanel(new BorderLayout(0, Theme.GAP));
        Theme.transparent(recentPanel);
        recentLabel = new JLabel("Latest payments");
        recentPanel.add(recentLabel, BorderLayout.NORTH);
        recentModel = new DefaultTableModel(new String[] { "Payment ID", "Date", "Student", "Class", "Amount (RM)", "Status" }, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        recentTable = new JTable(recentModel);
        scrollPane = new JScrollPane(recentTable);
        recentPanel.add(scrollPane, BorderLayout.CENTER);
        bodyPanel.add(recentPanel, BorderLayout.CENTER);

        add(bodyPanel, BorderLayout.CENTER);
        applyTheme();
    }

    private void applyTheme() {
        Theme.page(this);
        Theme.title(titleLabel);
        Theme.muted(subtitleLabel);
        for (JPanel card : statCards) {
            Theme.card(card);
        }
        for (JLabel value : statValues) {
            Theme.title(value);
            value.setForeground(Theme.ACCENT);
        }
        for (JLabel caption : statCaptions) {
            Theme.muted(caption);
        }
        Theme.heading(recentLabel);
        Theme.table(recentTable);
        Theme.scroll(scrollPane);
        recentTable.getColumnModel().getColumn(5).setCellRenderer(new StatusCellRenderer());
    }

    /** Called by AdminModule after construction. */
    public void refresh() {
        User me = Session.getCurrentUser();
        if (me != null) {
            titleLabel.setText("Welcome, " + me.getName());
        }
        try {
            setStat(0, String.valueOf(staffService.countActive(Role.INSTRUCTOR)), "Active instructors");
            setStat(1, String.valueOf(staffService.countActive(Role.FACILITY)), "Active facilities officers");
            setStat(2, String.valueOf(studentService.countActive(Role.STUDENT)), "Active students");

            List<PaymentRecord> all = paymentService.loadAll();          // newest first
            YearMonth month = all.isEmpty() || all.get(0).getDate() == null
                    ? YearMonth.now() : YearMonth.from(all.get(0).getDate());
            String monthText = month.format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH));
            Summary s = paymentService.summarise(paymentService.filter(all, "", PaymentRecordService.ALL,
                    PaymentRecordService.ALL, month.getMonthValue(), month.getYear()));
            setStat(3, String.valueOf(s.getCount()), "Payments in " + monthText);
            setStat(4, String.format("RM %,.2f", s.getPaidTotal()), "Collected in " + monthText);
            setStat(5, String.format("RM %,.2f", s.getRefundedTotal()), "Refunded in " + monthText);

            recentModel.setRowCount(0);
            for (PaymentRecord r : all.subList(0, Math.min(RECENT_ROWS, all.size()))) {
                recentModel.addRow(new Object[] { r.getPaymentId(), String.valueOf(r.getDate()),
                        r.getStudentId() + " - " + r.getStudentName(), r.getClassName(),
                        String.format("%,.2f", r.getAmount()), r.getStatus() });
            }
        } catch (DataAccessException ex) {
            Theme.error(this, "Could not load the dashboard.\n" + ex.getMessage());
        }
    }

    private void setStat(int index, String value, String caption) {
        statValues.get(index).setText(value);
        statCaptions.get(index).setText(caption);
    }
}
