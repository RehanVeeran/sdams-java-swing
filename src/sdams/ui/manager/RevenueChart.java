package sdams.ui.manager;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.function.IntConsumer;

import javax.swing.JPanel;

import sdams.ui.common.Theme;

/** Bar chart of revenue per month. Hover a bar for the amount, click it to open that month. */
public class RevenueChart extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final String[] MONTHS = {
        "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    };

    private double[] totals = new double[12];
    private int[] counts = new int[12];
    private int year = LocalDate.now().getYear();
    private int hover = -1;
    private IntConsumer onMonthClick;

    public RevenueChart() {
        setOpaque(false);
        setPreferredSize(new Dimension(600, 300));
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int slot = slotAt(e.getX(), e.getY());
                if (slot != hover) {
                    hover = slot;
                    setCursor(Cursor.getPredefinedCursor(
                            slot >= 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = -1;
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                int slot = slotAt(e.getX(), e.getY());
                if (slot >= 0 && onMonthClick != null) {
                    onMonthClick.accept(slot + 1);
                }
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    public void setData(int year, double[] totals, int[] counts) {
        this.year = year;
        this.totals = totals;
        this.counts = counts;
        this.hover = -1;
        repaint();
    }

    /** Called with 1..12 when the user clicks a month. */
    public void setOnMonthClick(IntConsumer listener) {
        this.onMonthClick = listener;
    }

    private Rectangle plot() {
        int left = 78;
        int top = 16;
        int right = 16;
        int bottom = 34;
        return new Rectangle(left, top, Math.max(1, getWidth() - left - right),
                Math.max(1, getHeight() - top - bottom));
    }

    private int slotAt(int x, int y) {
        Rectangle p = plot();
        if (x < p.x || x >= p.x + p.width || y < p.y || y > p.y + p.height) {
            return -1;
        }
        return (int) ((x - p.x) / (p.width / 12.0));
    }

    /** 2425 becomes 3000, so the grid lines land on round numbers. */
    private static double niceMax(double max) {
        if (max <= 0) {
            return 1000;
        }
        double step = Math.pow(10, Math.floor(Math.log10(max)));
        return Math.ceil(max / step) * step;
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Rectangle p = plot();
        double maxValue = 0;
        for (double t : totals) {
            maxValue = Math.max(maxValue, t);
        }
        double top = niceMax(maxValue);

        // grid lines and the amounts on the left
        g.setFont(Theme.SMALL);
        FontMetrics fm = g.getFontMetrics();
        for (int i = 0; i <= 4; i++) {
            double value = top * i / 4;
            int y = p.y + p.height - (int) (p.height * value / top);
            g.setColor(i == 0 ? Theme.BORDER.darker() : Theme.BORDER);
            g.setStroke(new BasicStroke(1f));
            g.drawLine(p.x, y, p.x + p.width, y);
            String label = "RM " + (int) value;
            g.setColor(Theme.TEXT_MUTED);
            g.drawString(label, p.x - 10 - fm.stringWidth(label), y + fm.getAscent() / 2 - 1);
        }

        // bars
        double slotWidth = p.width / 12.0;
        int barWidth = (int) (slotWidth * 0.55);
        LocalDate today = LocalDate.now();
        for (int i = 0; i < 12; i++) {
            boolean current = year == today.getYear() && i == today.getMonthValue() - 1;
            int barHeight = (int) (p.height * totals[i] / top);
            if (totals[i] > 0 && barHeight < 3) {
                barHeight = 3;
            }
            int x = p.x + (int) (i * slotWidth + (slotWidth - barWidth) / 2);
            int y = p.y + p.height - barHeight;
            Color color = current ? Theme.NAVY : Theme.ACCENT;
            if (i == hover) {
                color = current ? Theme.NAVY_HOVER : Theme.ACCENT_DARK;
            }
            g.setColor(color);
            g.fillRect(x, y, barWidth, barHeight);

            g.setFont(current ? Theme.SMALL.deriveFont(Font.BOLD) : Theme.SMALL);
            g.setColor(current ? Theme.TEXT : Theme.TEXT_MUTED);
            FontMetrics mfm = g.getFontMetrics();
            g.drawString(MONTHS[i], x + (barWidth - mfm.stringWidth(MONTHS[i])) / 2,
                    p.y + p.height + 22);
        }

        // tooltip
        if (hover >= 0) {
            String[] lines = {
                MONTHS[hover] + " " + year,
                String.format("RM %.2f", totals[hover]),
                counts[hover] + (counts[hover] == 1 ? " registration" : " registrations")
            };
            g.setFont(Theme.SMALL);
            FontMetrics tfm = g.getFontMetrics();
            int boxWidth = 0;
            for (String s : lines) {
                boxWidth = Math.max(boxWidth, tfm.stringWidth(s));
            }
            boxWidth += 20;
            int boxHeight = lines.length * 18 + 12;
            int barTop = p.y + p.height - (int) (p.height * totals[hover] / top);
            int bx = p.x + (int) (hover * slotWidth + slotWidth / 2) - boxWidth / 2;
            int by = barTop - boxHeight - 8;
            bx = Math.max(4, Math.min(bx, getWidth() - boxWidth - 4));
            by = Math.max(2, by);
            g.setColor(Theme.NAVY);
            g.fillRoundRect(bx, by, boxWidth, boxHeight, 8, 8);
            g.setColor(Color.WHITE);
            for (int i = 0; i < lines.length; i++) {
                g.setFont(i == 0 ? Theme.SMALL.deriveFont(Font.BOLD) : Theme.SMALL);
                g.drawString(lines[i], bx + 10, by + 20 + i * 18);
            }
        }
        g.dispose();
    }
}
