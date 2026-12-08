package sdams.ui.common;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.GridBagLayout;
import java.awt.LayoutManager;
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
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.UIResource;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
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

    // Soft status backgrounds for table cells (low stock, high priority, poor attendance...)
    public static final Color DANGER_SOFT  = new Color(0xFEE2E2);
    public static final Color DANGER_TEXT  = new Color(0x991B1B);
    public static final Color WARNING_SOFT = new Color(0xFEF3C7);
    public static final Color ORANGE_SOFT  = new Color(0xFFEDD5);
    public static final Color SUCCESS_SOFT = new Color(0xDCFCE7);

    // ------------------------------------------------------------ Fonts
    private static final String FAMILY = pickFamily();

    public static final Font TITLE     = new Font(FAMILY, Font.BOLD, 22);
    public static final Font HEADING   = new Font(FAMILY, Font.BOLD, 16);
    public static final Font BODY      = new Font(FAMILY, Font.PLAIN, 13);
    public static final Font BODY_BOLD = new Font(FAMILY, Font.BOLD, 13);
    public static final Font SMALL     = new Font(FAMILY, Font.PLAIN, 12);
    public static final Font BIG       = new Font(FAMILY, Font.BOLD, 24);

    // Other names for the same fonts (used by the Administrator module)
    public static final Font FONT_TITLE   = TITLE;
    public static final Font FONT_HEADING = HEADING;
    public static final Font FONT_BODY    = BODY;
    public static final Font FONT_BOLD    = BODY_BOLD;
    public static final Font FONT_CAPTION = SMALL;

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

    // ------------------------------------------------------------ Panels
    /** Use on every screen panel: transparent, no padding (the window already provides both). */
    public static void page(JPanel panel) {
        panel.setOpaque(false);
        panel.setBorder(null);
    }

    /** A plain panel as a white box with a thin border and inner padding (or use the Card class). */
    public static void card(JPanel panel) {
        panel.setBackground(SURFACE);
        panel.setOpaque(true);
        panel.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true),
                new EmptyBorder(14, 14, 14, 14)));
    }

    /** Make a panel transparent so it shows the page colour (toolbars, button rows). */
    public static void transparent(JComponent c) {
        c.setOpaque(false);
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

    /** Same as combo(box), so field(...) can be used for every input. */
    public static void field(JComboBox<?> box) {
        combo(box);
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

    // ------------------------------------------------------------ Whole-screen styling
    /**
     * Styles a whole screen in one call, for screens built with plain Swing components.
     * Put it as the LAST line of the screen's constructor:  Theme.style(this);
     *
     * It only changes the look, never the behaviour:
     *  - the screen becomes transparent on the page, its search/filter bar and tables sit in white cards
     *  - buttons get the theme colours by their text (Delete/Cancel Booking = danger,
     *    Search/Save/Add/Pay/Book/Submit = primary, the rest = secondary)
     *  - tables get the navy header and zebra rows; a table's OWN colour renderer is kept
     *  - text fields, combo boxes, check/radio buttons, labels and titled boxes get the theme fonts
     */
    public static void style(JComponent screen) {
        screen.setOpaque(false);
        if (screen.getBorder() instanceof EmptyBorder) {
            screen.setBorder(null);   // the app shell already pads the page
        }
        LayoutManager layout = screen.getLayout();
        if (layout instanceof BorderLayout) {
            ((BorderLayout) layout).setHgap(14);
            ((BorderLayout) layout).setVgap(14);
            Component north = ((BorderLayout) layout).getLayoutComponent(BorderLayout.NORTH);
            if (north instanceof JPanel && !(north instanceof Card)
                    && !(((JPanel) north).getBorder() instanceof TitledBorder)) {
                wrapInCard(north);
            }
        }
        styleTree(screen);
    }

    private static void styleTree(Container c) {
        for (Component k : c.getComponents()) {
            styleOne(k);
        }
    }

    private static void styleOne(Component k) {
        if (k instanceof JScrollPane) {
            JScrollPane sp = (JScrollPane) k;
            Component view = sp.getViewport().getView();
            if (view instanceof JTable) {
                styleTable((JTable) view);
                scroll(sp);
                if (!(sp.getParent() instanceof Card)) {
                    wrapInCard(sp);
                }
            } else if (view instanceof JTextArea) {
                JTextArea area = (JTextArea) view;
                area.setFont(area.getFont().getFamily().equals(Font.MONOSPACED) ? area.getFont() : BODY);
                area.setForeground(TEXT);
                area.setBackground(SURFACE);
                area.setBorder(new EmptyBorder(6, 10, 6, 10));
                sp.setBorder(new LineBorder(BORDER, 1, true));
            } else if (view instanceof Container) {
                sp.setOpaque(false);
                sp.getViewport().setOpaque(false);
                styleTree((Container) view);
            }
            return;
        }
        if (k instanceof JTable) {
            styleTable((JTable) k);
            return;
        }
        if (k instanceof JButton) {
            styleButtonByText((JButton) k);
            return;
        }
        if (k instanceof JTextArea) {
            return;   // handled with its scroll pane
        }
        if (k instanceof JTextComponent) {
            field((JTextComponent) k);
            return;
        }
        if (k instanceof JComboBox) {
            combo((JComboBox<?>) k);
            return;
        }
        if (k instanceof JToggleButton && !(k instanceof Pill)) {
            option((AbstractButton) k);
            return;
        }
        if (k instanceof JLabel) {
            JLabel l = (JLabel) k;
            boolean bold = l.getFont() != null && l.getFont().isBold();
            l.setFont(bold ? BODY_BOLD : BODY);
            if (l.getForeground() instanceof UIResource) {
                l.setForeground(TEXT);
            }
            return;
        }
        if (k instanceof JTabbedPane) {
            k.setFont(BODY_BOLD);
            styleTree((Container) k);
            return;
        }
        if (k instanceof Card) {
            styleTree((Container) k);
            return;
        }
        if (k instanceof JComponent && ((JComponent) k).getBorder() instanceof TitledBorder
                && !(k instanceof JPanel)) {
            ((TitledBorder) ((JComponent) k).getBorder()).setTitleFont(BODY_BOLD);
        }
        if (k instanceof JPanel) {
            JPanel p = (JPanel) k;
            Border b = p.getBorder();
            p.setOpaque(false);
            if (b instanceof EmptyBorder) {
                p.setBorder(null);
            }
            if (b instanceof TitledBorder) {
                // a titled box becomes a white rounded Card with a navy heading
                String title = ((TitledBorder) b).getTitle();
                p.setBorder(null);
                styleTree(p);
                Card card = wrapInCard(p);
                if (card != null && title != null && !title.isEmpty()) {
                    JLabel heading = new JLabel(title);
                    heading.setFont(BODY_BOLD);
                    heading.setForeground(NAVY);
                    heading.setBorder(new EmptyBorder(2, 2, 6, 0));
                    card.add(heading, BorderLayout.NORTH);
                }
                return;
            }
            styleTree(p);
            // a search bar above a table (inside a sub-panel) also goes in a card
            if (p.getLayout() instanceof BorderLayout) {
                BorderLayout bl = (BorderLayout) p.getLayout();
                Component north = bl.getLayoutComponent(BorderLayout.NORTH);
                Component center = bl.getLayoutComponent(BorderLayout.CENTER);
                if (north instanceof JPanel && !(north instanceof Card) && center instanceof Card) {
                    wrapInCard(north);
                }
                bl.setVgap(Math.max(bl.getVgap(), 12));
            }
            return;
        }
        if (k instanceof Container) {
            styleTree((Container) k);
        }
    }

    /** Theme colours by the button's text (decided once, when the screen is styled). */
    private static void styleButtonByText(JButton b) {
        String t = b.getText() == null ? "" : b.getText().toLowerCase();
        if (t.contains("delete") || t.contains("remove") || t.startsWith("cancel ")) {
            danger(b);
        } else if (t.contains("image") || t.contains("export") || t.contains("print")) {
            dark(b);
        } else if (t.startsWith("search") || t.startsWith("save") || t.startsWith("add")
                || t.startsWith("pay") || t.startsWith("book") || t.startsWith("submit")
                || t.startsWith("apply") || t.startsWith("generate") || t.startsWith("log in")) {
            primary(b);
        } else {
            secondary(b);
        }
    }

    /** Like table(...), but keeps a renderer the screen set itself (status colours etc.). */
    private static void styleTable(JTable table) {
        TableCellRenderer ownObject = table.getDefaultRenderer(Object.class);
        boolean customObject = !(ownObject instanceof UIResource);
        table(table);
        if (customObject) {
            table.setDefaultRenderer(Object.class, ownObject);
        }
    }

    /** Puts a component inside a white rounded Card, in the same place of its parent. */
    private static Card wrapInCard(Component comp) {
        Container parent = comp.getParent();
        if (parent == null) {
            return null;
        }
        LayoutManager layout = parent.getLayout();
        Object constraints = null;
        if (layout instanceof BorderLayout) {
            constraints = ((BorderLayout) layout).getConstraints(comp);
        } else if (layout instanceof GridBagLayout) {
            constraints = ((GridBagLayout) layout).getConstraints(comp);
        }
        int index = -1;
        Component[] siblings = parent.getComponents();
        for (int i = 0; i < siblings.length; i++) {
            if (siblings[i] == comp) {
                index = i;
            }
        }
        parent.remove(comp);
        Card card = new Card();
        card.setBorder(new EmptyBorder(6, 4, 6, 4));
        card.add(comp, BorderLayout.CENTER);
        if (comp instanceof JPanel && ((JPanel) comp).getLayout() instanceof java.awt.FlowLayout
                && !(((JPanel) comp).getLayout() instanceof WrapLayout)) {
            java.awt.FlowLayout old = (java.awt.FlowLayout) ((JPanel) comp).getLayout();
            // a long row of filters moves to a second line instead of being cut off
            ((JPanel) comp).setLayout(new WrapLayout(old.getAlignment(), 6, old.getVgap()));
        }
        if (comp instanceof JComponent) {
            ((JComponent) comp).setOpaque(false);
        }
        parent.add(card, constraints, index);
        return card;
    }

    /** A FlowLayout that moves components to the next line when the row is full. */
    private static final class WrapLayout extends java.awt.FlowLayout {
        private static final long serialVersionUID = 1L;

        WrapLayout(int align, int hgap, int vgap) {
            super(align, hgap, vgap);
        }

        @Override
        public Dimension preferredLayoutSize(Container target) {
            return size(target, true);
        }

        @Override
        public Dimension minimumLayoutSize(Container target) {
            Dimension d = size(target, false);
            d.width -= getHgap() + 1;
            return d;
        }

        private Dimension size(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                Container scope = target;
                while (scope.getSize().width == 0 && scope.getParent() != null) {
                    scope = scope.getParent();
                }
                int targetWidth = scope.getSize().width;
                if (targetWidth == 0) {
                    targetWidth = Integer.MAX_VALUE;
                }
                Insets insets = target.getInsets();
                int maxWidth = targetWidth - (insets.left + insets.right + getHgap() * 2) - 24;
                Dimension dim = new Dimension(0, 0);
                int rowWidth = 0;
                int rowHeight = 0;
                for (Component m : target.getComponents()) {
                    if (!m.isVisible()) {
                        continue;
                    }
                    Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                    if (rowWidth + d.width > maxWidth && rowWidth > 0) {
                        dim.width = Math.max(dim.width, rowWidth);
                        dim.height += rowHeight + getVgap();
                        rowWidth = 0;
                        rowHeight = 0;
                    }
                    if (rowWidth != 0) {
                        rowWidth += getHgap();
                    }
                    rowWidth += d.width;
                    rowHeight = Math.max(rowHeight, d.height);
                }
                dim.width = Math.max(dim.width, rowWidth);
                dim.height += rowHeight;
                dim.width += insets.left + insets.right + getHgap() * 2;
                dim.height += insets.top + insets.bottom + getVgap() * 2;
                return dim;
            }
        }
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
