package sdams.ui.admin;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import sdams.exception.DataAccessException;
import sdams.model.PaymentRecord;
import sdams.service.PaymentRecordService;
import sdams.service.PaymentRecordService.Summary;
import sdams.ui.common.Theme;

/** Administrator: view and filter every payment students have made (read-only). */
public class PaymentRecordsPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final String[] MONTHS = { "All months", "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec" };
    private static final String[] COLUMNS = { "Payment ID", "Date", "Student ID", "Student",
            "Class", "Discipline", "Amount (RM)", "Status" };

    private final PaymentRecordService service = new PaymentRecordService();
    private List<PaymentRecord> allRecords = new ArrayList<>();
    private List<PaymentRecord> shownRecords = new ArrayList<>();
    private boolean loading;

    private JLabel titleLabel;
    private JLabel subtitleLabel;
    private JLabel searchLabel;
    private JLabel disciplineLabel;
    private JLabel statusLabel;
    private JTextField searchField;
    private JComboBox<String> disciplineBox;
    private JComboBox<String> statusBox;
    private JComboBox<String> monthBox;
    private JComboBox<String> yearBox;
    private JButton resetBtn;

    private JTable paymentTable;
    private DefaultTableModel tableModel;
    private JScrollPane scrollPane;

    private JLabel totalsLabel;
    private JButton exportBtn;

    public PaymentRecordsPanel() {
        setLayout(new BorderLayout(Theme.GAP, Theme.GAP));

        // ---------- NORTH: title + filters ----------
        JPanel headerPanel = new JPanel(new BorderLayout(0, Theme.GAP));
        Theme.transparent(headerPanel);
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        Theme.transparent(titlePanel);
        titleLabel = new JLabel("Payment Records");
        subtitleLabel = new JLabel("All payments made by students. Filter by student, class, discipline, status or month.");
        titlePanel.add(titleLabel);
        titlePanel.add(subtitleLabel);
        headerPanel.add(titlePanel, BorderLayout.NORTH);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.GAP, 0));
        Theme.transparent(filterPanel);
        searchLabel = new JLabel("Search");
        searchField = new JTextField(18);
        searchField.setToolTipText("Payment ID, booking ID, student ID or name, class ID or name");
        disciplineBox = new JComboBox<>(new String[] { PaymentRecordService.ALL });
        statusBox = new JComboBox<>(new String[] { PaymentRecordService.ALL });
        monthBox = new JComboBox<>(MONTHS);
        yearBox = new JComboBox<>(new String[] { "All years" });
        resetBtn = new JButton("Reset");
        filterPanel.add(searchLabel);
        filterPanel.add(searchField);
        disciplineLabel = new JLabel("Discipline");
        filterPanel.add(disciplineLabel);
        filterPanel.add(disciplineBox);
        statusLabel = new JLabel("Status");
        filterPanel.add(statusLabel);
        filterPanel.add(statusBox);
        filterPanel.add(monthBox);
        filterPanel.add(yearBox);
        filterPanel.add(resetBtn);
        headerPanel.add(filterPanel, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        // ---------- CENTER: table ----------
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            @Override
            public Class<?> getColumnClass(int column) {
                return column == 6 ? Double.class : String.class;   // amount sorts as a number
            }
        };
        paymentTable = new JTable(tableModel);
        paymentTable.setAutoCreateRowSorter(true);
        scrollPane = new JScrollPane(paymentTable);
        add(scrollPane, BorderLayout.CENTER);

        // ---------- SOUTH: totals + export ----------
        JPanel footerPanel = new JPanel(new BorderLayout());
        Theme.transparent(footerPanel);
        totalsLabel = new JLabel(" ");
        footerPanel.add(totalsLabel, BorderLayout.WEST);
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.GAP, 0));
        Theme.transparent(buttonPanel);
        exportBtn = new JButton("Export to .txt");
        buttonPanel.add(exportBtn);
        footerPanel.add(buttonPanel, BorderLayout.EAST);
        add(footerPanel, BorderLayout.SOUTH);

        wireEvents();
        applyTheme();
    }

    private void applyTheme() {
        Theme.page(this);
        titleLabel.setVisible(false);   // the window already shows the page title
        Theme.subtitle(subtitleLabel);
        Theme.label(searchLabel);
        Theme.label(disciplineLabel);
        Theme.label(statusLabel);
        Theme.field(searchField);
        Theme.field(disciplineBox);
        Theme.field(statusBox);
        Theme.field(monthBox);
        Theme.field(yearBox);
        Theme.secondary(resetBtn);
        Theme.table(paymentTable);
        Theme.scroll(scrollPane);
        Theme.label(totalsLabel);
        totalsLabel.setFont(Theme.FONT_BOLD);
        Theme.primary(exportBtn);

        DefaultTableCellRenderer money = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                                    boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, false, row, col);
                setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
            @Override
            protected void setValue(Object value) {
                setText(value instanceof Double d ? String.format("%,.2f", d) : String.valueOf(value));
            }
        };
        money.setHorizontalAlignment(SwingConstants.RIGHT);
        paymentTable.getColumnModel().getColumn(6).setCellRenderer(money);
        paymentTable.getColumnModel().getColumn(7).setCellRenderer(new StatusCellRenderer());
        int[] widths = { 90, 95, 85, 140, 230, 100, 100, 90 };
        for (int i = 0; i < widths.length; i++) {
            paymentTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    private void wireEvents() {
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { applyFilters(); }
            @Override public void removeUpdate(DocumentEvent e)  { applyFilters(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilters(); }
        });
        disciplineBox.addActionListener(e -> applyFilters());
        statusBox.addActionListener(e -> applyFilters());
        monthBox.addActionListener(e -> applyFilters());
        yearBox.addActionListener(e -> applyFilters());
        resetBtn.addActionListener(e -> resetFilters());
        exportBtn.addActionListener(e -> exportShown());
    }

    /** Called by AdminModule after construction. Reads payments, bookings, classes and users. */
    public void refresh() {
        try {
            allRecords = service.loadAll();
        } catch (DataAccessException ex) {
            allRecords = new ArrayList<>();
            Theme.error(this, "Could not load payment records.\n" + ex.getMessage());
        }
        loading = true;
        refill(disciplineBox, PaymentRecordService.ALL, service.disciplines(allRecords));
        refill(statusBox, PaymentRecordService.ALL, service.statuses(allRecords));
        List<String> years = new ArrayList<>();
        service.years(allRecords).forEach(y -> years.add(String.valueOf(y)));
        refill(yearBox, "All years", years);
        loading = false;
        applyFilters();
    }

    /** Replaces a combo box's items but keeps the current choice if it still exists. */
    private static void refill(JComboBox<String> box, String first, List<String> values) {
        Object previous = box.getSelectedItem();
        box.removeAllItems();
        box.addItem(first);
        values.forEach(box::addItem);
        box.setSelectedItem(previous);
        if (box.getSelectedIndex() < 0) {
            box.setSelectedIndex(0);
        }
    }

    private void resetFilters() {
        loading = true;
        searchField.setText("");
        disciplineBox.setSelectedIndex(0);
        statusBox.setSelectedIndex(0);
        monthBox.setSelectedIndex(0);
        yearBox.setSelectedIndex(0);
        loading = false;
        applyFilters();
    }

    private void applyFilters() {
        if (loading) {
            return;
        }
        int month = monthBox.getSelectedIndex();                    // 0 = all
        int year = yearBox.getSelectedIndex() <= 0 ? 0 : Integer.parseInt((String) yearBox.getSelectedItem());
        shownRecords = service.filter(allRecords, searchField.getText(),
                (String) disciplineBox.getSelectedItem(), (String) statusBox.getSelectedItem(), month, year);

        tableModel.setRowCount(0);
        for (PaymentRecord r : shownRecords) {
            tableModel.addRow(new Object[] {
                    r.getPaymentId(),
                    r.getDate() == null ? "-" : r.getDate().toString(),
                    r.getStudentId(),
                    r.getStudentName(),
                    r.getClassId() + " - " + r.getClassName(),
                    r.getDiscipline(),
                    r.getAmount(),
                    r.getStatus() });
        }
        Summary s = service.summarise(shownRecords);
        totalsLabel.setText(String.format("Records: %d of %d   |   Paid: RM %,.2f   |   Refunded: RM %,.2f",
                s.getCount(), allRecords.size(), s.getPaidTotal(), s.getRefundedTotal()));
    }

    /** Extra feature: save the records currently shown (with the filter applied) to a text report. */
    private void exportShown() {
        if (shownRecords.isEmpty()) {
            Theme.warn(this, "There are no records to export. Change the filters first.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("payment-records-" + LocalDate.now() + ".txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".txt")) {
            file = new File(file.getParentFile(), file.getName() + ".txt");
        }
        if (file.exists() && !Theme.confirm(this, file.getName() + " already exists. Replace it?")) {
            return;
        }

        List<String> lines = new ArrayList<>();
        lines.add("SDAMS - Payment Records (exported " + LocalDate.now() + ")");
        lines.add("Filter: search='" + searchField.getText().trim() + "', discipline=" + disciplineBox.getSelectedItem()
                + ", status=" + statusBox.getSelectedItem() + ", month=" + monthBox.getSelectedItem()
                + ", year=" + yearBox.getSelectedItem());
        lines.add("");
        lines.add(String.join("|", COLUMNS));
        for (PaymentRecord r : shownRecords) {
            lines.add(String.join("|", r.getPaymentId(), String.valueOf(r.getDate()), r.getStudentId(),
                    r.getStudentName(), r.getClassId() + " - " + r.getClassName(), r.getDiscipline(),
                    String.format("%.2f", r.getAmount()), r.getStatus()));
        }
        Summary s = service.summarise(shownRecords);
        lines.add("");
        lines.add(String.format("Records: %d | Paid: RM %.2f | Refunded: RM %.2f",
                s.getCount(), s.getPaidTotal(), s.getRefundedTotal()));
        try {
            Files.write(file.toPath(), lines, StandardCharsets.UTF_8);
            Theme.info(this, "Exported " + shownRecords.size() + " record(s) to\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            Theme.error(this, "Could not export the file.\n" + ex.getMessage());
        }
    }
}
