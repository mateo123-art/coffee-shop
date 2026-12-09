package data;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;
import model.*;

/**
 * Saves and loads the whole CoffeeShop as two text files (D1, D3, D4):
 *
 *   menu.txt    ITEM|Latte|COFFEE|true|400|450|500|SMALL,MEDIUM|Extra Shot,Oat Milk
 *               ADDON|Oat Milk|60
 *   orders.txt  NEXT|1004
 *               ORDER|1001|READY
 *               LINE|1001|Latte|COFFEE|MEDIUM|2|510|Oat Milk
 *
 * One record per line, fields separated by |, names inside one field separated by ,
 */
public class DataStore {
    private String folder;

    public DataStore(String folder) {
        this.folder = folder;
    }

    // ---------------- Save ----------------

    /** Writes menu.txt and orders.txt. The UI calls this after every change (D2). */
    public void save(CoffeeShop shop) {
        new File(folder).mkdirs();   // makes the folder if it is not there yet
        saveMenu(shop.getMenu());
        saveOrders(shop);
    }

    private void saveMenu(Menu menu) {
        PrintWriter out = openForWriting("menu.txt");
        for (MenuItem item : menu.getItems()) {
            ArrayList<String> sizesOn = new ArrayList<>();
            for (Size size : item.getSizes()) {
                sizesOn.add(size.name());
            }
            out.println("ITEM|" + item.getName() + "|" + item.getCategory().name() + "|" + item.isAvailable()
                    + "|" + item.getPrice(Size.SMALL) + "|" + item.getPrice(Size.MEDIUM) + "|" + item.getPrice(Size.LARGE)
                    + "|" + joinNames(sizesOn) + "|" + joinNames(item.getAllowedAddOns()));
        }
        for (AddOn addOn : menu.getAddOns()) {
            out.println("ADDON|" + addOn.getName() + "|" + addOn.getPrice());
        }
        out.close();
    }

    private void saveOrders(CoffeeShop shop) {
        PrintWriter out = openForWriting("orders.txt");
        out.println("NEXT|" + shop.getNextOrderNumber());
        for (Order order : shop.getOrders()) {
            writeOrder(out, order);
        }
        writeOrder(out, shop.getDraft());   // the draft is saved too, with status DRAFT
        out.close();
    }

    private void writeOrder(PrintWriter out, Order order) {
        out.println("ORDER|" + order.getNumber() + "|" + order.getStatus().name());
        for (OrderLine line : order.getLines()) {
            out.println("LINE|" + order.getNumber() + "|" + line.getItemName() + "|" + line.getCategory().name()
                    + "|" + line.getSize().name() + "|" + line.getQuantity() + "|" + line.getLockedUnitPrice()
                    + "|" + joinNames(line.getAddOnNames()));
        }
    }

    private PrintWriter openForWriting(String fileName) {
        try {
            return new PrintWriter(new File(folder, fileName), "UTF-8");   // UTF-8 keeps letters like è
        } catch (IOException e) {
            throw new IllegalStateException("Could not save " + fileName + ".");
        }
    }

    // ---------------- Load ----------------

    /** Reads both files. A missing file means a fresh start (D4). */
    public CoffeeShop load() {
        Menu menu = loadMenu();
        File ordersFile = new File(folder, "orders.txt");
        if (!ordersFile.exists()) {
            return new CoffeeShop(menu);   // no orders yet
        }

        int next = 1001;
        ArrayList<Order> orders = new ArrayList<>();
        Order draft = null;
        ArrayList<Order> all = new ArrayList<>();   // orders and the draft, so LINE can find its ORDER

        Scanner in = openForReading(ordersFile);
        while (in.hasNextLine()) {
            String text = in.nextLine();
            if (text.isEmpty()) {
                continue;
            }
            String[] f = text.split("\\|", -1);   // -1 keeps an empty last field (no add-ons)
            if (f[0].equals("NEXT")) {
                next = Integer.parseInt(f[1]);
            } else if (f[0].equals("ORDER")) {
                Order order = new Order(Integer.parseInt(f[1]), OrderStatus.valueOf(f[2]));
                all.add(order);
                if (order.getStatus() == OrderStatus.DRAFT) {
                    draft = order;
                } else {
                    orders.add(order);
                }
            } else if (f[0].equals("LINE")) {
                OrderLine line = new OrderLine(f[2], Category.valueOf(f[3]), Size.valueOf(f[4]),
                        splitNames(f[7]), Integer.parseInt(f[5]), Integer.parseInt(f[6]));
                findLoadedOrder(all, Integer.parseInt(f[1])).addLoadedLine(line);
            }
        }
        in.close();

        if (draft == null) {   // should not happen, but never leave the shop without a draft (O1)
            draft = new Order(next);
            next++;
        }
        return new CoffeeShop(menu, orders, draft, next);
    }

    private Menu loadMenu() {
        File menuFile = new File(folder, "menu.txt");
        if (!menuFile.exists()) {
            return Menu.createSample();   // D4
        }
        Menu menu = new Menu();
        ArrayList<MenuItem> oldItems = new ArrayList<>();   // items saved before allowed add-ons existed
        Scanner in = openForReading(menuFile);
        while (in.hasNextLine()) {
            String text = in.nextLine();
            if (text.isEmpty()) {
                continue;
            }
            String[] f = text.split("\\|", -1);
            if (f[0].equals("ITEM")) {
                int[] prices = {Integer.parseInt(f[4]), Integer.parseInt(f[5]), Integer.parseInt(f[6])};
                boolean[] on = new boolean[3];
                for (String sizeName : splitNames(f[7])) {
                    on[Size.valueOf(sizeName).ordinal()] = true;
                }
                ArrayList<String> allowed = new ArrayList<>();
                if (f.length > 8) {
                    allowed = splitNames(f[8]);
                }
                MenuItem item = new MenuItem(f[1], Category.valueOf(f[2]), prices, on, Boolean.parseBoolean(f[3]), allowed);
                menu.getItems().add(item);
                if (f.length <= 8) {
                    oldItems.add(item);
                }
            } else if (f[0].equals("ADDON")) {
                menu.getAddOns().add(new AddOn(f[1], Integer.parseInt(f[2])));
            }
        }
        in.close();

        // An older menu.txt has no allowed add-ons field: allow every add-on, except where C2 says no.
        for (MenuItem item : oldItems) {
            for (AddOn addOn : menu.getAddOns()) {
                if (!Menu.breaksTeaRule(item.getCategory(), addOn.getName())) {
                    item.setAddOnAllowed(addOn.getName(), true);
                }
            }
        }
        return menu;
    }

    private Order findLoadedOrder(ArrayList<Order> all, int number) {
        for (Order order : all) {
            if (order.getNumber() == number) {
                return order;
            }
        }
        throw new IllegalStateException("orders.txt has a LINE for order " + number + " but no ORDER line.");
    }

    private Scanner openForReading(File file) {
        try {
            return new Scanner(file, "UTF-8");
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + file.getName() + ".");
        }
    }

    // ---------------- Dark mode ----------------

    /** Remembers light or dark in settings.txt: THEME|DARK or THEME|LIGHT. */
    public void saveDarkMode(boolean dark) {
        new File(folder).mkdirs();
        PrintWriter out = openForWriting("settings.txt");
        if (dark) {
            out.println("THEME|DARK");
        } else {
            out.println("THEME|LIGHT");
        }
        out.close();
    }

    /** True if the app was last used in dark mode. No settings.txt yet means light. */
    public boolean loadDarkMode() {
        File file = new File(folder, "settings.txt");
        if (!file.exists()) {
            return false;
        }
        Scanner in = openForReading(file);
        boolean dark = in.hasNextLine() && in.nextLine().equals("THEME|DARK");
        in.close();
        return dark;
    }

    // ---------------- Names ----------------

    /** ["Oat Milk", "Vanilla Syrup"] -> "Oat Milk,Vanilla Syrup" */
    private String joinNames(ArrayList<String> names) {
        String text = "";
        for (int i = 0; i < names.size(); i++) {
            if (i > 0) {
                text = text + ",";
            }
            text = text + names.get(i);
        }
        return text;
    }

    /** "Oat Milk,Vanilla Syrup" -> ["Oat Milk", "Vanilla Syrup"]. "" -> an empty list. */
    private ArrayList<String> splitNames(String text) {
        ArrayList<String> names = new ArrayList<>();
        if (!text.isEmpty()) {
            String[] parts = text.split(",");
            for (int i = 0; i < parts.length; i++) {
                names.add(parts[i]);
            }
        }
        return names;
    }
}
