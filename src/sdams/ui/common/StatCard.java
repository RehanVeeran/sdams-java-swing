package sdams.ui.common;

import java.awt.BorderLayout;
import java.awt.Color;

import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;

/**
 * A number card: caption, big value and an optional small line.
 *
 *     StatCard card = new StatCard();
 *     card.setCaption("Total revenue");
 *     card.setValue("RM 2410.00");
 *     card.setSub("12% vs Oct", Theme.SUCCESS);
 */
public class StatCard extends Card {

    private static final long serialVersionUID = 1L;

    private final JLabel captionLabel = new JLabel("Caption");
    private final JLabel valueLabel = new JLabel("0");
    private final JLabel subLabel = new JLabel(" ");
    private boolean filled = false;

    public StatCard() {
        setLayout(new BorderLayout(0, 2));
        setBorder(new EmptyBorder(12, 22, 10, 14));
        setStripe(Theme.ACCENT);

        captionLabel.setFont(Theme.BODY);
        captionLabel.setForeground(Theme.TEXT_MUTED);
        valueLabel.setFont(Theme.BIG);
        valueLabel.setForeground(Theme.NAVY);
        subLabel.setFont(Theme.SMALL);
        subLabel.setForeground(Theme.TEXT_MUTED);

        add(captionLabel, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
        add(subLabel, BorderLayout.SOUTH);
    }

    public String getCaption() {
        return captionLabel.getText();
    }

    public void setCaption(String text) {
        captionLabel.setText(text);
    }

    public String getValue() {
        return valueLabel.getText();
    }

    public void setValue(String text) {
        valueLabel.setText(text);
    }

    public void setSub(String text) {
        subLabel.setText(text == null || text.isEmpty() ? " " : text);
        subLabel.setForeground(filled ? Theme.NAVY_TEXT : Theme.TEXT_MUTED);
    }

    public void setSub(String text, Color color) {
        setSub(text);
        subLabel.setForeground(color);
    }

    public void setValueColor(Color color) {
        valueLabel.setForeground(color);
    }

    public boolean isFilled() {
        return filled;
    }

    /** A solid navy card with white text (use for the one number that matters most). */
    public void setFilled(boolean value) {
        this.filled = value;
        setFill(value ? Theme.NAVY : Theme.SURFACE);
        captionLabel.setForeground(value ? Theme.NAVY_TEXT : Theme.TEXT_MUTED);
        valueLabel.setForeground(value ? Color.WHITE : Theme.NAVY);
        subLabel.setForeground(value ? Theme.NAVY_TEXT : Theme.TEXT_MUTED);
    }
}
