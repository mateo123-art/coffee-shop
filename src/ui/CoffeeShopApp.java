package ui;

import data.DataStore;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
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
    private JPanel pages = new JPanel(new CardLayout());   // shows one page at a time
    private RoundButton[] pageButtons = new RoundButton[3];
    private CustomerPanel customerPanel;
    private StaffPanel staffPanel;
    private MenuPanel menuPanel;

    public static void main(String[] args) {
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
        customerPanel = new CustomerPanel(shop, store);
        staffPanel = new StaffPanel(shop, store);
        menuPanel = new MenuPanel(shop, store);
        pages.add(customerPanel, PAGE_NAMES[0]);
        pages.add(staffPanel, PAGE_NAMES[1]);
        pages.add(menuPanel, PAGE_NAMES[2]);
        pages.setOpaque(false);

        // The pill switcher: a gray rounded track with three buttons. The picked one is white.
        RoundPanel switcher = new RoundPanel(new FlowLayout(FlowLayout.CENTER, 2, 3), Style.BUTTON);
        switcher.setBorder(BorderFactory.createEmptyBorder(0, 3, 0, 3));
        for (int i = 0; i < 3; i++) {
            pageButtons[i] = new RoundButton(PAGE_NAMES[i]);
            pageButtons[i].setBorder(BorderFactory.createEmptyBorder(5, 22, 5, 22));
            switcher.add(pageButtons[i]);
            int index = i;   // the button below remembers which page it opens
            pageButtons[i].addActionListener(e -> showPage(index));
        }

        // The top bar sits where the title bar was (the window's title bar is see-through).
        JPanel top = new JPanel(new FlowLayout(FlowLayout.CENTER));
        top.setOpaque(false);
        top.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        top.add(switcher);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Style.setUpWindow(frame);
        frame.add(top, BorderLayout.NORTH);
        frame.add(pages, BorderLayout.CENTER);
        frame.setSize(1200, 840);
        frame.setMinimumSize(new Dimension(1000, 700));
        frame.setLocationRelativeTo(null);   // center on the screen

        showPage(0);
    }

    /** Shows one page, marks its button, and refreshes the data (another page may have changed it). */
    public void showPage(int index) {
        ((CardLayout) pages.getLayout()).show(pages, PAGE_NAMES[index]);
        for (int i = 0; i < 3; i++) {
            if (i == index) {
                pageButtons[i].setFill(Style.CARD);        // the picked page: a white pill
                pageButtons[i].setForeground(Style.TEXT);
            } else {
                pageButtons[i].setFill(null);              // the others: just gray text
                pageButtons[i].setForeground(Style.MUTED);
            }
        }
        customerPanel.refresh();
        staffPanel.refresh();
        menuPanel.refresh();
    }

    public JFrame getFrame() {
        return frame;
    }
}
