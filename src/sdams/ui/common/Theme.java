package sdams.ui.common;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GraphicsEnvironment;
import java.awt.Graphics;
import java.awt.Graphics2D;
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
import javax.swing.JPanel;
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
 * SDAMS shared look and feel. ONE file, used by EVERY module.
 *
 * How to use:
 *   1. The main app calls Theme.install() once, before any window is created.
 *   2. In your panel, build the layout in WindowBuilder, then call the helpers
 *      from a method named applyTheme(), e.g.  Theme.primary(addBtn);
 *   3. Never hard-code a colour or font in a module. Use the constants below.
 *
 * Palette: navy + teal on a soft grey-blue background, white "cards".
 */
public final class Theme {

    private Theme() { }

    // ------------------------------------------------------------ Colours
    public static final Color NAVY        = new Color(0x1E2A4A); // sidebar, table header, titles
    public static final Color NAVY_DARK   = new Color(0x141C33); // sidebar hover / selected
    public static final Color ACCENT      = new Color(0x0EA5A4); // primary buttons, highlights
    public static final Color ACCENT_DARK = new Color(0x0B8685); // primary button hover
    public static final Color BACKGROUND  = new Color(0xF4F6FA); // page background
    public static final Color SURFACE     = Color.WHITE;         // cards, tables, dialogs
    public static final Color BORDER      = new Color(0xE2E8F0); // thin borders
    public static final Color TEXT        = new Color(0x1F2937); // main text
    public static final Color TEXT_MUTED  = new Color(0x6B7280); // hints, captions
    public static final Color SUCCESS     = new Color(0x16A34A);
    public static final Color WARNING     = new Color(0xF59E0B);
    public static final Color DANGER      = new Color(0xDC2626); // delete, errors
    public static final Color DANGER_DARK = new Color(0xB91C1C);
    public static final Color ROW_ALT     = new Color(0xF8FAFC); // zebra rows
    public static final Color SELECTION   = new Color(0xCCFBF1); // selected table row

    // ------------------------------------------------------------ Fonts
    private static final String FAMILY = pickFamily();

    public static final Font TITLE     = new Font(FAMILY, Font.BOLD, 22);
    public static final Font HEADING   = new Font(FAMILY, Font.BOLD, 16);
    public static final Font BODY      = new Font(FAMILY, Font.PLAIN, 13);
    public static final Font BODY_BOLD = new Font(FAMILY, Font.BOLD, 13);
    public static final Font SMALL     = new Font(FAMILY, Font.PLAIN, 12);

    // ------------------------------------------------------------ Spacing
    public static final int PAD = 20;   // outer padding of a page
    public static final int GAP = 10;   // gap between components
    private static final int RADIUS = 10;

    private static String pickFamily() {
        String[] names = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames();
        for (String preferred : new String[] {"Segoe UI", "Inter", "Roboto"}) {
            if (Arrays.asList(names).contains(preferred)) {
                return preferred;
            }
        }
        return Font.SANS_SERIF;
    }

    /** Call ONCE at application start, before creating any window. */
    public static void install() {
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("Label.font", BODY);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("TextField.font", BODY);
        UIManager.put("PasswordField.font", BODY);
        UIManager.put("ComboBox.font", BODY);
        UIManager.put("Table.font", BODY);
        UIManager.put("Button.font", BODY_BOLD);
        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("OptionPane.messageFont", BODY);
        UIManager.put("OptionPane.buttonFont", BODY);
        UIManager.put("ToolTip.font", SMALL);
    }

    // ------------------------------------------------------------ Panels
    /** Page background plus standard outer padding. Use on every screen panel. */
    public static void page(JPanel panel) {
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(PAD, PAD, PAD, PAD));
    }

    /** Make a panel transparent so it shows the page colour (toolbars, button rows). */
    public static void transparent(JComponent c) {
        c.setOpaque(false);
    }

    /** White rounded-looking card: white background, thin border, inner padding. */
    public static void card(JPanel panel) {
        panel.setBackground(SURFACE);
        panel.setBorder(new CompoundBorder(new LineBorder(BORDER),
                new EmptyBorder(GAP + 4, GAP + 4, GAP + 4, GAP + 4)));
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

    public static void label(JLabel label) {
        label.setFont(BODY);
        label.setForeground(TEXT);
    }

    public static void muted(JLabel label) {
        label.setFont(SMALL);
        label.setForeground(TEXT_MUTED);
    }

    // ------------------------------------------------------------ Inputs
    /** Works for JTextField, JPasswordField, JTextArea. */
    public static void field(JTextComponent field) {
        field.setFont(BODY);
        field.setForeground(TEXT);
        field.setBackground(SURFACE);
        field.setCaretColor(NAVY);
        field.setBorder(new CompoundBorder(new LineBorder(BORDER),
                new EmptyBorder(6, 10, 6, 10)));
    }

    public static void combo(JComboBox<?> box) {
        box.setFont(BODY);
        box.setForeground(TEXT);
        box.setBackground(SURFACE);
    }

    // ------------------------------------------------------------ Buttons
    /** Main action (Save, Generate, Add). One per screen section. */
    public static void primary(JButton b) {
        styleButton(b, ACCENT, ACCENT_DARK, Color.WHITE, false);
    }

    /** Neutral action (Search, Reset, Cancel). */
    public static void secondary(JButton b) {
        styleButton(b, SURFACE, ROW_ALT, TEXT, true);
    }

    /** Destructive action (Delete). */
    public static void danger(JButton b) {
        styleButton(b, DANGER, DANGER_DARK, Color.WHITE, false);
    }

    private static void styleButton(AbstractButton b, Color base, Color hover,
                                    Color foreground, boolean outlined) {
        b.setUI(new RoundedButtonUI(base, hover, outlined));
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

    /** Paints a rounded button that works on every look and feel. */
    private static final class RoundedButtonUI extends BasicButtonUI {
        private final Color base;
        private final Color hover;
        private final boolean outlined;

        RoundedButtonUI(Color base, Color hover, boolean outlined) {
            this.base = base;
            this.hover = hover;
            this.outlined = outlined;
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

            if (outlined) {
                g2.setColor(BORDER);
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

        DefaultTableCellRenderer cell = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, false, row, col);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                setForeground(TEXT);
                setBackground(selected ? SELECTION : (row % 2 == 0 ? SURFACE : ROW_ALT));
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, cell);
        table.setDefaultRenderer(Number.class, cell);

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

    /** Put a thin border around the scroll pane that holds a table. */
    public static void scroll(JScrollPane pane) {
        pane.setBorder(new LineBorder(BORDER));
        pane.getViewport().setBackground(SURFACE);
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