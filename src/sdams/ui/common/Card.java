package sdams.ui.common;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * A white rounded panel with a thin border: the building block of every screen.
 * It has a normal no-argument constructor, so WindowBuilder can use it.
 *
 *     Card card = new Card();
 *     card.setLayout(new BorderLayout());
 *     card.setBorder(new EmptyBorder(12, 16, 12, 16));   // inner padding
 *     card.setStripe(Theme.ACCENT);                      // optional coloured bar on the left
 *     card.setFill(Theme.NAVY);                          // optional solid colour instead of white
 */
public class Card extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int ARC = 14;

    private Color fill = Theme.SURFACE;
    private Color stripe = null;

    public Card() {
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(16, 18, 16, 18));
    }

    public Color getFill() {
        return fill;
    }

    public void setFill(Color color) {
        this.fill = color;
        repaint();
    }

    public Color getStripe() {
        return stripe;
    }

    public void setStripe(Color color) {
        this.stripe = color;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, w - 1, h - 1, ARC, ARC);
        if (stripe != null) {
            g2.setClip(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, ARC, ARC));
            g2.setColor(stripe);
            g2.fillRect(0, 0, 6, h);
            g2.setClip(null);
        }
        g2.setColor(Theme.SURFACE.equals(fill) ? Theme.BORDER : fill);
        g2.drawRoundRect(0, 0, w - 1, h - 1, ARC, ARC);
        g2.dispose();
    }
}
