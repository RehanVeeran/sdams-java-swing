package sdams.ui.common;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;

import javax.swing.JToggleButton;
import javax.swing.border.EmptyBorder;

/**
 * A rounded toggle button. Put several in a ButtonGroup to get a filter bar
 * or a "Monthly | Yearly" switch. The selected one is solid teal.
 */
public class Pill extends JToggleButton {

    private static final long serialVersionUID = 1L;

    public Pill() {
        this("Pill");
    }

    public Pill(String text) {
        super(text);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setFont(Theme.BODY_BOLD);
        setBorder(new EmptyBorder(8, 18, 8, 18));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        Insets in = getInsets();
        return new Dimension(fm.stringWidth(getText()) + in.left + in.right,
                fm.getHeight() + in.top + in.bottom);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        if (isSelected()) {
            g2.setColor(Theme.ACCENT);
            g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);
        } else {
            g2.setColor(getModel().isRollover() ? Theme.BACKGROUND : Theme.SURFACE);
            g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);
            g2.setColor(Theme.BORDER);
            g2.drawRoundRect(0, 0, w - 1, h - 1, h, h);
        }
        g2.setFont(getFont());
        g2.setColor(isSelected() ? Color.WHITE : Theme.TEXT);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(getText(), (w - fm.stringWidth(getText())) / 2,
                (h - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
