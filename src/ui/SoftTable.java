package ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * A read-only table like in Mac apps: tall rows, no lines, a rounded blue selected row,
 * and a gray text in the middle while it is empty.
 */
public class SoftTable extends JTable {
    private String emptyText;

    public SoftTable(DefaultTableModel model, String emptyText) {
        super(model);
        this.emptyText = emptyText;
        setDefaultEditor(Object.class, null);   // read-only: buttons below the table do the changes
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setRowHeight(34);
        setShowGrid(false);
        setIntercellSpacing(new Dimension(0, 0));
        setBackground(Style.CARD);
        setForeground(Style.TEXT);
        setFillsViewportHeight(true);
        setDefaultRenderer(Object.class, new Cell(false));
        getTableHeader().setDefaultRenderer(new Cell(true));
        getTableHeader().setReorderingAllowed(false);
        getTableHeader().setBackground(Style.CARD);
        getTableHeader().setBorder(BorderFactory.createEmptyBorder());
    }

    /** The table in a scroll area without a border, with thin scroll bars. */
    public JScrollPane inScrollPane() {
        JScrollPane scroll = new JScrollPane(this);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setBackground(Style.CARD);
        scroll.getViewport().setBackground(Style.CARD);
        scroll.setPreferredSize(new Dimension(300, 130));
        useThinScrollBar(scroll);
        return scroll;
    }

    /** Also used by the list of a RoundComboBox. */
    public static void useThinScrollBar(JScrollPane scroll) {
        scroll.getVerticalScrollBar().setUI(new ThinScrollBar());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, 10));
        scroll.getVerticalScrollBar().setUnitIncrement(12);
    }

    /** How wide the columns are compared to each other, from left to right. */
    public void setColumnWidths(int... widths) {
        for (int i = 0; i < widths.length; i++) {
            getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    /** Selects a row and scrolls to it. */
    public void showRow(int row) {
        setRowSelectionInterval(row, row);
        scrollRectToVisible(getCellRect(row, 0, true));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getRowCount() == 0) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(Style.FONT);
            g2.setColor(Style.MUTED);
            int textWidth = g2.getFontMetrics().stringWidth(emptyText);
            g2.drawString(emptyText, (getWidth() - textWidth) / 2, getHeight() / 2);
            g2.dispose();
        }
    }

    /** One cell. The cells of a selected row together paint one rounded blue bar. */
    private static class Cell extends DefaultTableCellRenderer {
        private boolean header;
        private boolean selected;
        private boolean first;
        private boolean last;

        Cell(boolean header) {
            this.header = header;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            selected = isSelected && !header;
            first = column == 0;
            last = column == table.getColumnCount() - 1;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            if (header) {
                setFont(Style.SMALL);
                setForeground(Style.MUTED);
                setPreferredSize(new Dimension(10, 28));
            } else if (selected) {
                setForeground(Color.WHITE);
            } else {
                setForeground(Style.TEXT);
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (header) {
                g.setColor(Style.CARD);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
            if (selected) {
                // Only the outer ends of the row are round. Inner ends are drawn past the cell, so they are cut off.
                int left = 0;
                int right = getWidth();
                if (!first) {
                    left = -20;
                }
                if (!last) {
                    right = getWidth() + 20;
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Style.ACCENT);
                g2.fillRoundRect(left, 1, right - left, getHeight() - 2, 14, 14);
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    /** A thin rounded scroll bar with no arrows, like on a Mac. */
    private static class ThinScrollBar extends BasicScrollBarUI {
        @Override
        protected Dimension getMinimumThumbSize() {
            return new Dimension(10, 40);   // easy to grab, also in a very long list
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle area) {
            g.setColor(Style.CARD);
            g.fillRect(area.x, area.y, area.width, area.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle area) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Style.OUTLINE);
            g2.fillRoundRect(area.x + 2, area.y + 2, 6, area.height - 4, 6, 6);
            g2.dispose();
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return noButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return noButton();
        }

        private JButton noButton() {
            JButton button = new JButton();
            button.setPreferredSize(new Dimension(0, 0));
            return button;
        }
    }
}
