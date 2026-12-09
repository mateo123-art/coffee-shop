package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.font.TextAttribute;
import java.util.ArrayList;
import java.util.HashMap;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JRootPane;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import model.Category;

/**
 * The soft, Calculator-like look of the app in one place: colors, font, rounded cards,
 * tables with no lines, and the window. Only static methods, like Money.
 */
public class Style {
    // The colors. They are not final, because setDark changes all of them.
    public static Color BACKGROUND;   // the window
    public static Color CARD;         // the rounded sections
    public static Color BUTTON;       // normal pill buttons
    public static Color FIELD;        // text boxes and drop-downs
    public static Color OUTLINE;      // the thin edge of an empty checkbox
    public static Color TRACK;        // the page switcher
    public static Color PICKED;       // the picked page in the switcher
    public static Color TEXT;
    public static Color MUTED;        // gray hint text
    public static Color ACCENT;       // Apple's blue
    public static Color SELECTED;     // marked text in a text box
    public static Color ERROR_TEXT;
    public static Color ERROR_BACK;
    public static Color OK_TEXT;
    public static Color OK_BACK;

    private static boolean dark = false;

    public static final int ROUND = 20;   // how round the corners of a card are

    /** The Mac system font (San Francisco). On other systems Java falls back to its normal font. */
    public static final Font FONT = systemFont(14, -0.035);
    public static final Font BOLD = FONT.deriveFont(Font.BOLD);
    public static final Font SMALL = systemFont(12, -0.03);
    public static final Font BIG = systemFont(24, -0.04);      // large and light, like Calculator's numbers
    public static final Font TITLE = systemFont(28, -0.045).deriveFont(Font.BOLD);

    /** Java sets this font too wide, so we move the letters closer together ("tracking"). */
    private static Font systemFont(int size, double tracking) {
        HashMap<TextAttribute, Object> settings = new HashMap<>();
        settings.put(TextAttribute.TRACKING, tracking);
        return new Font(".AppleSystemUIFont", Font.PLAIN, size).deriveFont(settings);
    }

    /** Call once at the start of main, before any window is made. */
    public static void useMacLook() {
        System.setProperty("apple.awt.application.name", "Coffee Shop");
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
        UIManager.put("OptionPane.messageFont", new FontUIResource(FONT));
        setDark(false);
    }

    /**
     * Picks the light or the dark colors. Only parts made after this call get the new colors,
     * so CoffeeShopApp builds its pages again when the user switches.
     */
    public static void setDark(boolean useDark) {
        dark = useDark;
        if (dark) {
            ACCENT = new Color(10, 132, 255);        // Apple's blue for dark mode
            BACKGROUND = new Color(28, 28, 30);      // the grays Apple uses in dark mode
            CARD = new Color(44, 44, 46);
            BUTTON = new Color(72, 72, 74);
            FIELD = new Color(58, 58, 60);
            OUTLINE = new Color(110, 110, 115);
            TRACK = new Color(44, 44, 46);
            PICKED = new Color(99, 99, 102);
            TEXT = new Color(245, 245, 247);
            MUTED = new Color(160, 160, 166);
            SELECTED = new Color(40, 86, 138);
            ERROR_TEXT = new Color(255, 150, 148);
            ERROR_BACK = new Color(74, 38, 40);
            OK_TEXT = new Color(140, 225, 165);
            OK_BACK = new Color(32, 62, 44);
        } else {
            ACCENT = new Color(0, 122, 255);         // Apple's blue for light mode
            BACKGROUND = new Color(242, 242, 247);
            CARD = Color.WHITE;
            BUTTON = new Color(229, 229, 234);
            FIELD = new Color(240, 240, 243);
            OUTLINE = new Color(196, 196, 202);
            TRACK = new Color(229, 229, 234);
            PICKED = Color.WHITE;
            TEXT = new Color(38, 38, 42);
            MUTED = new Color(134, 134, 142);
            SELECTED = new Color(179, 215, 255);
            ERROR_TEXT = new Color(176, 40, 46);
            ERROR_BACK = new Color(253, 232, 232);
            OK_TEXT = new Color(30, 110, 60);
            OK_BACK = new Color(228, 245, 234);
        }

        // The colors Swing gives to every new label, text box, list and dialog.
        String[] textKeys = {"Label.foreground", "CheckBox.foreground", "RadioButton.foreground",
            "TextField.foreground", "TextField.caretForeground", "TextArea.foreground",
            "OptionPane.messageForeground", "TextField.selectionForeground"};
        for (String key : textKeys) {
            UIManager.put(key, new ColorUIResource(TEXT));
        }
        UIManager.put("Panel.background", new ColorUIResource(BACKGROUND));
        UIManager.put("OptionPane.background", new ColorUIResource(BACKGROUND));
        UIManager.put("TextArea.background", new ColorUIResource(CARD));
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(ACCENT));
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(Color.WHITE));
        UIManager.put("PopupMenu.border", BorderFactory.createLineBorder(OUTLINE));
        String[] offKeys = {"Button.disabledText", "CheckBox.disabledText", "RadioButton.disabledText",
            "TextField.inactiveForeground"};
        for (String key : offKeys) {
            UIManager.put(key, new ColorUIResource(MUTED));
        }
        UIManager.put("TextField.selectionBackground", new ColorUIResource(SELECTED));
    }

    public static boolean isDark() {
        return dark;
    }

    /**
     * A small question or message window with our own buttons, so it is also dark in dark mode.
     * Returns the number of the clicked button (0 = first), or -1 if the window was closed.
     */
    public static int ask(Component parent, Object message, String title, String... buttonTexts) {
        JOptionPane pane = new JOptionPane(message, JOptionPane.PLAIN_MESSAGE);
        RoundButton[] buttons = new RoundButton[buttonTexts.length];
        for (int i = 0; i < buttons.length; i++) {
            buttons[i] = new RoundButton(buttonTexts[i]);
            int index = i;   // the button remembers its number
            buttons[i].addActionListener(e -> pane.setValue(index));   // this also closes the window
        }
        pane.setOptions(buttons);
        pane.setInitialValue(buttons[buttons.length - 1]);   // the last button is the safe one (Cancel, Close)
        JDialog dialog = pane.createDialog(parent, title);
        setUpTitleBar(dialog.getRootPane());
        pane.setBorder(BorderFactory.createEmptyBorder(40, 24, 18, 24));   // the top is under the see-through title bar
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);   // waits here until the window is closed
        dialog.dispose();
        if (pane.getValue() instanceof Integer) {
            return (Integer) pane.getValue();
        }
        return -1;
    }

    /** Makes the title bar see-through, so it has our light or dark background. */
    private static void setUpTitleBar(JRootPane root) {
        root.putClientProperty("apple.awt.fullWindowContent", true);
        root.putClientProperty("apple.awt.transparentTitleBar", true);
        root.putClientProperty("apple.awt.windowTitleVisible", false);
        if (dark) {
            root.putClientProperty("apple.awt.windowAppearance", "NSAppearanceNameDarkAqua");
        } else {
            root.putClientProperty("apple.awt.windowAppearance", "NSAppearanceNameAqua");
        }
    }

    /**
     * Makes the title bar part of the window, like Calculator: no separate gray strip
     * and no title text. The red/yellow/green buttons stay in the top-left corner.
     */
    public static void setUpWindow(JFrame frame) {
        setUpTitleBar(frame.getRootPane());
        frame.getContentPane().setBackground(BACKGROUND);
    }

    /** A rounded section with a title. Put the content in CENTER. */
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

    /** The top of a page: a large title on the left, and messages on the right. */
    public static JPanel pageHeader(String title, MessageBar message) {
        JLabel label = new JLabel(title);
        label.setFont(TITLE);
        JPanel header = new JPanel(new BorderLayout(20, 0));
        header.setPreferredSize(new Dimension(100, 40));
        header.add(label, BorderLayout.WEST);
        header.add(message, BorderLayout.EAST);
        return header;
    }

    /** An empty row: parts stand next to each other, starting exactly at the left edge. */
    public static JPanel row() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row.setBorder(BorderFactory.createEmptyBorder(0, -8, 0, 0));   // FlowLayout also adds its gap at the start; undo that
        return row;
    }

    /** Runs the action after every change in a text box, so the screen follows the typing. */
    public static void onTyping(JTextField field, Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                // only for styled text, not used here
            }
        });
    }

    /** A drop-down with "All types" and then every category. */
    public static JComboBox<String> typeBox() {
        JComboBox<String> box = new RoundComboBox<>();
        box.addItem("All types");
        for (Category category : Category.values()) {
            box.addItem(words(category));
        }
        return box;
    }

    /** The category picked in a typeBox. null = all types. */
    public static Category pickedType(JComboBox<String> box) {
        if (box.getSelectedIndex() <= 0) {
            return null;
        }
        return Category.values()[box.getSelectedIndex() - 1];   // - 1, because "All types" is first
    }

    /** Enum names for the screen: READY -> "Ready". */
    public static String words(Object enumValue) {
        String name = enumValue.toString().replace('_', ' ');
        return name.charAt(0) + name.substring(1).toLowerCase();
    }

    /**
     * Makes plain panels, checkboxes and radio buttons see-through, so the card
     * or window behind them shows (no gray squares inside cards).
     * Also gives checkboxes and radio buttons our own soft icons.
     * Called after a screen is built or rebuilt.
     */
    public static void seeThrough(Container container) {
        for (Component child : container.getComponents()) {
            if (child.getClass() == JPanel.class || child instanceof JCheckBox || child instanceof JRadioButton) {
                ((JComponent) child).setOpaque(false);
            }
            if (child instanceof JCheckBox) {
                softenTick((JCheckBox) child, false);
            } else if (child instanceof JRadioButton) {
                softenTick((JRadioButton) child, true);
            }
            if (child instanceof Container) {
                seeThrough((Container) child);
            }
        }
    }

    /** Our own box or circle, lined up with the left edge. */
    private static void softenTick(AbstractButton button, boolean circle) {
        if (!(button.getIcon() instanceof TickIcon)) {   // only once per button
            button.setIcon(new TickIcon(button, circle));
            button.setIconTextGap(8);
            button.setFocusPainted(false);
            button.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 8));
        }
    }

    /** A darker version of a color: shade(c, 0.9) is 10% darker. */
    public static Color shade(Color color, double factor) {
        return new Color((int) (color.getRed() * factor), (int) (color.getGreen() * factor),
                (int) (color.getBlue() * factor));
    }
}
