package ui;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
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
            g2.setColor(Style.BACKGROUND);
        }
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        g2.dispose();
        super.paintComponent(g);   // the text and the blinking cursor
    }
}
