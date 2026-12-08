package sdams.ui.common;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;

/**
 * One place for every colour, font and spacing value in SDAMS (see UI_GUIDE.md).
 * Modules call these helpers instead of hard-coding styles.
 */
public final class Theme {

    // ---------- Palette ----------
    public static final Color NAVY       = new Color(0x1E2A4A);
    public static final Color NAVY_DARK  = new Color(0x141C33);
    public static final Color ACCENT     = new Color(0x0EA5A4);
    public static final Color BACKGROUND = new Color(0xF4F6FA);
    public static final Color SURFACE    = Color.WHITE;
    public static final Color BORDER     = new Color(0xE2E8F0);
    public static final Color TEXT       = new Color(0x1F2937);
    public static final Color TEXT_MUTED = new Color(0x6B7280);
    public static final Color SUCCESS    = new Color(0x16A34A);
    public static final Color WARNING    = new Color(0xF59E0B);
    public static final Color DANGER     = new Color(0xDC2626);

    // ---------- Typography ----------
    private static final String FAMILY = "Segoe UI";          // falls back to the system sans-serif
    public static final Font FONT_TITLE   = new Font(FAMILY, Font.BOLD, 22);
    public static final Font FONT_HEADING = new Font(FAMILY, Font.BOLD, 16);
    public static final Font FONT_BODY    = new Font(FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BOLD    = new Font(FAMILY, Font.BOLD, 13);
    public static final Font FONT_CAPTION = new Font(FAMILY, Font.PLAIN, 12);

    // ---------- Spacing ----------
    public static final int PAGE_PADDING = 20;
    public static final int GAP = 10;

    private Theme() { }

    // ---------- Containers ----------

    public static void page(JPanel panel) {
        panel.setBackground(BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(PAGE_PADDING, PAGE_PADDING, PAGE_PADDING, PAGE_PADDING));
    }

    /** White card with a thin border, for forms and report content. */
    public static void card(JPanel panel) {
        panel.setBackground(SURFACE);
        panel.setOpaque(true);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));
    }

    /** Panels used only for arranging other components (no own background). */
    public static void transparent(JPanel panel) {
        panel.setOpaque(false);
    }

    // ---------- Labels ----------

    public static void title(JLabel label)   { style(label, FONT_TITLE, NAVY); }
    public static void heading(JLabel label) { style(label, FONT_HEADING, NAVY); }
    public static void label(JLabel label)   { style(label, FONT_BODY, TEXT); }
    public static void muted(JLabel label)   { style(label, FONT_CAPTION, TEXT_MUTED); }

    private static void style(JLabel label, Font font, Color color) {
        label.setFont(font);
        label.setForeground(color);
    }

    // ---------- Inputs ----------

    /** Text fields, password fields and combo boxes. */
    public static void field(JComponent field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT);
        if (!(field instanceof javax.swing.JComboBox)) {
            field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER),
                    BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        }
    }

    // ---------- Buttons ----------

    public static void primary(AbstractButton button) {
        button(button, ACCENT, Color.WHITE, BorderFactory.createEmptyBorder(8, 16, 8, 16));
    }

    public static void secondary(AbstractButton button) {
        button(button, SURFACE, NAVY, BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(7, 15, 7, 15)));
    }

    public static void danger(AbstractButton button) {
        button(button, DANGER, Color.WHITE, BorderFactory.createEmptyBorder(8, 16, 8, 16));
    }

    private static void button(AbstractButton button, Color bg, Color fg, Border border) {
        button.setFont(FONT_BOLD);
        button.setBackground(bg);
        button.setForeground(fg);
        button.setBorder(border);
        button.setContentAreaFilled(false);   // let our background show on every look-and-feel
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    // ---------- Tables ----------

    public static void table(JTable table) {
        table.setFont(FONT_BODY);
        table.setForeground(TEXT);
        table.setBackground(SURFACE);
        table.setRowHeight(28);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER);
        table.setSelectionBackground(new Color(0xCCF1F0));      // light tint of ACCENT
        table.setSelectionForeground(TEXT);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int row, int column) {
                super.getTableCellRendererComponent(t, value, selected, false, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));   // padding inside every cell
                return this;
            }
        });
        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(NAVY);
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int row, int column) {
                super.getTableCellRendererComponent(t, value, false, false, row, column);
                setBackground(NAVY);
                setForeground(Color.WHITE);
                setFont(FONT_BOLD);
                setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
                return this;
            }
        });
    }

    public static void scroll(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER));
        scrollPane.getViewport().setBackground(SURFACE);
    }

    // ---------- Messages ----------

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void warn(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Please confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
