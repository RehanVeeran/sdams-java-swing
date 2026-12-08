package sdams.ui.student;

import sdams.ui.common.Theme;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.swing.*;
import sdams.exception.DataAccessException;
import sdams.model.Booking;
import sdams.model.Payment;
import sdams.util.Session;

/** Top: pay for an unpaid booking. Bottom: my payment history with date/method/status filters. */
public class PaymentPanel extends JPanel {
    private final BookingService service;
    private final JComboBox<String> bookingCombo = new JComboBox<>();
    private final JComboBox<String> methodCombo = new JComboBox<>(Payment.METHODS);
    private final JTextField amountField = new JTextField(8);
    private final List<Booking> unpaid = new ArrayList<>();
    private final HistoryPanel history;

    public PaymentPanel(BookingService service) {
        super(new BorderLayout(8, 8));
        this.service = service;
        this.history = new HistoryPanel();

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setBorder(BorderFactory.createTitledBorder("Pay for a booking"));
        JButton pay = new JButton("Pay");
        pay.addActionListener(e -> pay());
        bookingCombo.addActionListener(e -> fillAmount());
        form.add(new JLabel("Unpaid booking:"));
        form.add(bookingCombo);
        form.add(new JLabel("Method:"));
        form.add(methodCombo);
        form.add(new JLabel("Amount (RM):"));
        form.add(amountField);
        form.add(pay);

        add(form, BorderLayout.NORTH);
        add(history, BorderLayout.CENTER);
        refresh();
        Theme.style(this);   // shared SDAMS look (UI_GUIDE.md)
    }

    /** Reload both the unpaid list and the history (called after bookings change). */
    public void refresh() {
        unpaid.clear();
        bookingCombo.removeAllItems();
        try {
            for (Booking b : service.unpaidBookings(Session.getCurrentUser().getId())) {
                unpaid.add(b);
                Optional<ClassInfo> c = service.findClass(b.getClassId());
                bookingCombo.addItem(b.getId() + " - " + c.map(ClassInfo::getName).orElse("?")
                        + " on " + b.getDate());
            }
        } catch (DataAccessException ex) {
            JOptionPane.showMessageDialog(this, "File problem: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
        fillAmount();
        history.refresh();
    }

    private void fillAmount() {
        int i = bookingCombo.getSelectedIndex();
        amountField.setText("");
        if (i < 0 || i >= unpaid.size()) return;
        try {
            service.findClass(unpaid.get(i).getClassId())
                    .ifPresent(c -> amountField.setText(String.format("%.2f", c.getFee())));
        } catch (DataAccessException ignored) { }
    }

    private void pay() {
        int i = bookingCombo.getSelectedIndex();
        if (i < 0 || i >= unpaid.size()) {
            JOptionPane.showMessageDialog(this, "You have no unpaid bookings.", "Payment",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            Booking b = unpaid.get(i);
            Payment p = service.pay(Session.getCurrentUser().getId(), b.getId(),
                    (String) methodCombo.getSelectedItem(), amountField.getText());
            String info = service.findClass(b.getClassId())
                    .map(c -> c.getName() + " (" + c.getDiscipline() + ") on " + b.getDate())
                    .orElse(b.getClassId());
            ReceiptDialog.show(this, p, Session.getCurrentUser().getName(), info);
            refresh();
        } catch (BookingException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot pay", JOptionPane.ERROR_MESSAGE);
        } catch (DataAccessException ex) {
            JOptionPane.showMessageDialog(this, "File problem: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Payment history table (reuses SearchableTablePanel). */
    private class HistoryPanel extends SearchableTablePanel {
        private static final int DATE_COL = 3, METHOD_COL = 4, STATUS_COL = 6;
        private final JTextField from = new JTextField(8);
        private final JTextField to = new JTextField(8);
        private final JComboBox<String> method = new JComboBox<>(
                new String[]{"All", "Cash", "Card", "E-Wallet"});
        private final JComboBox<String> status = new JComboBox<>(
                new String[]{"All", Payment.PAID, Payment.REFUNDED});

        HistoryPanel() {
            super(new String[]{"Payment ID", "Booking ID", "Class", "Date", "Method", "Amount (RM)", "Status"});
            filterBar.add(new JLabel("From (yyyy-mm-dd):"));
            filterBar.add(from);
            filterBar.add(new JLabel("To:"));
            filterBar.add(to);
            filterBar.add(new JLabel("Method:"));
            filterBar.add(method);
            filterBar.add(new JLabel("Status:"));
            filterBar.add(status);
            JButton apply = new JButton("Apply Filters");
            apply.addActionListener(e -> refresh());
            filterBar.add(apply);
        }

        @Override
        protected List<Object[]> fetchRows() throws DataAccessException {
            List<Object[]> rows = new ArrayList<>();
            for (Payment p : service.myPayments(Session.getCurrentUser().getId())) {
                String className = service.myBookings(Session.getCurrentUser().getId()).stream()
                        .filter(b -> b.getId().equals(p.getBookingId())).findFirst()
                        .flatMap(b -> {
                            try { return service.findClass(b.getClassId()); }
                            catch (DataAccessException e) { return Optional.empty(); }
                        }).map(ClassInfo::getName).orElse("?");
                rows.add(new Object[]{p.getId(), p.getBookingId(), className, p.getDate(), p.getMethod(),
                        String.format("%.2f", p.getAmount()), p.getStatus()});
            }
            return rows;
        }

        @Override
        protected boolean extraFilter(Object[] row) {
            LocalDate d = (LocalDate) row[DATE_COL];
            try {
                if (!from.getText().isBlank() && d.isBefore(LocalDate.parse(from.getText().trim()))) return false;
                if (!to.getText().isBlank() && d.isAfter(LocalDate.parse(to.getText().trim()))) return false;
            } catch (DateTimeParseException ex) {
                return true; // ignore a half-typed date
            }
            if (!"All".equals(method.getSelectedItem()) && !method.getSelectedItem().equals(row[METHOD_COL])) return false;
            return "All".equals(status.getSelectedItem()) || status.getSelectedItem().equals(row[STATUS_COL]);
        }

        @Override
        protected void resetFilters() {
            from.setText("");
            to.setText("");
            method.setSelectedIndex(0);
            status.setSelectedIndex(0);
        }
    }
}
