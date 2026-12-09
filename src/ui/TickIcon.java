package ui;

import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Color;
import javax.swing.AbstractButton;
import javax.swing.Icon;

/**
 * Draws the box of a checkbox or the circle of a radio button, so both look right
 * in light and dark mode. (Java's own Mac checkboxes are always white.)
 */
public class TickIcon implements Icon {
    private AbstractButton button;   // whose box this is
    private boolean circle;          // true = radio button, false = checkbox

    /**
     * The icon keeps its button, because paintIcon cannot trust its Component:
     * when the button has keyboard focus, macOS calls paintIcon with null.
     */
    public TickIcon(AbstractButton button, boolean circle) {
        this.button = button;
        this.circle = circle;
    }

    @Override
    public int getIconWidth() {
        return 18;
    }

    @Override
    public int getIconHeight() {
        return 18;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        int round = 6;        // a soft square
        if (circle) {
            round = 16;       // as round as it is wide = a circle
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(x + 1, y + 1);   // from here on, (0, 0) is the corner of the box

        if (button.isSelected() && button.isEnabled()) {
            g2.setColor(Style.ACCENT);
        } else {
            g2.setColor(Style.FIELD);
        }
        g2.fillRoundRect(0, 0, 16, 16, round, round);

        if (!button.isSelected()) {
            g2.setColor(Style.OUTLINE);
            g2.drawRoundRect(0, 0, 15, 15, round, round);
        } else if (circle) {
            g2.setColor(Color.WHITE);
            g2.fillOval(5, 5, 6, 6);          // the dot
        } else {
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(4, 8, 7, 11);         // the tick: a short line down,
            g2.drawLine(7, 11, 12, 5);        // then a long line up
        }
        g2.dispose();
    }
}
