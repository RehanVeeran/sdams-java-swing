package sdams.ui.manager;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Window;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import sdams.exception.DataAccessException;
import sdams.service.AuditLog;
import sdams.service.ManagerService;
import sdams.service.RevenueService;
import sdams.service.Settings;
import sdams.service.UserView;
import sdams.ui.common.BaseFrame;
import sdams.ui.common.Card;
import sdams.ui.common.Logo;
import sdams.ui.common.StatCard;
import sdams.ui.common.Theme;

/**
 * Dashboard: greeting banner, four number cards, revenue chart, monthly target, recent activity.
 * The layout is written in the constructor (opens in WindowBuilder); the numbers are loaded in refresh().
 */
public class DashboardPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DAY_TIME = DateTimeFormatter.ofPattern("d MMM  HH:mm", Locale.ENGLISH);

    private String managerName = "Manager";
    private List<RevenueService.Line> lines = new ArrayList<>();
    private int year = LocalDate.now().getYear();

    private JLabel greetingLabel;
    private JLabel summaryLabel;
    private StatCard revenueCard;
    private StatCard registrationsCard;
    private StatCard staffCard;
    private StatCard topCard;
    private RevenueChart chart;
    private JLabel chartTitle;
    private JLabel chartHint;
    private JButton previousBtn;
    private JButton nextBtn;
    private JLabel targetCaption;
    private JLabel targetValue;
    private TargetBar targetBar;
    private JLabel targetNote;
    private JButton setTargetBtn;
    private JLabel activityCaption;
    private JPanel activityList;

    public DashboardPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));

        // ---------------- top: banner and four number cards
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BorderLayout(0, 16));
        add(top, BorderLayout.NORTH);

        Card banner = new Card();
        banner.setFill(Theme.NAVY);
        banner.setBorder(new EmptyBorder(14, 24, 14, 24));
        banner.setLayout(new BorderLayout(16, 0));
        top.add(banner, BorderLayout.NORTH);

        JPanel bannerText = new JPanel();
        bannerText.setOpaque(false);
        bannerText.setLayout(new GridLayout(2, 1, 0, 2));
        banner.add(bannerText, BorderLayout.CENTER);

        greetingLabel = new JLabel("Welcome");
        bannerText.add(greetingLabel);

        summaryLabel = new JLabel(" ");
        bannerText.add(summaryLabel);

        JLabel bannerLogo = new JLabel();
        bannerLogo.setIcon(Logo.icon(54));
        banner.add(bannerLogo, BorderLayout.EAST);

        JPanel cardsRow = new JPanel();
        cardsRow.setOpaque(false);
        cardsRow.setLayout(new GridLayout(1, 4, 16, 0));
        top.add(cardsRow, BorderLayout.CENTER);

        revenueCard = new StatCard();
        revenueCard.setCaption("Revenue this month");
        revenueCard.setStripe(Theme.ACCENT);
        cardsRow.add(revenueCard);

        registrationsCard = new StatCard();
        registrationsCard.setCaption("Class registrations");
        registrationsCard.setStripe(Theme.NAVY);
        cardsRow.add(registrationsCard);

        staffCard = new StatCard();
        staffCard.setCaption("Active staff");
        staffCard.setStripe(Theme.ACCENT);
        cardsRow.add(staffCard);

        topCard = new StatCard();
        topCard.setCaption("Top discipline");
        topCard.setStripe(Theme.NAVY);
        cardsRow.add(topCard);

        // ---------------- bottom: chart (left) and target + activity (right)
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BorderLayout(16, 0));
        add(bottom, BorderLayout.CENTER);

        Card chartCard = new Card();
        chartCard.setLayout(new BorderLayout(0, 8));
        bottom.add(chartCard, BorderLayout.CENTER);

        JPanel chartHeader = new JPanel();
        chartHeader.setOpaque(false);
        chartHeader.setLayout(new BorderLayout(0, 0));
        chartCard.add(chartHeader, BorderLayout.NORTH);

        JPanel chartTitles = new JPanel();
        chartTitles.setOpaque(false);
        chartTitles.setLayout(new BoxLayout(chartTitles, BoxLayout.Y_AXIS));
        chartHeader.add(chartTitles, BorderLayout.WEST);

        chartTitle = new JLabel("Revenue");
        chartTitles.add(chartTitle);

        chartHint = new JLabel("Hover a bar for the amount. Click it to open that month.");
        chartTitles.add(chartHint);

        JPanel chartButtons = new JPanel();
        chartButtons.setOpaque(false);
        chartButtons.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        chartHeader.add(chartButtons, BorderLayout.EAST);

        previousBtn = new JButton("\u25C4 Previous");
        chartButtons.add(previousBtn);

        nextBtn = new JButton("Next \u25BA");
        chartButtons.add(nextBtn);

        chart = new RevenueChart();
        chartCard.add(chart, BorderLayout.CENTER);

        JPanel side = new JPanel();
        side.setOpaque(false);
        side.setPreferredSize(new Dimension(350, 100));
        side.setLayout(new BorderLayout(0, 16));
        bottom.add(side, BorderLayout.EAST);

        Card targetCard = new Card();
        targetCard.setBorder(new EmptyBorder(16, 20, 16, 20));
        targetCard.setLayout(new BorderLayout(0, 8));
        side.add(targetCard, BorderLayout.NORTH);

        JPanel targetBody = new JPanel();
        targetBody.setOpaque(false);
        targetBody.setLayout(new GridLayout(4, 1, 0, 6));
        targetCard.add(targetBody, BorderLayout.CENTER);

        targetCaption = new JLabel("Monthly revenue target");
        targetBody.add(targetCaption);

        targetValue = new JLabel("RM 0 of RM 0");
        targetBody.add(targetValue);

        targetBar = new TargetBar();
        targetBody.add(targetBar);

        targetNote = new JLabel(" ");
        targetBody.add(targetNote);

        JPanel targetFoot = new JPanel();
        targetFoot.setOpaque(false);
        targetFoot.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        targetCard.add(targetFoot, BorderLayout.SOUTH);

        setTargetBtn = new JButton("Set target");
        targetFoot.add(setTargetBtn);

        Card activityCard = new Card();
        activityCard.setBorder(new EmptyBorder(16, 20, 12, 20));
        activityCard.setLayout(new BorderLayout(0, 8));
        side.add(activityCard, BorderLayout.CENTER);

        activityCaption = new JLabel("Recent activity");
        activityCard.add(activityCaption, BorderLayout.NORTH);

        activityList = new JPanel();
        activityList.setOpaque(false);
        activityList.setLayout(new BoxLayout(activityList, BoxLayout.Y_AXIS));
        activityCard.add(activityList, BorderLayout.CENTER);

        applyTheme();
        wireEvents();
    }

    private void applyTheme() {
        greetingLabel.setFont(Theme.TITLE);
        greetingLabel.setForeground(Color.WHITE);
        summaryLabel.setFont(Theme.BODY);
        summaryLabel.setForeground(Theme.NAVY_TEXT);

        Theme.heading(chartTitle);
        Theme.muted(chartHint);
        Theme.secondary(previousBtn);
        Theme.secondary(nextBtn);

        Theme.caption(targetCaption);
        targetValue.setFont(Theme.HEADING);
        targetValue.setForeground(Theme.NAVY);
        Theme.muted(targetNote);
        Theme.dark(setTargetBtn);
        Theme.caption(activityCaption);
    }

    private void wireEvents() {
        previousBtn.addActionListener(e -> {
            year--;
            updateChart();
        });
        nextBtn.addActionListener(e -> {
            year++;
            updateChart();
        });
        setTargetBtn.addActionListener(e -> onSetTarget());
        chart.setOnMonthClick(month -> {
            RevenueReportPanel.pendingPeriod = YearMonth.of(year, month);
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window instanceof BaseFrame) {
                ((BaseFrame) window).navigateTo("Revenue Report");
            }
        });
    }

    public void setManagerName(String name) {
        this.managerName = name;
    }

    // ------------------------------------------------------------ data
    /** Loads the numbers from the files. Called by ManagerModule after the panel is created. */
    public void refresh() {
        try {
            lines = new RevenueService().paidLines();
        } catch (IOException ex) {
            lines = new ArrayList<>();
            Theme.error(this, ex.getMessage());
        }

        int activeStaff = 0;
        Set<Object> roles = new HashSet<>();
        try {
            for (UserView u : new ManagerService().staff()) {
                if (u.isActive()) {
                    activeStaff++;
                    roles.add(u.role);
                }
            }
        } catch (DataAccessException ex) {
            Theme.error(this, ex.getMessage());
        }

        YearMonth now = YearMonth.now();
        YearMonth before = now.minusMonths(1);
        String beforeName = before.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
        List<RevenueService.Line> thisMonth = RevenueService.inMonth(lines, now);
        List<RevenueService.Line> lastMonth = RevenueService.inMonth(lines, before);
        double revenue = RevenueService.sum(thisMonth);
        double lastRevenue = RevenueService.sum(lastMonth);

        int hour = LocalTime.now().getHour();
        String part = hour < 12 ? "Good morning" : hour < 18 ? "Good afternoon" : "Good evening";
        greetingLabel.setText(part + ", " + managerName);
        summaryLabel.setText(String.format("RM %.2f collected in %s  \u00B7  %d registrations  \u00B7  %d staff active",
                revenue, now.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH),
                thisMonth.size(), activeStaff));

        revenueCard.setValue(String.format("RM %.2f", revenue));
        if (lastRevenue > 0) {
            double change = (revenue - lastRevenue) / lastRevenue * 100;
            revenueCard.setSub((change >= 0 ? "\u25B2 " : "\u25BC ")
                    + String.format("%.0f%% vs %s", Math.abs(change), beforeName),
                    change >= 0 ? Theme.SUCCESS : Theme.DANGER);
        } else {
            revenueCard.setSub("No revenue in " + beforeName);
        }

        registrationsCard.setValue(String.valueOf(thisMonth.size()));
        int diff = thisMonth.size() - lastMonth.size();
        registrationsCard.setSub((diff >= 0 ? "\u25B2 " : "\u25BC ") + Math.abs(diff) + " vs " + beforeName,
                diff >= 0 ? Theme.SUCCESS : Theme.DANGER);

        staffCard.setValue(String.valueOf(activeStaff));
        staffCard.setSub("Across " + roles.size() + " staff roles");

        String top = RevenueService.topDiscipline(thisMonth);
        topCard.setValue(top == null ? "-" : top);
        topCard.setSub(top == null ? "No payments this month"
                : String.format("RM %.2f this month", RevenueService.disciplineTotal(thisMonth, top)));

        updateChart();
        updateTarget();
        updateActivity();
    }

    private void updateChart() {
        double[] totals = RevenueService.monthlyTotals(lines, year);
        int[] counts = RevenueService.monthlyCounts(lines, year);
        double yearTotal = 0;
        for (double t : totals) {
            yearTotal += t;
        }
        chart.setData(year, totals, counts);
        chartTitle.setText(String.format("Revenue %d  \u00B7  RM %.2f", year, yearTotal));
        nextBtn.setEnabled(year < LocalDate.now().getYear());
    }

    // ------------------------------------------------------------ EXTRA FEATURE: monthly target
    private void updateTarget() {
        double target = Settings.monthlyTarget();
        double revenue = RevenueService.sum(RevenueService.inMonth(lines, YearMonth.now()));
        double ratio = revenue / target;
        targetValue.setText(String.format("RM %.0f of RM %.0f", revenue, target));
        targetBar.setRatio(ratio);
        targetNote.setText(ratio >= 1 ? "Target reached. Well done!"
                : String.format("%.0f%% reached, RM %.0f to go", ratio * 100, target - revenue));
    }

    private void onSetTarget() {
        String input = JOptionPane.showInputDialog(this,
                "Monthly revenue target in RM (for example 3000):",
                String.format("%.0f", Settings.monthlyTarget()));
        if (input == null) {
            return;
        }
        double value;
        try {
            value = Double.parseDouble(input.trim().replace(",", ""));
        } catch (NumberFormatException ex) {
            Theme.warn(this, "Enter a number, for example 3000.");
            return;
        }
        if (value <= 0 || value > 1000000) {
            Theme.warn(this, "The target must be more than 0 and at most RM 1,000,000.");
            return;
        }
        try {
            Settings.setMonthlyTarget(value);
            AuditLog.record(managerName, "SET TARGET", String.format("RM %.0f per month", value));
            updateTarget();
        } catch (IOException ex) {
            Theme.error(this, "Could not save the target: " + ex.getMessage());
        }
    }

    // ------------------------------------------------------------ recent activity
    private void updateActivity() {
        activityList.removeAll();
        List<String[]> events = new ArrayList<>();
        try {
            events = AuditLog.readAll();
        } catch (IOException ex) {
            // show the empty message below
        }
        if (events.isEmpty()) {
            JLabel none = new JLabel("No activity yet.");
            Theme.muted(none);
            activityList.add(none);
        }
        for (int i = 0; i < Math.min(3, events.size()); i++) {
            activityList.add(activityRow(events.get(i)));
        }
        activityList.revalidate();
        activityList.repaint();
    }

    private JComponent activityRow(String[] e) {
        JPanel row = new JPanel(new GridLayout(2, 1, 0, 0));
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(4, 0, 4, 0));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel what = new JLabel(e[2] + "  \u00B7  " + e[1]);
        what.setFont(Theme.BODY_BOLD);
        what.setForeground(Theme.TEXT);
        String when = e[0];
        try {
            LocalDateTime t = LocalDateTime.parse(e[0], STAMP);
            when = t.toLocalDate().equals(LocalDate.now()) ? "Today  " + e[0].substring(11, 16)
                    : t.format(DAY_TIME);
        } catch (RuntimeException ex) {
            // keep the raw text
        }
        JLabel detail = new JLabel(when + (e[3].isEmpty() ? "" : "  \u00B7  " + e[3]));
        Theme.muted(detail);
        row.add(what);
        row.add(detail);
        return row;
    }

    /** A thin progress bar. */
    private static final class TargetBar extends JComponent {
        private static final long serialVersionUID = 1L;
        private double ratio = 0;

        TargetBar() {
            setPreferredSize(new Dimension(100, 14));
        }

        void setRatio(double value) {
            ratio = Math.max(0, value);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int h = 12;
            int y = (getHeight() - h) / 2;
            g2.setColor(Theme.BORDER);
            g2.fillRoundRect(0, y, getWidth(), h, h, h);
            int w = (int) (getWidth() * Math.min(ratio, 1.0));
            if (w > 0) {
                g2.setColor(ratio >= 1 ? Theme.SUCCESS : Theme.ACCENT);
                g2.fillRoundRect(0, y, Math.max(w, h), h, h, h);
            }
            g2.dispose();
        }
    }
}
