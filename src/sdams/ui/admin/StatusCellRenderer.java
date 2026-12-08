package sdams.ui.admin;

import java.awt.Component;

import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

import sdams.ui.common.Theme;

/** Colours status cells: ACTIVE / PAID green, INACTIVE / REFUNDED red, anything else amber. */
public class StatusCellRenderer extends DefaultTableCellRenderer {

    private static final long serialVersionUID = 1L;

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        String status = value == null ? "" : value.toString().toUpperCase();
        setFont(Theme.FONT_BOLD);
        setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        switch (status) {
            case "ACTIVE", "PAID" -> setForeground(Theme.SUCCESS);
            case "INACTIVE", "REFUNDED" -> setForeground(Theme.DANGER);
            default -> setForeground(Theme.WARNING);
        }
        return this;
    }
}
