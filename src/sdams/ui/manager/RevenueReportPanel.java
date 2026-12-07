package sdams.ui.manager;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.io.IOException;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

import sdams.service.RevenueService;
import sdams.ui.common.Card;
import sdams.ui.common.Pill;
import sdams.ui.common.StatCard;
import sdams.ui.common.Theme;
import sdams.util.ImageExporter;

/**
 * Revenue Report: monthly or yearly figures, payments, month by month and by discipline.
 * The layout is written in the constructor (opens in WindowBuilder); data is loaded in refresh().
 */
public class RevenueReportPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    /** Set by the dashboard chart: open this report on that month. */
    static YearMonth pendingPeriod = null;

    private List<RevenueService.Line> lines = new ArrayList<>();

    private StatCard periodCard;
    private StatCard registrationsCard;
    private StatCard revenueCard;
    private StatCard averageCard;
    private Pill monthlyPill;
    private Pill yearlyPill;
    private JComboBox<String> monthBox;
    private JComboBox<Integer> yearBox;
    private JButton generateBtn;
    private JButton resetBtn;
    private JButton imageBtn;
    private JTabbedPane tabs;
    private JScrollPane paymentsScroll;
    private JTable paymentsTable;
    private JScrollPane monthsScroll;
    private JTable monthsTable;
    private JScrollPane disciplineScroll;
    private JTable disciplineTable;
    private JLabel noteLabel;

    public RevenueReportPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));

        // ---------------- top: four number cards and the toolbar
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BorderLayout(0, 14));
        add(top, BorderLayout.NORTH);

        JPanel cardsRow = new JPanel();
        cardsRow.setOpaque(false);
        cardsRow.setLayout(new GridLayout(1, 4, 16, 0));
        top.add(cardsRow, BorderLayout.NORTH);

        periodCard = new StatCard();
        periodCard.setCaption("Period");
        periodCard.setStripe(Theme.ACCENT);
        cardsRow.add(periodCard);

        registrationsCard = new StatCard();
        registrationsCard.setCaption("Class registrations");
        registrationsCard.setStripe(Theme.NAVY);
        cardsRow.add(registrationsCard);

        revenueCard = new StatCard();
        revenueCard.setCaption("Total revenue");
        revenueCard.setFilled(true);
        revenueCard.setStripe(Theme.ACCENT);
        cardsRow.add(revenueCard);

        averageCard = new StatCard();
        averageCard.setCaption("Average per class");
        averageCard.setStripe(Theme.NAVY);
        cardsRow.add(averageCard);

        Card toolbar = new Card();
        toolbar.setBorder(new EmptyBorder(12, 16, 12, 16));
        toolbar.setLayout(new BorderLayout(16, 0));
        top.add(toolbar, BorderLayout.CENTER);

        JPanel toolbarLeft = new JPanel();
        toolbarLeft.setOpaque(false);
        toolbarLeft.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.add(toolbarLeft, BorderLayout.WEST);

        ButtonGroup periodGroup = new ButtonGroup();

        monthlyPill = new Pill("Monthly");
        monthlyPill.setSelected(true);
        periodGroup.add(monthlyPill);
        toolbarLeft.add(monthlyPill);

        yearlyPill = new Pill("Yearly");
        periodGroup.add(yearlyPill);
        toolbarLeft.add(yearlyPill);

        monthBox = new JComboBox<String>();
        monthBox.setModel(new DefaultComboBoxModel<String>(new String[] {
            "January", "February", "March", "April", "May", "June", "July", "August",
            "September", "October", "November", "December"}));
        toolbarLeft.add(monthBox);

        yearBox = new JComboBox<Integer>();
        yearBox.setModel(new DefaultComboBoxModel<Integer>(new Integer[] {LocalDate.now().getYear()}));
        toolbarLeft.add(yearBox);

        generateBtn = new JButton("Generate");
        toolbarLeft.add(generateBtn);

        resetBtn = new JButton("Reset");
        toolbarLeft.add(resetBtn);

        JPanel toolbarRight = new JPanel();
        toolbarRight.setOpaque(false);
        toolbarRight.setLayout(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        toolbar.add(toolbarRight, BorderLayout.EAST);

        imageBtn = new JButton("Save as image");
        toolbarRight.add(imageBtn);

        // ---------------- centre: three tabs inside a card
        Card tabsCard = new Card();
        tabsCard.setBorder(new EmptyBorder(8, 8, 8, 8));
        tabsCard.setLayout(new BorderLayout(0, 0));
        add(tabsCard, BorderLayout.CENTER);

        tabs = new JTabbedPane();
        tabsCard.add(tabs, BorderLayout.CENTER);

        paymentsScroll = new JScrollPane();
        tabs.addTab("Payments counted", null, paymentsScroll, null);
        paymentsTable = new JTable();
        paymentsTable.setModel(new DefaultTableModel(
                new Object[][] {},
                new String[] {"Date", "Payment", "Student", "Class", "Discipline", "RM"}
        ) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        paymentsScroll.setViewportView(paymentsTable);

        monthsScroll = new JScrollPane();
        tabs.addTab("Month by month", null, monthsScroll, null);
        monthsTable = new JTable();
        monthsTable.setModel(new DefaultTableModel(
                new Object[][] {},
                new String[] {"Month", "Registrations", "Revenue (RM)"}
        ) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        monthsScroll.setViewportView(monthsTable);

        disciplineScroll = new JScrollPane();
        tabs.addTab("By discipline", null, disciplineScroll, null);
        disciplineTable = new JTable();
        disciplineTable.setModel(new DefaultTableModel(
                new Object[][] {},
                new String[] {"Discipline", "Registrations", "Revenue (RM)", "Share"}
        ) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        disciplineScroll.setViewportView(disciplineTable);

        // ---------------- bottom: note
        noteLabel = new JLabel("Paid payments only. Refunds are not counted.");
        add(noteLabel, BorderLayout.SOUTH);

        applyTheme();
        wireEvents();
    }

    /** Colours and fonts come from the shared Theme class. */
    private void applyTheme() {
        Theme.combo(monthBox);
        Theme.combo(yearBox);
        Theme.primary(generateBtn);
        Theme.secondary(resetBtn);
        Theme.dark(imageBtn);

        Theme.table(paymentsTable);
        Theme.rightAlign(paymentsTable, 5);
        Theme.columnWidths(paymentsTable, 100, 90, 160, 210, 120, 90);
        Theme.table(monthsTable);
        Theme.rightAlign(monthsTable, 1, 2);
        Theme.columnWidths(monthsTable, 200, 140, 140);
        Theme.table(disciplineTable);
        Theme.rightAlign(disciplineTable, 1, 2);
        disciplineTable.getColumnModel().getColumn(3).setCellRenderer(new ShareRenderer());
        Theme.columnWidths(disciplineTable, 180, 130, 140, 260);

        Theme.scroll(paymentsScroll);
        Theme.scroll(monthsScroll);
        Theme.scroll(disciplineScroll);
        tabs.setFont(Theme.BODY_BOLD);
        Theme.muted(noteLabel);
    }

    private void wireEvents() {
        monthlyPill.addActionListener(e -> monthBox.setEnabled(true));
        yearlyPill.addActionListener(e -> monthBox.setEnabled(false));
        generateBtn.addActionListener(e -> generate());
        resetBtn.addActionListener(e -> {
            resetToToday();
            generate();
        });
        imageBtn.addActionListener(e -> saveImage());
    }

    // ------------------------------------------------------------ data
    /** Loads the payment files and shows this month (or the month chosen on the dashboard). */
    public void refresh() {
        try {
            lines = new RevenueService().paidLines();
        } catch (IOException ex) {
            lines = new ArrayList<>();
            Theme.error(this, ex.getMessage());
        }
        List<Integer> years = RevenueService.yearsIn(lines);
        int thisYear = LocalDate.now().getYear();
        if (!years.contains(thisYear)) {
            years.add(thisYear);
        }
        yearBox.setModel(new DefaultComboBoxModel<Integer>(years.toArray(new Integer[0])));

        resetToToday();
        if (pendingPeriod != null) {
            monthlyPill.setSelected(true);
            monthBox.setEnabled(true);
            monthBox.setSelectedIndex(pendingPeriod.getMonthValue() - 1);
            yearBox.setSelectedItem(pendingPeriod.getYear());
            pendingPeriod = null;
        }
        generate();
    }

    private DefaultTableModel model(JTable t) {
        return (DefaultTableModel) t.getModel();
    }

    private void resetToToday() {
        LocalDate today = LocalDate.now();
        monthlyPill.setSelected(true);
        monthBox.setEnabled(true);
        monthBox.setSelectedIndex(today.getMonthValue() - 1);
        yearBox.setSelectedItem(today.getYear());
    }

    private String periodText() {
        Integer year = (Integer) yearBox.getSelectedItem();
        if (monthlyPill.isSelected()) {
            return monthBox.getSelectedItem() + " " + year;
        }
        return "Year " + year;
    }

    private void generate() {
        Integer year = (Integer) yearBox.getSelectedItem();
        if (year == null) {
            Theme.warn(this, "Select a year first.");
            return;
        }
        boolean monthly = monthlyPill.isSelected();
        List<RevenueService.Line> subset = monthly
                ? RevenueService.inMonth(lines, YearMonth.of(year, monthBox.getSelectedIndex() + 1))
                : RevenueService.inYear(lines, year);

        model(paymentsTable).setRowCount(0);
        for (RevenueService.Line l : subset) {
            model(paymentsTable).addRow(new Object[] {l.date.format(DATE), l.paymentId, l.student,
                l.className, l.discipline, Double.valueOf(l.amount)});
        }

        model(monthsTable).setRowCount(0);
        double[] totals = RevenueService.monthlyTotals(lines, year);
        int[] counts = RevenueService.monthlyCounts(lines, year);
        double yearTotal = 0;
        int yearCount = 0;
        for (int i = 0; i < 12; i++) {
            model(monthsTable).addRow(new Object[] {
                Month.of(i + 1).getDisplayName(TextStyle.FULL, Locale.ENGLISH),
                Integer.valueOf(counts[i]), Double.valueOf(totals[i])});
            yearTotal += totals[i];
            yearCount += counts[i];
        }
        model(monthsTable).addRow(new Object[] {"Total", Integer.valueOf(yearCount), Double.valueOf(yearTotal)});

        double revenue = RevenueService.sum(subset);
        fillDisciplines(subset, revenue);

        int registrations = subset.size();
        periodCard.setValue(periodText());
        registrationsCard.setValue(String.valueOf(registrations));
        revenueCard.setValue(String.format("RM %.2f", revenue));
        averageCard.setValue(String.format("RM %.2f", registrations == 0 ? 0 : revenue / registrations));
    }

    /** EXTRA FEATURE: which disciplines earn the most in this period. */
    private void fillDisciplines(List<RevenueService.Line> subset, double revenue) {
        Map<String, double[]> byDiscipline = new LinkedHashMap<>();
        for (RevenueService.Line l : subset) {
            double[] a = byDiscipline.get(l.discipline);
            if (a == null) {
                a = new double[2];
                byDiscipline.put(l.discipline, a);
            }
            a[0]++;
            a[1] += l.amount;
        }
        List<Map.Entry<String, double[]>> entries = new ArrayList<>(byDiscipline.entrySet());
        Collections.sort(entries, (x, y) -> Double.compare(y.getValue()[1], x.getValue()[1]));
        model(disciplineTable).setRowCount(0);
        for (Map.Entry<String, double[]> e : entries) {
            model(disciplineTable).addRow(new Object[] {e.getKey(), Integer.valueOf((int) e.getValue()[0]),
                Double.valueOf(e.getValue()[1]),
                Double.valueOf(revenue == 0 ? 0 : e.getValue()[1] / revenue)});
        }
    }

    private void saveImage() {
        List<String> summary = new ArrayList<>();
        summary.add("Period: " + periodCard.getValue());
        summary.add("Class registrations: " + registrationsCard.getValue());
        summary.add("Total revenue: " + revenueCard.getValue());
        summary.add("Average per class: " + averageCard.getValue() + "   (paid payments only)");
        JTable shown = paymentsTable;
        String name = "payments";
        if (tabs.getSelectedIndex() == 1) {
            shown = monthsTable;
            name = "month-by-month";
        } else if (tabs.getSelectedIndex() == 2) {
            shown = disciplineTable;
            name = "by-discipline";
        }
        ImageExporter.saveReport(this, "Revenue Report - " + periodCard.getValue(), summary, shown,
                "revenue-" + name + "-" + periodCard.getValue().toLowerCase().replace(' ', '-'));
    }

    /** Draws a percentage as a horizontal bar inside a table cell. */
    private static final class ShareRenderer extends JPanel implements TableCellRenderer {
        private static final long serialVersionUID = 1L;
        private double share = 0;
        private boolean selected = false;

        ShareRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                boolean hasFocus, int row, int col) {
            share = value instanceof Double ? (Double) value : 0;
            selected = isSelected;
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(selected ? Theme.SELECTION : Theme.SURFACE);
            g2.fillRect(0, 0, getWidth(), getHeight());

            int pad = 12;
            int textWidth = 48;
            int barHeight = 10;
            int trackWidth = Math.max(10, getWidth() - pad * 2 - textWidth);
            int y = (getHeight() - barHeight) / 2;
            g2.setColor(Theme.BORDER);
            g2.fillRoundRect(pad, y, trackWidth, barHeight, barHeight, barHeight);
            int w = (int) (trackWidth * Math.min(1.0, share));
            if (w > 0) {
                g2.setColor(Theme.ACCENT);
                g2.fillRoundRect(pad, y, Math.max(w, barHeight), barHeight, barHeight, barHeight);
            }
            g2.setColor(Theme.TEXT);
            g2.setFont(Theme.SMALL);
            g2.drawString(String.format("%.0f%%", share * 100), pad + trackWidth + 8,
                    (getHeight() + g2.getFontMetrics().getAscent()) / 2 - 2);
            g2.dispose();
        }
    }
}
