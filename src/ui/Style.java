package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;

/**
 * The look of the app in one place: Mac look and feel, the Mac system font,
 * soft colors, "cards" for each section, tables, and the message bar.
 * Only static methods, like Money.
 */
public class Style {
    public static final Color BACKGROUND = new Color(246, 246, 248);   // soft light gray, like macOS windows
    public static final Color LINE = new Color(222, 222, 228);         // thin card and table lines
    public static final Color MUTED = new Color(110, 110, 118);        // gray hint text
    public static final Color SELECTED = new Color(214, 232, 255);     // soft blue for a selected row
    public static final Color ERROR_TEXT = new Color(170, 20, 30);
    public static final Color ERROR_BACK = new Color(253, 235, 236);
    public static final Color OK_TEXT = new Color(25, 105, 50);
    public static final Color OK_BACK = new Color(232, 246, 236);

    /** The Mac system font (San Francisco). On other systems Java falls back to its normal font. */
    public static final Font FONT = new Font(".AppleSystemUIFont", Font.PLAIN, 13);
    public static final Font BOLD = FONT.deriveFont(Font.BOLD);
    public static final Font BIG = FONT.deriveFont(Font.BOLD, 16f);

    /** Call once at the start of main, before any window is made. */
    public static void useMacLook() {
        System.setProperty("apple.awt.application.name", "Coffee Shop");
        System.setProperty("apple.awt.application.appearance", "NSAppearanceNameAqua");   // light mode, to match our colors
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
    }

    /** A section with a bold title and a thin rounded line around it. Put the content in CENTER. */
    public static JPanel card(String title) {
        return card(new JLabel(title));
    }

    /** Same, but the panel keeps the title label, so it can change the text later ("Edit: Latte"). */
    public static JPanel card(JLabel heading) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE, 1, true),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        heading.setFont(BOLD);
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

    /** Taller rows, light lines, a soft selection color, and a read-only table. */
    public static JScrollPane table(JTable table) {
        table.setDefaultEditor(Object.class, null);   // read-only: buttons below the table do the changes
        table.setRowHeight(26);
        table.setShowVerticalLines(false);
        table.setGridColor(LINE);
        table.setSelectionBackground(SELECTED);
        table.setSelectionForeground(Color.BLACK);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(BOLD);
        table.getTableHeader().setReorderingAllowed(false);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(LINE));
        scroll.setPreferredSize(new Dimension(300, 150));
        return scroll;
    }

    /** The message bar at the top of a tab. Empty at first. */
    public static JLabel messageBar() {
        JLabel bar = new JLabel(" ");
        bar.setOpaque(true);
        bar.setBackground(BACKGROUND);
        bar.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        return bar;
    }

    public static void showError(JLabel bar, String text) {
        bar.setText(text);
        bar.setForeground(ERROR_TEXT);
        bar.setBackground(ERROR_BACK);
    }

    public static void showSuccess(JLabel bar, String text) {
        bar.setText(text);
        bar.setForeground(OK_TEXT);
        bar.setBackground(OK_BACK);
    }
}
