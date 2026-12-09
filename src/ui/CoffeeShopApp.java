package ui;

import data.DataStore;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.Icon;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import model.CoffeeShop;

/**
 * Starts the app: loads the shop from the data/ folder and shows one window.
 * At the top is a soft pill switcher (Customer | Staff | Menu), like a Mac segmented control.
 * Below it, a CardLayout shows one page at a time.
 *
 * Run:  ./run.sh
 */
public class CoffeeShopApp {
    private static final String[] PAGE_NAMES = {"Customer", "Staff", "Menu"};

    private JFrame frame = new JFrame("Coffee Shop");
    private CoffeeShop shop;
    private DataStore store;
    private int currentPage = 0;
    private JPanel pages;   // shows one page at a time
    private RoundButton[] pageButtons = new RoundButton[3];
    private CustomerPanel customerPanel;
    private StaffPanel staffPanel;
    private MenuPanel menuPanel;

    public static void main(String[] args) {
        // Swing parts must be made and used on Swing's own thread. invokeLater runs start() there.
        SwingUtilities.invokeLater(() -> start());
    }

    private static void start() {
        Style.useMacLook();   // Aqua, the Mac system font, soft colors. Must run before any window is made.

        DataStore store = new DataStore("data");
        CoffeeShop shop;
        try {
            shop = store.load();   // no save files yet -> sample menu, no orders (D4)
        } catch (RuntimeException e) {
            // Do not start with an empty shop: the first save would overwrite the broken files.
            JOptionPane.showMessageDialog(null, "Could not read the save files in data/.\n" + e.getMessage());
            System.exit(1);
            return;
        }

        CoffeeShopApp app = new CoffeeShopApp(shop, store);
        app.getFrame().setVisible(true);
    }

    public CoffeeShopApp(CoffeeShop shop, DataStore store) {
        this.shop = shop;
        this.store = store;
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 860);
        frame.setMinimumSize(new Dimension(1180, 800));
        frame.setLocationRelativeTo(null);   // center on the screen

        Style.setDark(store.loadDarkMode());   // the same look as last time
        buildWindow();
    }

    /** Builds everything inside the window. Runs again when the user switches light / dark. */
    private void buildWindow() {
        frame.getContentPane().removeAll();
        pages = new JPanel(new CardLayout());
        customerPanel = new CustomerPanel(shop, store);
        staffPanel = new StaffPanel(shop, store);
        menuPanel = new MenuPanel(shop, store);
        pages.add(customerPanel, PAGE_NAMES[0]);
        pages.add(staffPanel, PAGE_NAMES[1]);
        pages.add(menuPanel, PAGE_NAMES[2]);
        pages.setOpaque(false);

        // The pill switcher: a gray rounded track with three buttons. The picked one is a lighter pill.
        RoundPanel switcher = new RoundPanel(new FlowLayout(FlowLayout.CENTER, 2, 3), Style.TRACK);
        switcher.setBorder(BorderFactory.createEmptyBorder(0, 3, 0, 3));
        for (int i = 0; i < 3; i++) {
            pageButtons[i] = new RoundButton(PAGE_NAMES[i]);
            pageButtons[i].setBorder(BorderFactory.createEmptyBorder(5, 22, 5, 22));
            switcher.add(pageButtons[i]);
            int index = i;   // the button below remembers which page it opens
            pageButtons[i].addActionListener(e -> showPage(index));
        }

        // The top bar sits where the title bar was (the window's title bar is see-through).
        JPanel middle = new JPanel(new FlowLayout(FlowLayout.CENTER));
        middle.setOpaque(false);
        middle.add(switcher);

        RoundButton themeButton = new RoundButton("");
        themeButton.setIcon(new ThemeIcon());
        themeButton.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));   // equal on all sides = a circle
        themeButton.setToolTipText("Dark mode");
        if (Style.isDark()) {
            themeButton.setToolTipText("Light mode");
        }
        themeButton.addActionListener(e -> switchTheme());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.setOpaque(false);
        right.add(themeButton);
        right.setPreferredSize(new Dimension(170, 44));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setBorder(BorderFactory.createEmptyBorder(8, 15, 0, 15));
        top.add(Box.createHorizontalStrut(170), BorderLayout.WEST);   // as wide as the right side, so the pill is centered
        top.add(middle, BorderLayout.CENTER);
        top.add(right, BorderLayout.EAST);

        Style.setUpWindow(frame);
        frame.add(top, BorderLayout.NORTH);
        frame.add(pages, BorderLayout.CENTER);
        showPage(currentPage);
        frame.revalidate();
        frame.repaint();
    }

    /** Light to dark or back: change the colors, build the pages again, and remember the choice. */
    private void switchTheme() {
        Style.setDark(!Style.isDark());
        buildWindow();
        try {
            store.saveDarkMode(Style.isDark());
        } catch (RuntimeException e) {
            Style.ask(frame, e.getMessage(), "Coffee Shop", "OK");
        }
    }

    /** Shows one page, marks its button, and refreshes the data (another page may have changed it). */
    public void showPage(int index) {
        currentPage = index;
        ((CardLayout) pages.getLayout()).show(pages, PAGE_NAMES[index]);
        for (int i = 0; i < 3; i++) {
            if (i == index) {
                pageButtons[i].setFill(Style.PICKED);      // the picked page: a lighter pill
                pageButtons[i].setForeground(Style.TEXT);
            } else {
                pageButtons[i].setFill(null);              // the others: just gray text
                pageButtons[i].setForeground(Style.MUTED);
            }
        }
        customerPanel.clearMessage();
        staffPanel.clearMessage();
        menuPanel.clearMessage();
        customerPanel.refresh();
        staffPanel.refresh();
        menuPanel.refresh();
    }

    public JFrame getFrame() {
        return frame;
    }

    /** A moon in light mode (click for dark), a sun in dark mode (click for light). */
    private static class ThemeIcon implements Icon {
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
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.translate(x, y);
            g2.setColor(Style.TEXT);
            if (Style.isDark()) {
                g2.fillOval(5, 5, 8, 8);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int i = 0; i < 8; i++) {          // 8 rays, each turned 45 degrees further
                    g2.drawLine(9, 1, 9, 2);
                    g2.rotate(Math.PI / 4, 9, 9);
                }
            } else {
                Area moon = new Area(new Ellipse2D.Double(2, 2, 14, 14));
                moon.subtract(new Area(new Ellipse2D.Double(7, 0, 12, 12)));   // a circle with a bite = a moon
                g2.fill(moon);
            }
            g2.dispose();
        }
    }
}
