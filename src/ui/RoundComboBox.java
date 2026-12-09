package ui;

import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;

/**
 * A drop-down list with a soft rounded background, like RoundTextField.
 * (Java's own Mac drop-down is always white, also in dark mode.)
 * E is the type of the choices, the same as in ArrayList<E>.
 */
public class RoundComboBox<E> extends JComboBox<E> {

    public RoundComboBox() {
        setUp();
    }

    public RoundComboBox(E[] choices) {
        super(choices);
        setUp();
    }

    private void setUp() {
        setOpaque(false);
        setBackground(Style.FIELD);
        setForeground(Style.TEXT);
        setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        setUI(new SoftUI());
        setRenderer(new PaddedChoice());
        setMaximumRowCount(14);   // a longer list scrolls
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Style.FIELD);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        g2.dispose();
        super.paintComponent(g);   // the picked choice
    }

    /** One choice in the list, with some space around the text. */
    private static class PaddedChoice extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean selected, boolean focused) {
            Object shown = value;
            if (value instanceof Enum) {
                shown = Style.words(value);   // COFFEE -> "Coffee"
            }
            super.getListCellRendererComponent(list, shown, index, selected, false);
            setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
            return this;
        }
    }

    /** Swaps the Mac drop-down drawing for a plain one with a small arrow. */
    private static class SoftUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            return new ArrowButton();
        }

        @Override
        protected ComboPopup createPopup() {
            return new WideList(comboBox);
        }

        @Override
        public void paintCurrentValue(Graphics g, Rectangle bounds, boolean focused) {
            super.paintCurrentValue(g, bounds, false);   // same colors with and without focus
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean focused) {
            // nothing: RoundComboBox already painted the rounded background
        }

        @Override
        public Dimension getMinimumSize(JComponent c) {
            Dimension size = super.getMinimumSize(c);
            return new Dimension(size.width + 8, size.height);
        }
    }

    /** The open list. It is as wide as its longest choice, so long drink names are not cut off. */
    private static class WideList extends BasicComboPopup {
        WideList(JComboBox<Object> box) {
            super(box);
        }

        @Override
        protected JScrollPane createScroller() {
            JScrollPane scroll = super.createScroller();
            SoftTable.useThinScrollBar(scroll);
            return scroll;
        }

        @Override
        protected Rectangle computePopupBounds(int x, int y, int width, int height) {
            int wide = Math.max(width, list.getPreferredSize().width + 16);
            return super.computePopupBounds(x, y, wide, height);
        }
    }

    /** The small "v" arrow on the right. */
    private static class ArrowButton extends JButton {
        ArrowButton() {
            setBorder(BorderFactory.createEmptyBorder());
            setContentAreaFilled(false);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Style.MUTED);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int x = getWidth() / 2;
            int y = getHeight() / 2;
            g2.drawLine(x - 4, y - 2, x, y + 2);
            g2.drawLine(x, y + 2, x + 4, y - 2);
            g2.dispose();
        }
    }
}
