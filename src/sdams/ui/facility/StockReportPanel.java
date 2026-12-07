package sdams.ui.facility;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import sdams.exception.DataAccessException;
import sdams.model.Equipment;
import sdams.repository.EquipmentRepository;
import sdams.ui.facility.FacilityTheme.CellRenderer;
import sdams.ui.facility.FacilityTheme.Kind;

/** Stock report: per-item stock plus a summary. Only ACTIVE items are counted. */
public class StockReportPanel extends JPanel {

    private static final String[] COLUMNS = {
        "ID", "Name", "Category", "Quantity", "Minimum", "Shortfall", "Stock level"
    };
    private static final int[] WIDTHS = { 70, 220, 140, 90, 90, 90, 120 };
    private static final int LEVEL_COLUMN = 6;
    private static final String LOW = "LOW_STOCK";
    private static final String OK = "OK";

    private final EquipmentRepository repo = new EquipmentRepository();

    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JLabel typesValue = new JLabel("0");
    private final JLabel quantityValue = new JLabel("0");
    private final JLabel lowValue = new JLabel("0");

    public StockReportPanel() {
        FacilityTheme.stylePage(this, "Stock Report",
                "Stock levels for all active equipment");

        JPanel tiles = new JPanel(new GridLayout(1, 3, 16, 0));
        tiles.setOpaque(false);
        tiles.add(FacilityTheme.statTile("Total item types", typesValue, FacilityTheme.TEAL));
        tiles.add(FacilityTheme.statTile("Total quantity", quantityValue, FacilityTheme.NAVY));
        tiles.add(FacilityTheme.statTile("Below minimum stock", lowValue, FacilityTheme.RED));

        JButton refreshButton = FacilityTheme.button("Refresh", Kind.OUTLINE);
        JLabel note = FacilityTheme.label("Inactive items are not counted");
        note.setForeground(FacilityTheme.MUTED);
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(note, BorderLayout.WEST);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(refreshButton);
        toolbar.add(right, BorderLayout.EAST);

        JPanel card = FacilityTheme.card();
        card.add(toolbar, BorderLayout.NORTH);
        card.add(FacilityTheme.styleTable(table), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(tiles, BorderLayout.NORTH);
        body.add(card, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        FacilityTheme.RowTint lowTint = row ->
                LOW.equals(tableModel.getValueAt(row, LEVEL_COLUMN)) ? FacilityTheme.LOW_ROW : (Color) null;
        for (int i = 0; i < COLUMNS.length; i++) {
            boolean badge = (i == LEVEL_COLUMN);
            table.getColumnModel().getColumn(i).setCellRenderer(new CellRenderer(badge, lowTint));
            table.getColumnModel().getColumn(i).setPreferredWidth(WIDTHS[i]);
        }

        refreshButton.addActionListener(e -> loadReport());
        loadReport();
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
                    low ? LOW : OK
                });
            }
            typesValue.setText(String.valueOf(items.size()));
            quantityValue.setText(String.valueOf(totalQuantity));
            lowValue.setText(String.valueOf(belowMinimum));
        } catch (DataAccessException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
