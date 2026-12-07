package sdams.ui.facility;

import sdams.ui.common.Theme;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import sdams.exception.DataAccessException;
import sdams.model.Equipment;
import sdams.repository.EquipmentRepository;

/** Stock report: per-item stock plus a summary. Only ACTIVE items are counted. */
public class StockReportPanel extends JPanel {

    private static final String[] COLUMNS = {
        "ID", "Name", "Category", "Quantity", "Minimum", "Shortfall", "Stock level"
    };
    private static final int LEVEL_COLUMN = 6;

    private final EquipmentRepository repo = new EquipmentRepository();

    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JLabel typesLabel = new JLabel();
    private final JLabel quantityLabel = new JLabel();
    private final JLabel lowLabel = new JLabel();

    public StockReportPanel() {
        setLayout(new BorderLayout(8, 8));

        Font bold = typesLabel.getFont().deriveFont(Font.BOLD, 14f);
        typesLabel.setFont(bold);
        quantityLabel.setFont(bold);
        lowLabel.setFont(bold);

        JPanel summary = new JPanel(new FlowLayout(FlowLayout.LEFT, 30, 8));
        summary.add(typesLabel);
        summary.add(quantityLabel);
        summary.add(lowLabel);
        JButton refreshButton = new JButton("Refresh");
        summary.add(refreshButton);
        add(summary, BorderLayout.NORTH);

        table.setRowHeight(24);
        table.setDefaultRenderer(Object.class, new LevelRenderer());
        add(new JScrollPane(table), BorderLayout.CENTER);

        refreshButton.addActionListener(e -> loadReport());
        loadReport();
        Theme.style(this);   // shared SDAMS look (UI_GUIDE.md)
    }

    private void loadReport() {
        tableModel.setRowCount(0);
        try {
            List<Equipment> items = repo.findActive();
            int totalQuantity = 0;
            int belowMinimum = 0;
            for (Equipment eq : items) {
                boolean low = eq.isLowStock();
                int shortfall = low ? eq.getMinimumStock() - eq.getQuantity() : 0;
                totalQuantity += eq.getQuantity();
                if (low) {
                    belowMinimum++;
                }
                tableModel.addRow(new Object[] {
                    eq.getEquipmentId(), eq.getName(), eq.getCategory(),
                    eq.getQuantity(), eq.getMinimumStock(), shortfall,
                    low ? "LOW" : "OK"
                });
            }
            typesLabel.setText("Total item types: " + items.size());
            quantityLabel.setText("Total quantity: " + totalQuantity);
            lowLabel.setText("Below minimum: " + belowMinimum);
        } catch (DataAccessException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Rows with stock level LOW are shaded red. */
    private class LevelRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
            if (!isSelected) {
                c.setForeground(Theme.TEXT);
                boolean low = "LOW".equals(tableModel.getValueAt(row, LEVEL_COLUMN));
                c.setBackground(low ? Theme.DANGER_SOFT : Theme.SURFACE);
            }
            return c;
        }
    }
}
