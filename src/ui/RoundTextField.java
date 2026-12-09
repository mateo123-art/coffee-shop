package ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import javax.swing.BorderFactory;
import javax.swing.JTextField;

/** A text box with a soft gray rounded background and no border line. */
public class RoundTextField extends JTextField {

    public RoundTextField(int columns) {
        super(columns);
        setUp();
    }

    public RoundTextField(String text, int columns) {
        super(text, columns);
        setUp();
    }

    private void setUp() {
        // Draw again when the cursor enters or leaves the box, to show or hide the blue ring.
        addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });
        setOpaque(false);   // we paint our own rounded background
        setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));   // space around the text, no line
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (isEnabled()) {
            g2.setColor(Style.FIELD);
        } else {
            // switched off: the same color, but half see-through
            g2.setColor(new Color(Style.FIELD.getRed(), Style.FIELD.getGreen(), Style.FIELD.getBlue(), 110));
        }
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        if (isFocusOwner()) {   // the box you are typing in
            g2.setColor(Style.ACCENT);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 11, 11);
        }
        g2.dispose();
        super.paintComponent(g);   // the text and the blinking cursor
    }
}
