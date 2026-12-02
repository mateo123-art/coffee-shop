package ui;

import data.DataStore;
import java.awt.BorderLayout;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import model.CoffeeShop;

/**
 * Starts the app: loads the shop from the data/ folder and shows a window
 * with three tabs (Customer, Staff, Menu).
 *
 * Run:  ./run.sh
 */
public class CoffeeShopApp {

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

        CustomerPanel customerPanel = new CustomerPanel(shop, store);
        StaffPanel staffPanel = new StaffPanel(shop, store);
        MenuPanel menuPanel = new MenuPanel(shop, store);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Customer", customerPanel);
        tabs.addTab("Staff", staffPanel);
        tabs.addTab("Menu", menuPanel);

        // When a tab is opened, show the newest data (for example, a drink staff just turned off).
        tabs.addChangeListener(e -> {
            customerPanel.refresh();
            staffPanel.refresh();
            menuPanel.refresh();
        });

        JFrame frame = new JFrame("Coffee Shop Order System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(tabs, BorderLayout.CENTER);
        frame.setSize(1200, 820);
        frame.setLocationRelativeTo(null);   // center on the screen
        frame.setVisible(true);
    }
}
