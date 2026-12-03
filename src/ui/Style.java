package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * The soft, Calculator-like look of the app in one place: colors, font, rounded cards,
 * tables with no lines, and the window. Only static methods, like Money.
 */
public class Style {
    public static final Color BACKGROUND = new Color(240, 240, 243);   // soft gray window
    public static final Color CARD = Color.WHITE;                      // the rounded sections
    public static final Color BUTTON = new Color(229, 229, 234);       // normal pill buttons
    public static final Color FIELD = new Color(240, 240, 243);        // text boxes
    public static final Color TEXT = new Color(38, 38, 42);
    public static final Color MUTED = new Color(134, 134, 142);        // gray hint text
    public static final Color ACCENT = new Color(196, 128, 78);        // warm caramel, like a latte
    public static final Color SELECTED = new Color(250, 236, 224);     // soft caramel tint for a selected row
    public static final Color ERROR_TEXT = new Color(176, 40, 46);
    public static final Color ERROR_BACK = new Color(253, 232, 232);
    public static final Color OK_TEXT = new Color(30, 110, 60);
    public static final Color OK_BACK = new Color(228, 245, 234);

    public static final int ROUND = 20;   // how round the corners of a card are

    /** The Mac system font (San Francisco). On other systems Java falls back to its normal font. */
    public static final Font FONT = new Font(".AppleSystemUIFont", Font.PLAIN, 14);
    public static final Font BOLD = FONT.deriveFont(Font.BOLD);
    public static final Font BIG = FONT.deriveFont(Font.PLAIN, 24f);   // large and light, like Calculator's numbers

    /** Call once at the start of main, before any window is made. */
    public static void useMacLook() {
        System.setProperty("apple.awt.application.name", "Coffee Shop");
        System.setProperty("apple.awt.application.appearance", "NSAppearanceNameAqua");   // light mode
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());   // Aqua on a Mac
        } catch (Exception e) {
            // Keep Java's default look. The app still works.
        }

        // Use the system font for every kind of component ("Button.font", "Label.font", ...).
        ArrayList<Object> keys = new ArrayList<>(UIManager.getLookAndFeelDefaults().keySet());
        for (Object key : keys) {
            if (key.toString().endsWith(".font")) {
                UIManager.put(key, new FontUIResource(FONT));
            }
        }
        UIManager.put("Panel.background", new ColorUIResource(BACKGROUND));
        UIManager.put("Label.foreground", new ColorUIResource(TEXT));
    }

    /**
     * Makes the title bar part of the window, like Calculator: no separate gray strip
     * and no title text. The red/yellow/green buttons stay in the top-left corner.
     */
    public static void setUpWindow(JFrame frame) {
        frame.getRootPane().putClientProperty("apple.awt.fullWindowContent", true);
        frame.getRootPane().putClientProperty("apple.awt.transparentTitleBar", true);
        frame.getRootPane().putClientProperty("apple.awt.windowTitleVisible", false);
        frame.getContentPane().setBackground(BACKGROUND);
    }

    /** A white rounded section with a title. Put the content in CENTER. */
    public static JPanel card(String title) {
        return card(new JLabel(title));
    }

    /** Same, but the panel keeps the title label, so it can change the text later ("Edit: Latte"). */
    public static JPanel card(JLabel heading) {
        RoundPanel card = new RoundPanel(new BorderLayout(0, 12), CARD);
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        heading.setFont(BOLD.deriveFont(15f));
        card.add(heading, BorderLayout.NORTH);
        return card;
    }

    /** Puts content in a card under its title, at its natural height (extra space stays empty below). */
    public static void addToTop(JPanel card, JPanel content) {
        JPanel holder = new JPanel(new BorderLayout());
        holder.add(content, BorderLayout.NORTH);
        card.add(holder, BorderLayout.CENTER);
    }

    /** Small gray hint text. */
    public static JLabel hint(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        return label;
    }

    /** A soft table: tall rows, no lines, gray header text, and a caramel tint on the selected row. */
    public static JScrollPane table(JTable table) {
        table.setDefaultEditor(Object.class, null);   // read-only: buttons below the table do the changes
        table.setRowHeight(32);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(SELECTED);
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.setDefaultRenderer(Object.class, new PaddedCell(false));

        table.getTableHeader().setDefaultRenderer(new PaddedCell(true));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setBorder(BorderFactory.createEmptyBorder());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());   // no line around the table
        scroll.getViewport().setBackground(CARD);
        scroll.setPreferredSize(new Dimension(300, 150));
        return scroll;
    }

    /** A table cell with space on the left and right. Header cells have gray text on white. */
    private static class PaddedCell extends DefaultTableCellRenderer {
        private boolean header;

        PaddedCell(boolean header) {
            this.header = header;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, false, row, column);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            if (header) {
                setForeground(MUTED);
                setBackground(CARD);
                setPreferredSize(new Dimension(10, 30));
            }
            return this;
        }
    }

    /**
     * Makes plain panels, checkboxes and radio buttons see-through, so the white card
     * or soft gray window behind them shows (no gray squares inside white cards).
     * Called after a screen is built or rebuilt.
     */
    public static void seeThrough(Container container) {
        for (Component child : container.getComponents()) {
            if (child.getClass() == JPanel.class || child instanceof JCheckBox || child instanceof JRadioButton) {
                ((JComponent) child).setOpaque(false);
            }
            if (child instanceof Container) {
                seeThrough((Container) child);
            }
        }
    }

    /** A darker version of a color: shade(c, 0.9) is 10% darker. */
    public static Color shade(Color color, double factor) {
        return new Color((int) (color.getRed() * factor), (int) (color.getGreen() * factor),
                (int) (color.getBlue() * factor));
    }
}
