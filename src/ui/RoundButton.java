package ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;

/**
 * A soft pill-shaped button, like the buttons in the Mac Calculator.
 * We turn off the normal button background and paint a rounded shape ourselves.
 * Swing then paints the text on top.
 */
public class RoundButton extends JButton {
    private Color fill = Style.BUTTON;   // the pill's color; null = no pill (used by the page switcher)

    public RoundButton(String text) {
        super(text);
        setContentAreaFilled(false);   // do not paint the normal Mac button
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);      // so we know when the mouse is over it
        setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));   // space around the text
        setForeground(Style.TEXT);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /** The main button of a screen: warm accent color with white text. */
    public void setPrimary(boolean primary) {
        if (primary) {
            fill = Style.ACCENT;
            setForeground(Color.WHITE);
        } else {
            fill = Style.BUTTON;
            setForeground(Style.TEXT);
        }
        repaint();
    }

    /** Any pill color, or null for no pill. */
    public void setFill(Color fill) {
        this.fill = fill;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (fill != null) {
            Color color = fill;
            if (!isEnabled()) {
                color = new Color(fill.getRed(), fill.getGreen(), fill.getBlue(), 110);   // see-through when off
            } else if (getModel().isPressed()) {
                color = Style.shade(fill, 0.86);   // a bit darker while pressed
            } else if (getModel().isRollover()) {
                color = Style.shade(fill, 0.95);   // a little darker under the mouse
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);   // smooth edges
            g2.setColor(color);
            int h = getHeight();
            g2.fillRoundRect(0, 0, getWidth(), h, h, h);   // corners as round as the height = a pill
            g2.dispose();
        }
        super.paintComponent(g);   // the text
    }
}
