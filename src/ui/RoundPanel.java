package ui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/**
 * A panel with soft rounded corners and no lines around it.
 * Used for the white sections ("cards"), the page switcher and the message bar.
 */
public class RoundPanel extends JPanel {
    private Color fill;   // null = paint nothing (see-through)

    public RoundPanel(LayoutManager layout, Color fill) {
        super(layout);
        this.fill = fill;
        setOpaque(false);   // we paint our own rounded background, not a square one
    }

    public void setFill(Color fill) {
        this.fill = fill;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (fill != null) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), Style.ROUND, Style.ROUND);
            g2.dispose();
        }
        super.paintComponent(g);
    }
}
