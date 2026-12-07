package sdams.ui.facility;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Colours and small helpers so the facility screens match the SDAMS UI
 * (navy sidebar, teal accent, white cards on a light page).
 * Lives in the facility package, so no shared class is changed.
 */
public final class FacilityTheme {

    public static final Color NAVY = new Color(0x1D2A4A);
    public static final Color TEAL = new Color(0x0FA5A4);
    public static final Color PAGE = new Color(0xF5F6FA);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(0xE1E8F0);
    public static final Color MUTED = new Color(0x6B7385);
    public static final Color RED = new Color(0xCE5041);
    public static final Color LOW_ROW = new Color(0xFDECEA);
    public static final Color SELECTION = new Color(0xD9F2F2);

    private static final String FONT = "Segoe UI";

    private FacilityTheme() { }

    // ---------------------------------------------------------------- page

    /** Gives a panel the page background, padding and the title block at the top. */
    public static void stylePage(JPanel page, String title, String subtitle) {
        page.setLayout(new BorderLayout(0, 16));
        page.setBackground(PAGE);
        page.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new java.awt.Font(FONT, java.awt.Font.BOLD, 24));
        titleLabel.setForeground(NAVY);
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(new java.awt.Font(FONT, java.awt.Font.PLAIN, 13));
        subtitleLabel.setForeground(MUTED);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new javax.swing.BoxLayout(header, javax.swing.BoxLayout.Y_AXIS));
        header.add(titleLabel);
        header.add(javax.swing.Box.createVerticalStrut(2));
        header.add(subtitleLabel);
        page.add(header, BorderLayout.NORTH);
    }

    /** White rounded-look card with a thin border. */
    public static JPanel card() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        return card;
    }

    /** Small statistic tile with a coloured left edge, like the dashboard cards. */
    public static JPanel statTile(String caption, JLabel valueLabel, Color accent) {
        JPanel tile = new JPanel();
        tile.setLayout(new javax.swing.BoxLayout(tile, javax.swing.BoxLayout.Y_AXIS));
        tile.setBackground(CARD);
        tile.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER, 1),
                        BorderFactory.createMatteBorder(0, 4, 0, 0, accent)),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        JLabel captionLabel = new JLabel(caption);
        captionLabel.setFont(new java.awt.Font(FONT, java.awt.Font.PLAIN, 13));
        captionLabel.setForeground(MUTED);
        valueLabel.setFont(new java.awt.Font(FONT, java.awt.Font.BOLD, 26));
        valueLabel.setForeground(NAVY);

        tile.add(captionLabel);
        tile.add(javax.swing.Box.createVerticalStrut(4));
        tile.add(valueLabel);
        return tile;
    }

    // ------------------------------------------------------------- controls

    public static JTextField field(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(new java.awt.Font(FONT, java.awt.Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        return field;
    }

    public static void styleCombo(JComboBox<?> combo) {
        combo.setFont(new java.awt.Font(FONT, java.awt.Font.PLAIN, 13));
        combo.setBackground(Color.WHITE);
        combo.setPreferredSize(new Dimension(Math.max(120, combo.getPreferredSize().width), 32));
    }

    public static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new java.awt.Font(FONT, java.awt.Font.BOLD, 12));
        label.setForeground(NAVY);
        return label;
    }

    /** Label above field, for the Add / Edit / Update dialogs. */
    public static JPanel form(String[] labels, JComponent[] fields) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < labels.length; i++) {
            c.gridy = i * 2;
            c.insets = new Insets(i == 0 ? 0 : 10, 0, 3, 0);
            panel.add(label(labels[i]), c);
            c.gridy = i * 2 + 1;
            c.insets = new Insets(0, 0, 0, 0);
            panel.add(fields[i], c);
        }
        panel.setPreferredSize(new Dimension(320, panel.getPreferredSize().height));
        return panel;
    }

    // --------------------------------------------------------------- buttons

    public enum Kind { PRIMARY, DARK, OUTLINE, DANGER }

    public static JButton button(String text, Kind kind) {
        return new ThemedButton(text, kind);
    }

    private static class ThemedButton extends JButton {
        private final Kind kind;
        private boolean hover;

        ThemedButton(String text, Kind kind) {
            super(text);
            this.kind = kind;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFont(new java.awt.Font(FONT, java.awt.Font.BOLD, 13));
            setMargin(new Insets(8, 18, 8, 18));
            setForeground(kind == Kind.OUTLINE ? NAVY : kind == Kind.DANGER ? RED : Color.WHITE);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override
                public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width + 12, Math.max(d.height, 34));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth() - 1;
            int h = getHeight() - 1;
            switch (kind) {
                case PRIMARY:
                    g2.setColor(hover ? TEAL.darker() : TEAL);
                    g2.fillRoundRect(0, 0, w, h, 8, 8);
                    break;
                case DARK:
                    g2.setColor(hover ? NAVY.brighter() : NAVY);
                    g2.fillRoundRect(0, 0, w, h, 8, 8);
                    break;
                case DANGER:
                    g2.setColor(hover ? LOW_ROW : Color.WHITE);
                    g2.fillRoundRect(0, 0, w, h, 8, 8);
                    g2.setColor(RED);
                    g2.drawRoundRect(0, 0, w, h, 8, 8);
                    break;
                default:
                    g2.setColor(hover ? PAGE : Color.WHITE);
                    g2.fillRoundRect(0, 0, w, h, 8, 8);
                    g2.setColor(NAVY);
                    g2.drawRoundRect(0, 0, w, h, 8, 8);
                    break;
            }
            g2.dispose();
            super.paintComponent(g);   // draws the text on top
        }
    }

    // ----------------------------------------------------------------- table

    public static JScrollPane styleTable(JTable table) {
        table.setFont(new java.awt.Font(FONT, java.awt.Font.PLAIN, 13));
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDER);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setBackground(Color.WHITE);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 34));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(t, value, false, false, row, column);
                setBackground(Color.WHITE);
                setForeground(MUTED);
                setFont(new java.awt.Font(FONT, java.awt.Font.BOLD, 12));
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    /** Lets a renderer ask the screen to tint a whole row (low stock). */
    public interface RowTint {
        Color tint(int row);
    }

    /** Table cell renderer: padding, row tint, and optional coloured "badge" text. */
    public static class CellRenderer extends DefaultTableCellRenderer {
        private final boolean badge;
        private final RowTint tint;
        private Color pillColor;
        private Color rowColor = Color.WHITE;

        public CellRenderer(boolean badge, RowTint tint) {
            this.badge = badge;
            this.tint = tint;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(t, value, false, false, row, column);
            Color tinted = (tint == null) ? null : tint.tint(row);
            rowColor = isSelected ? SELECTION : (tinted != null ? tinted : Color.WHITE);
            setBackground(rowColor);
            setForeground(NAVY);
            pillColor = null;

            if (badge && value != null) {
                String key = value.toString();
                Color[] colours = badgeColours(key);
                setText(key.replace('_', ' '));
                if (colours != null) {
                    pillColor = colours[0];
                    setForeground(colours[1]);
                    setFont(getFont().deriveFont(java.awt.Font.BOLD, 11.5f));
                }
            }
            Border pad = (pillColor == null)
                    ? BorderFactory.createEmptyBorder(0, 12, 0, 12)
                    : BorderFactory.createEmptyBorder(0, 16, 0, 12);
            setBorder(pad);
            setOpaque(pillColor == null);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (pillColor != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(rowColor);
                g2.fillRect(0, 0, getWidth(), getHeight() - 1);   // keep the row divider line
                FontMetrics fm = g2.getFontMetrics(getFont());
                int textWidth = fm.stringWidth(getText());
                int pillHeight = 22;
                g2.setColor(pillColor);
                g2.fillRoundRect(6, (getHeight() - pillHeight) / 2, textWidth + 20, pillHeight, 22, 22);
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    /** {background, text} for a status / priority word, or null for no badge. */
    public static Color[] badgeColours(String word) {
        switch (word) {
            case "CRITICAL":  return new Color[] { new Color(0xFBE3E0), new Color(0xB3382A) };
            case "HIGH":      return new Color[] { new Color(0xFDEBD3), new Color(0xB36A0A) };
            case "MEDIUM":    return new Color[] { new Color(0xFFF3C4), new Color(0x8A6D00) };
            case "LOW":
            case "RESOLVED":
            case "ACTIVE":
            case "OK":        return new Color[] { new Color(0xDDF3E6), new Color(0x1F7A45) };
            case "OPEN":      return new Color[] { new Color(0xE3E7F2), NAVY };
            case "IN_PROGRESS": return new Color[] { new Color(0xD9F2F2), new Color(0x0B7F7E) };
            case "INACTIVE":  return new Color[] { new Color(0xECEEF2), MUTED };
            case "LOW_STOCK": return new Color[] { new Color(0xF6C4BD), new Color(0x9E2A1D) };
            default:          return null;
        }
    }
}
