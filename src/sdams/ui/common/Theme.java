package sdams.ui.common;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.Arrays;

import javax.swing.AbstractButton;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;

/**
 * SDAMS shared look and feel (see UI_GUIDE.md). ONE file, used by EVERY module.
 *
 * Palette: navy + teal on a soft grey-blue page, white cards.
 * Buttons: primary (teal), secondary (white outline), danger (red), dark (navy), ghost (on navy).
 *
 * Screens never hard-code a colour or font: they call the helpers below,
 * usually from a private applyTheme() method at the end of the constructor.
 */
public final class Theme {

    private Theme() { }

    public static final String APP_NAME = "SELF DEFENSE ACADEMY";
    public static final String APP_SHORT = "SDAMS";

    // ------------------------------------------------------------ Colours
    public static final Color NAVY        = new Color(0x1E2A4A);  // sidebar, table header, titles
    public static final Color NAVY_DARK   = new Color(0x141C33);  // selected menu item
    public static final Color NAVY_HOVER  = new Color(0x2A3960);  // hover on navy
    public static final Color NAVY_TEXT   = new Color(0xB8C4DD);  // muted text on navy
    public static final Color NAVY_LINE   = new Color(0x38496F);  // divider on navy

    public static final Color ACCENT      = new Color(0x0EA5A4);  // teal: primary buttons, highlights
    public static final Color ACCENT_DARK = new Color(0x0B8685);  // teal hover
    public static final Color BACKGROUND  = new Color(0xF4F6FA);  // page
    public static final Color SURFACE     = Color.WHITE;          // cards, tables, dialogs
    public static final Color BORDER      = new Color(0xE2E8F0);  // thin borders
    public static final Color TEXT        = new Color(0x1F2937);  // main text
    public static final Color TEXT_MUTED  = new Color(0x6B7280);  // hints, captions
    public static final Color ROW_ALT     = new Color(0xF8FAFC);  // zebra rows
    public static final Color SELECTION   = new Color(0xCCFBF1);  // selected table row

    public static final Color SUCCESS     = new Color(0x16A34A);
    public static final Color WARNING     = new Color(0xF59E0B);
    public static final Color DANGER      = new Color(0xDC2626);
    public static final Color DANGER_DARK = new Color(0xB91C1C);

    // ------------------------------------------------------------ Fonts
    private static final String FAMILY = pickFamily();

    public static final Font TITLE     = new Font(FAMILY, Font.BOLD, 22);
    public static final Font HEADING   = new Font(FAMILY, Font.BOLD, 16);
    public static final Font BODY      = new Font(FAMILY, Font.PLAIN, 13);
    public static final Font BODY_BOLD = new Font(FAMILY, Font.BOLD, 13);
    public static final Font SMALL     = new Font(FAMILY, Font.PLAIN, 12);
    public static final Font BIG       = new Font(FAMILY, Font.BOLD, 24);

    // ------------------------------------------------------------ Spacing
    public static final int GAP = 10;
    public static final int PAGE_PAD = 20;
    private static final int RADIUS = 10;

    private static String pickFamily() {
        try {
            String[] names = GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getAvailableFontFamilyNames();
            if (Arrays.asList(names).contains("Segoe UI")) {
                return "Segoe UI";
            }
        } catch (RuntimeException ex) {
            // fall through to the default
        }
        return Font.SANS_SERIF;
    }

    /** Call ONCE at application start, before creating any window. */
    public static void install() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            // keep the default look and feel
        }
        UIManager.put("Label.font", BODY);
        UIManager.put("TextField.font", BODY);
        UIManager.put("PasswordField.font", BODY);
        UIManager.put("ComboBox.font", BODY);
        UIManager.put("Table.font", BODY);
        UIManager.put("Button.font", BODY_BOLD);
        UIManager.put("RadioButton.font", BODY);
        UIManager.put("CheckBox.font", BODY);
        UIManager.put("TabbedPane.font", BODY_BOLD);
        UIManager.put("OptionPane.messageFont", BODY);
        UIManager.put("OptionPane.buttonFont", BODY);
        UIManager.put("ToolTip.font", SMALL);
    }

    // ------------------------------------------------------------ Labels
    public static void title(JLabel label) {
        label.setFont(TITLE);
        label.setForeground(NAVY);
    }

    public static void heading(JLabel label) {
        label.setFont(HEADING);
        label.setForeground(NAVY);
    }

    public static void subtitle(JLabel label) {
        label.setFont(BODY);
        label.setForeground(TEXT_MUTED);
    }

    /** Bold caption in front of a field. */
    public static void caption(JLabel label) {
        label.setFont(BODY_BOLD);
        label.setForeground(TEXT);
    }

    public static void label(JLabel label) {
        label.setFont(BODY);
        label.setForeground(TEXT);
    }

    public static void muted(JLabel label) {
        label.setFont(SMALL);
        label.setForeground(TEXT_MUTED);
    }

    // ------------------------------------------------------------ Inputs
    public static void field(JTextComponent field) {
        field.setFont(BODY);
        field.setForeground(TEXT);
        field.setBackground(SURFACE);
        field.setCaretColor(ACCENT);
        field.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true),
                new EmptyBorder(7, 11, 7, 11)));
    }

    public static void combo(JComboBox<?> box) {
        box.setFont(BODY);
        box.setForeground(TEXT);
        box.setBackground(SURFACE);
    }

    public static void option(AbstractButton b) {
        b.setFont(BODY);
        b.setForeground(TEXT);
        b.setOpaque(false);
        b.setFocusPainted(false);
    }

    // ------------------------------------------------------------ Buttons
    /** Main action: Search, Add, Generate, Log in, Save. */
    public static void primary(JButton b) {
        styleButton(b, ACCENT, ACCENT_DARK, Color.WHITE, null);
    }

    /** Neutral action: Reset, Edit, Cancel, Previous, Next. */
    public static void secondary(JButton b) {
        styleButton(b, SURFACE, BACKGROUND, TEXT, BORDER);
    }

    /** Destructive action: Delete. */
    public static void danger(JButton b) {
        styleButton(b, DANGER, DANGER_DARK, Color.WHITE, null);
    }

    /** Other important action: Save as image, Set target. */
    public static void dark(JButton b) {
        styleButton(b, NAVY, NAVY_HOVER, Color.WHITE, null);
    }

    /** For buttons on the navy sidebar. */
    public static void ghost(JButton b) {
        styleButton(b, NAVY, NAVY_HOVER, Color.WHITE, NAVY_LINE);
    }

    private static void styleButton(AbstractButton b, Color base, Color hover,
                                    Color foreground, Color outline) {
        b.setUI(new RoundedButtonUI(base, hover, outline));
        b.setFont(BODY_BOLD);
        b.setForeground(foreground);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setBorder(new EmptyBorder(9, 20, 9, 20));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /** Paints a rounded button that looks the same on every look and feel. */
    private static final class RoundedButtonUI extends BasicButtonUI {
        private final Color base;
        private final Color hover;
        private final Color outline;

        RoundedButtonUI(Color base, Color hover, Color outline) {
            this.base = base;
            this.hover = hover;
            this.outline = outline;
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            AbstractButton b = (AbstractButton) c;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Color fill;
            if (!b.isEnabled()) {
                fill = BORDER;
            } else if (b.getModel().isPressed()) {
                fill = hover.darker();
            } else if (b.getModel().isRollover()) {
                fill = hover;
            } else {
                fill = base;
            }
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, RADIUS, RADIUS);
            if (outline != null && b.isEnabled()) {
                g2.setColor(outline);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, RADIUS, RADIUS);
            }
            super.paint(g2, c);
            g2.dispose();
        }

        @Override
        protected void paintText(Graphics g, JComponent c, Rectangle textRect, String text) {
            AbstractButton b = (AbstractButton) c;
            FontMetrics fm = g.getFontMetrics(b.getFont());
            g.setFont(b.getFont());
            g.setColor(b.isEnabled() ? b.getForeground() : TEXT_MUTED);
            g.drawString(text, textRect.x, textRect.y + fm.getAscent());
        }
    }

    // ------------------------------------------------------------ Tables
    /** Navy header, zebra rows, teal selection, no grid lines. */
    public static void table(JTable table) {
        table.setFont(BODY);
        table.setForeground(TEXT);
        table.setRowHeight(34);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(TEXT);

        table.setDefaultRenderer(Object.class, cells(false));
        table.setDefaultRenderer(Number.class, cells(true));

        DefaultTableCellRenderer head = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, false, false, row, col);
                setBackground(NAVY);
                setForeground(Color.WHITE);
                setFont(BODY_BOLD);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                setHorizontalAlignment(LEFT);
                return this;
            }
        };
        JTableHeader header = table.getTableHeader();
        header.setDefaultRenderer(head);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 38));
    }

    /** Right-align number columns (call AFTER the table has its model). Doubles show 2 decimals. */
    public static void rightAlign(JTable table, int... columns) {
        for (int c : columns) {
            table.getColumnModel().getColumn(c).setCellRenderer(cells(true));
        }
    }

    private static DefaultTableCellRenderer cells(final boolean right) {
        return new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void setValue(Object value) {
                if (value instanceof Double) {
                    setText(String.format("%.2f", (Double) value));
                } else {
                    super.setValue(value);
                }
            }

            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, false, row, col);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                setHorizontalAlignment(right ? RIGHT : LEFT);
                setForeground(TEXT);
                setBackground(selected ? SELECTION : (row % 2 == 0 ? SURFACE : ROW_ALT));
                return this;
            }
        };
    }

    /** Starting width of each column; the columns then share the real width in this proportion. */
    public static void columnWidths(JTable table, int... widths) {
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    /** Scroll pane that holds a table: header attached, no border (it sits inside a Card). */
    public static void scroll(JScrollPane pane) {
        Component view = pane.getViewport().getView();
        if (view instanceof JTable) {
            pane.setColumnHeaderView(((JTable) view).getTableHeader());
        }
        pane.setBorder(new EmptyBorder(0, 0, 0, 0));
        pane.getViewport().setBackground(SURFACE);
        pane.setBackground(SURFACE);
    }

    // ------------------------------------------------------------ Messages
    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static void warn(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Please check",
                JOptionPane.WARNING_MESSAGE);
    }

    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error",
                JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
