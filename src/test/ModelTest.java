package test;

import data.DataStore;
import java.io.File;
import java.util.ArrayList;
import model.*;

/**
 * Tests the main rules without Swing. Each test prints PASS or FAIL.
 * Error tests check the exact message, because the message is what the user sees.
 *
 * Run:  ./test.sh
 */
public class ModelTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testMoney();
        testMenu();
        testSizes();
        testCombinations();
        testOrders();
        testStatus();
        testSales();
        testAllowedAddOns();
        testRemoveDrink();
        testSaveLoad();
        testEditLine();
        testDrinksSold();

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
    }

    // ---------- Money (M5, I1) ----------

    static void testMoney() {
        System.out.println("--- Money ---");
        check("format 450", Money.format(450).equals("$4.50"));
        check("format 5", Money.format(5).equals("$0.05"));
        check("parse 4.50", Money.parse("4.50") == 450);
        check("parse $4.50", Money.parse("$4.50") == 450);
        check("parse 4.5", Money.parse("4.5") == 450);
        check("parse 4", Money.parse("4") == 400);
        check("parse -$0.10", Money.parse("-$0.10") == -10);

        String[] bad = {"abc", "", "4.555", "4.", ".50", "4.5.0", "99999999999"};
        for (int i = 0; i < bad.length; i++) {
            try {
                Money.parse(bad[i]);
                fail("I1 parse \"" + bad[i] + "\": no error");
            } catch (IllegalArgumentException e) {
                checkMessage("I1 parse \"" + bad[i] + "\"", "Please enter a price like 4.50.", e);
            }
        }
    }

    // ---------- Menu (M1, M2, M6, M7, P1, F2) ----------

    static void testMenu() {
        System.out.println("--- Menu ---");
        Menu menu = Menu.createSample();
        check("sample has 4 items and 4 add-ons", menu.getItems().size() == 4 && menu.getAddOns().size() == 4);
        check("findItem ignores case", menu.findItem("latte").getName().equals("Latte"));

        int unit = menu.calculateUnitPrice("Latte", Size.MEDIUM, names("Oat Milk"));
        check("P1 Medium Latte + Oat Milk = $5.10", unit == 510);

        menu.addItem("Chai", Category.TEA, 350, 0, 450, names("Oat Milk,Vanilla Syrup"));
        check("F1 Chai has Small and Large only", menu.findItem("Chai").getSizes().size() == 2
                && !menu.findItem("Chai").hasSize(Size.MEDIUM));

        check("search \" TEA\" finds Green Tea", menu.searchItems(" TEA", null).size() == 1);
        check("search by category: 2 teas", menu.searchItems("", Category.TEA).size() == 2);
        check("search finds nothing", menu.searchItems("latte", Category.TEA).isEmpty());

        menu.findItem("Mocha").setAvailable(false);
        check("F2 Mocha set to No", !menu.findItem("Mocha").isAvailable());

        try {
            menu.addItem("  ", Category.COFFEE, 400, 0, 0, names(""));
            fail("M2 empty name: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("M2 empty name", "Name cannot be empty.", e);
        }
        try {
            menu.addItem("latte", Category.COFFEE, 400, 0, 0, names(""));
            fail("M2 duplicate item: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("M2 duplicate item", "An item with this name already exists.", e);
        }
        try {
            menu.addAddOn("oat milk", 60);
            fail("M2 duplicate add-on: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("M2 duplicate add-on", "An add-on with this name already exists.", e);
        }
        try {
            menu.addItem("Latte|Hot", Category.COFFEE, 400, 0, 0, names(""));
            fail("M7 | in name: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("M7 | in name", "Name cannot contain | or ,", e);
        }
        try {
            menu.addItem("Flat White", null, 400, 0, 0, names(""));
            fail("M1 no category: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("M1 no category", "Please choose a category.", e);
        }
        try {
            menu.setAddOnPrice("Oat Milk", -10);
            fail("M6 negative add-on: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("M6 negative add-on", "Price cannot be negative.", e);
        }
    }

    // ---------- Sizes (M3, M4, M8) ----------

    static void testSizes() {
        System.out.println("--- Sizes ---");
        Menu menu = Menu.createSample();
        MenuItem latte = menu.findItem("Latte");
        MenuItem espresso = menu.findItem("Espresso");

        try {
            menu.addItem("Flat White", Category.COFFEE, 0, 0, 0, names(""));
            fail("M4 no sizes: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("M4 no sizes", "A drink needs at least one size.", e);
        }
        try {
            latte.setSizePrice(Size.SMALL, 0);
            fail("M3 Small $0.00: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("M3 Small $0.00", "Price must be more than $0.00.", e);
        }

        latte.setSizePrice(Size.MEDIUM, 470);
        check("F3 Medium $4.70, Small and Large same", latte.getPrice(Size.SMALL) == 400
                && latte.getPrice(Size.MEDIUM) == 470 && latte.getPrice(Size.LARGE) == 500);

        latte.setSizeOn(Size.LARGE, false);
        check("M4 Large off keeps $5.00", !latte.hasSize(Size.LARGE) && latte.getPrice(Size.LARGE) == 500);
        latte.setSizeOn(Size.LARGE, true);
        check("M4 Large on again", latte.hasSize(Size.LARGE));

        try {
            espresso.setSizeOn(Size.SMALL, false);
            fail("M4 last size off: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("M4 last size off", "A drink needs at least one size.", e);
        }
        try {
            espresso.setSizeOn(Size.MEDIUM, true);
            fail("M4 size with no price: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("M4 size with no price", "Set a price for Medium first.", e);
        }

        MenuItem mocha = menu.findItem("Mocha");
        try {
            mocha.subtractFromAllSizes(500);
            fail("M8 subtract $5.00: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("M8 subtract $5.00", "Cannot subtract $5.00: Small would be $0.00 or less.", e);
        }
        check("M8 nothing changed", mocha.getPrice(Size.SMALL) == 450 && mocha.getPrice(Size.LARGE) == 550);

        mocha.setSizeOn(Size.LARGE, false);
        mocha.addToAllSizes(25);
        check("M8 add $0.25: sizes that are off stay the same", mocha.getPrice(Size.SMALL) == 475
                && mocha.getPrice(Size.MEDIUM) == 525 && mocha.getPrice(Size.LARGE) == 550);
        mocha.subtractFromAllSizes(25);
        check("M8 subtract $0.25", mocha.getPrice(Size.SMALL) == 450 && mocha.getPrice(Size.MEDIUM) == 500);
        try {
            mocha.addToAllSizes(0);
            fail("M8 add $0.00: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("M8 add $0.00", "Amount must be more than $0.00.", e);
        }
    }

    // ---------- Combinations (C1, C2, C3) ----------

    static void testCombinations() {
        System.out.println("--- Combinations ---");
        Menu menu = Menu.createSample();

        try {
            menu.checkCombination(menu.findItem("Espresso"), Size.MEDIUM, names(""));
            fail("C1 Espresso Medium: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("C1 Espresso Medium", "Espresso does not come in Medium.", e);
        }
        try {
            menu.checkCombination(menu.findItem("Green Tea"), Size.SMALL, names("Extra Shot"));
            fail("C2 tea + Extra Shot: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("C2 tea + Extra Shot", "Tea drinks cannot have Extra Shot.", e);
        }
        try {
            menu.checkCombination(menu.findItem("Latte"), Size.SMALL, names("Oat Milk,oat milk"));
            fail("C3 Oat Milk twice: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("C3 Oat Milk twice", "Each add-on can be added only once.", e);
        }
    }

    // ---------- Allowed add-ons per drink (M9, C4) ----------

    static void testAllowedAddOns() {
        System.out.println("--- Allowed add-ons ---");
        Menu menu = Menu.createSample();
        check("M9 Latte allows all 4", menu.findItem("Latte").getAllowedAddOns().size() == 4);
        check("M9 Green Tea has no Extra Shot", !menu.findItem("Green Tea").allowsAddOn("Extra Shot"));

        menu.addItem("Chai", Category.TEA, 350, 0, 450, names("Oat Milk"));
        check("M9 Chai allows only Oat Milk", menu.findItem("Chai").allowsAddOn("oat milk")
                && menu.findItem("Chai").getAllowedAddOns().size() == 1);

        try {
            menu.addItem("Black Tea", Category.TEA, 300, 0, 0, names("Extra Shot"));
            fail("C2 new tea with Extra Shot: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("C2 new tea with Extra Shot", "Tea drinks cannot have Extra Shot.", e);
        }
        check("C2 Black Tea was not added", menu.getItems().size() == 5);
        try {
            menu.setAddOnAllowed("Green Tea", "Extra Shot", true);
            fail("C2 allow Extra Shot on tea: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("C2 allow Extra Shot on tea", "Tea drinks cannot have Extra Shot.", e);
        }
        try {
            menu.addItem("Flat White", Category.COFFEE, 400, 0, 0, names("Caramel"));
            fail("M9 unknown add-on: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("M9 unknown add-on", "No add-on called Caramel.", e);
        }

        menu.setAddOnAllowed("Mocha", "Oat Milk", false);
        try {
            menu.checkCombination(menu.findItem("Mocha"), Size.SMALL, names("Oat Milk"));
            fail("C4 Mocha + Oat Milk: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("C4 Mocha + Oat Milk", "Mocha cannot have Oat Milk.", e);
        }
        menu.setAddOnAllowed("Mocha", "Oat Milk", true);
        check("M9 Mocha allows Oat Milk again", menu.findItem("Mocha").allowsAddOn("Oat Milk"));

        menu.addAddOn("Caramel", 55);
        check("M9 new add-on allowed on drinks", menu.findItem("Latte").allowsAddOn("Caramel")
                && menu.findItem("Green Tea").allowsAddOn("Caramel"));

        CoffeeShop shop = new CoffeeShop(menu);
        shop.getDraft().addLine(menu, "Latte", Size.SMALL, names("Caramel"), 1);
        menu.setAddOnAllowed("Latte", "Caramel", false);
        try {
            shop.submitDraft();
            fail("C4 submit with stopped add-on: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("C4 submit with stopped add-on",
                    "Cannot submit: Latte can no longer have Caramel. Remove it first.", e);
        }
    }

    // ---------- Remove a drink (F22, M10) ----------

    static void testRemoveDrink() {
        System.out.println("--- Remove drink ---");
        Menu menu = Menu.createSample();
        CoffeeShop shop = new CoffeeShop(menu);
        shop.getDraft().addLine(menu, "Latte", Size.MEDIUM, names("Oat Milk"), 2);

        try {
            shop.removeItem("latte");
            fail("M10 remove a drink in the draft: no error");
        } catch (IllegalStateException e) {
            checkMessage("M10 remove a drink in the draft",
                    "Cannot remove Latte: it is in the current order. Remove it from the order first.", e);
        }
        check("M10 Latte is still on the menu", menu.getItems().size() == 4);

        shop.submitDraft();        // #1001, its price is locked now
        shop.removeItem("Latte");
        check("F22 Latte is removed", menu.getItems().size() == 3);
        shop.changeOrderStatus(1001, OrderStatus.READY);
        check("F22 #1001 keeps its total and counts in sales",
                shop.findOrder(1001).getTotal(menu) == 1020 && shop.getSalesTotal() == 1020);
        check("F22 the receipt still works", shop.findOrder(1001).buildReceipt(menu).contains("2 x Latte (Medium)"));

        String folder = "out/test-remove";
        new DataStore(folder).save(shop);
        CoffeeShop loaded = new DataStore(folder).load();
        check("F22 still removed after reopening, order kept",
                loaded.getMenu().getItems().size() == 3 && loaded.getSalesTotal() == 1020);

        try {
            shop.removeItem("Latte");
            fail("F22 remove twice: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("F22 remove twice", "No menu item called Latte.", e);
        }
    }

    // ---------- Orders (Q1, A1, A2, E1, O4, P2-P5) ----------

    static void testOrders() {
        System.out.println("--- Orders ---");
        Menu menu = Menu.createSample();
        CoffeeShop shop = new CoffeeShop(menu);
        Order draft = shop.getDraft();

        check("O2 first draft is #1001", draft.getNumber() == 1001);

        draft.addLine(menu, "Latte", Size.MEDIUM, names("Oat Milk"), 2);
        draft.addLine(menu, "Espresso", Size.SMALL, names(""), 1);
        check("P2 line 2 x $5.10 = $10.20", draft.getLines().get(0).getLinePrice(menu) == 1020);
        check("P3 total $13.20", draft.getTotal(menu) == 1320);

        draft.changeQuantity(0, 3);
        check("F6 quantity 3 -> total $18.30", draft.getTotal(menu) == 1830);
        draft.removeLine(1);
        check("F7 remove Espresso -> total $15.30", draft.getTotal(menu) == 1530);

        menu.findItem("Latte").setSizePrice(Size.MEDIUM, 470);
        check("P4 draft follows menu: unit $5.30", draft.getLines().get(0).getUnitPrice(menu) == 530);
        menu.findItem("Latte").setSizePrice(Size.MEDIUM, 450);

        int[] badQuantities = {0, -1, 21};
        for (int i = 0; i < badQuantities.length; i++) {
            try {
                draft.changeQuantity(0, badQuantities[i]);
                fail("Q1 quantity " + badQuantities[i] + ": no error");
            } catch (IllegalArgumentException e) {
                checkMessage("Q1 quantity " + badQuantities[i], "Quantity must be from 1 to 20.", e);
            }
        }

        menu.findItem("Mocha").setAvailable(false);
        try {
            draft.addLine(menu, "Mocha", Size.SMALL, names(""), 1);
            fail("A1 unavailable Mocha: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("A1 unavailable Mocha", "Sorry, Mocha is not available right now.", e);
        }

        menu.findItem("Latte").setAvailable(false);
        try {
            shop.submitDraft();
            fail("A2 Latte now unavailable: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("A2 Latte now unavailable", "Cannot submit: Latte is no longer available. Remove it first.", e);
        }
        menu.findItem("Latte").setAvailable(true);

        menu.findItem("Latte").setSizeOn(Size.MEDIUM, false);
        try {
            shop.submitDraft();
            fail("A2 Medium now off: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("A2 Medium now off", "Cannot submit: Medium Latte is no longer available. Remove it first.", e);
        }
        menu.findItem("Latte").setSizeOn(Size.MEDIUM, true);

        shop.submitDraft();
        Order submitted = shop.findOrder(1001);
        check("F10 #1001 is SUBMITTED", submitted.getStatus() == OrderStatus.SUBMITTED);
        check("O2 new draft is #1002", shop.getDraft().getNumber() == 1002);

        menu.findItem("Latte").setSizePrice(Size.MEDIUM, 999);
        check("P5 #1001 keeps $5.10 each", submitted.getLines().get(0).getUnitPrice(menu) == 510);

        try {
            submitted.changeQuantity(0, 1);
            fail("O4 edit submitted: no error");
        } catch (IllegalStateException e) {
            checkMessage("O4 edit submitted", "This order is submitted and cannot be changed.", e);
        }
        try {
            submitted.submit(menu);
            fail("O4 submit twice: no error");
        } catch (IllegalStateException e) {
            checkMessage("O4 submit twice", "This order is already submitted.", e);
        }
        try {
            shop.submitDraft();
            fail("E1 empty order: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("E1 empty order", "Add at least one drink before you submit.", e);
        }
        try {
            shop.findOrder(1002);
            fail("O5 find the draft: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("O5 find the draft", "No order with number 1002.", e);
        }
    }

    // ---------- Status (S2-S6) ----------

    static void testStatus() {
        System.out.println("--- Status ---");
        Menu menu = Menu.createSample();
        CoffeeShop shop = new CoffeeShop(menu);

        try {
            shop.getDraft().moveTo(OrderStatus.READY);
            fail("S6 move draft: no error");
        } catch (IllegalStateException e) {
            checkMessage("S6 move draft", "Submit the order first.", e);
        }

        shop.getDraft().addLine(menu, "Latte", Size.SMALL, names(""), 1);
        shop.submitDraft();   // #1001
        shop.getDraft().addLine(menu, "Latte", Size.SMALL, names(""), 1);
        shop.submitDraft();   // #1002

        shop.changeOrderStatus(1001, OrderStatus.PREPARING);
        check("S2 #1001 PREPARING", shop.findOrder(1001).getStatus() == OrderStatus.PREPARING);
        try {
            shop.changeOrderStatus(1001, OrderStatus.PREPARING);
            fail("S3 same status: no error");
        } catch (IllegalStateException e) {
            checkMessage("S3 same status", "Order is already preparing.", e);
        }
        try {
            shop.changeOrderStatus(1001, OrderStatus.SUBMITTED);
            fail("S4 go back: no error");
        } catch (IllegalStateException e) {
            checkMessage("S4 go back", "Cannot go back.", e);
        }

        shop.changeOrderStatus(1002, OrderStatus.READY);
        check("S2 #1002 SUBMITTED -> READY (skip)", shop.findOrder(1002).getStatus() == OrderStatus.READY);
        try {
            shop.changeOrderStatus(1002, OrderStatus.PREPARING);
            fail("S5 ready is final: no error");
        } catch (IllegalStateException e) {
            checkMessage("S5 ready is final", "Order is already ready.", e);
        }

        check("F14 filter PREPARING", shop.filterByStatus(OrderStatus.PREPARING).size() == 1);
        check("F14 filter all", shop.filterByStatus(null).size() == 2);
    }

    // ---------- Sales (R1-R3) ----------

    static void testSales() {
        System.out.println("--- Sales ---");
        Menu menu = Menu.createSample();
        CoffeeShop shop = new CoffeeShop(menu);

        shop.getDraft().addLine(menu, "Latte", Size.MEDIUM, names("Oat Milk"), 2);   // $10.20
        shop.submitDraft();
        shop.getDraft().addLine(menu, "Espresso", Size.SMALL, names(""), 1);         // $3.00
        shop.submitDraft();
        shop.getDraft().addLine(menu, "Mocha", Size.MEDIUM, names(""), 1);           // $5.00
        shop.submitDraft();
        shop.changeOrderStatus(1001, OrderStatus.READY);
        shop.changeOrderStatus(1002, OrderStatus.READY);
        shop.changeOrderStatus(1003, OrderStatus.PREPARING);

        check("R1 2 completed", shop.countCompleted() == 2);
        check("R2 same total twice", shop.getSalesTotal() == 1320 && shop.getSalesTotal() == 1320);
        menu.findItem("Latte").setSizePrice(Size.MEDIUM, 999);
        check("R3 menu change does not change sales", shop.getSalesTotal() == 1320);

        String receipt = shop.findOrder(1001).buildReceipt(menu);
        check("F15 receipt has total $10.20", receipt.contains("TOTAL") && receipt.contains("$10.20"));
    }

    // ---------- Save and load (D1-D4, O2) ----------

    static void testSaveLoad() {
        System.out.println("--- Save and load ---");
        String folder = "out/test-data";   // inside out/, so the real data/ folder is never touched
        new File(folder, "menu.txt").delete();
        new File(folder, "orders.txt").delete();

        CoffeeShop fresh = new DataStore(folder).load();
        check("D4 no files -> sample menu, no orders",
                fresh.getMenu().getItems().size() == 4 && fresh.getOrders().isEmpty());

        Menu menu = Menu.createSample();
        CoffeeShop shop = new CoffeeShop(menu);
        menu.findItem("Latte").setSizeOn(Size.LARGE, false);
        menu.findItem("Mocha").setSizePrice(Size.SMALL, 460);
        menu.findItem("Mocha").setAvailable(false);
        menu.setAddOnAllowed("Mocha", "Whipped Cream", false);
        shop.getDraft().addLine(menu, "Latte", Size.MEDIUM, names("Oat Milk,Vanilla Syrup"), 2);
        shop.submitDraft();                                               // #1001
        shop.getDraft().addLine(menu, "Espresso", Size.SMALL, names(""), 1);
        shop.submitDraft();                                               // #1002
        shop.changeOrderStatus(1002, OrderStatus.READY);
        shop.getDraft().addLine(menu, "Green Tea", Size.LARGE, names(""), 1);   // draft #1003

        new DataStore(folder).save(shop);
        CoffeeShop loaded = new DataStore(folder).load();
        Menu m2 = loaded.getMenu();

        MenuItem latte = m2.findItem("Latte");
        check("D1 Latte Large still off, keeps $5.00", !latte.hasSize(Size.LARGE) && latte.getPrice(Size.LARGE) == 500);
        check("D1 Mocha Small $4.60, unavailable",
                m2.findItem("Mocha").getPrice(Size.SMALL) == 460 && !m2.findItem("Mocha").isAvailable());
        check("D1 add-ons kept", m2.getAddOns().size() == 4 && m2.findAddOn("Oat Milk").getPrice() == 60);
        check("M9 allowed add-ons kept", !m2.findItem("Mocha").allowsAddOn("Whipped Cream")
                && m2.findItem("Mocha").allowsAddOn("Oat Milk") && !m2.findItem("Green Tea").allowsAddOn("Extra Shot"));

        Order o1 = loaded.findOrder(1001);
        OrderLine line = o1.getLines().get(0);
        check("D1 #1001 SUBMITTED with its line", o1.getStatus() == OrderStatus.SUBMITTED
                && line.getQuantity() == 2 && line.getSize() == Size.MEDIUM
                && line.getAddOnText().equals("Oat Milk, Vanilla Syrup"));
        check("D1 #1001 locked price $5.60 kept", line.isLocked() && line.getUnitPrice(m2) == 560);
        check("D1 #1002 READY", loaded.findOrder(1002).getStatus() == OrderStatus.READY);
        check("D1 sales same after reopen", loaded.getSalesTotal() == shop.getSalesTotal());
        check("F19 draft #1003 with 1 line", loaded.getDraft().getNumber() == 1003
                && loaded.getDraft().getLines().size() == 1 && !loaded.getDraft().getLines().get(0).isLocked());

        loaded.submitDraft();
        check("O2 next draft after reopen is #1004", loaded.getDraft().getNumber() == 1004);

        DataStore settings = new DataStore(folder);
        new File(folder, "settings.txt").delete();
        check("dark mode: no file -> light", !settings.loadDarkMode());
        settings.saveDarkMode(true);
        check("dark mode is remembered", settings.loadDarkMode());

        // An older menu.txt (before allowed add-ons) still loads: all add-ons, but no Extra Shot on tea.
        try {
            java.io.PrintWriter out = new java.io.PrintWriter(new File(folder, "menu.txt"));
            out.println("ITEM|Latte|COFFEE|true|400|450|500|SMALL,MEDIUM,LARGE");
            out.println("ITEM|Green Tea|TEA|true|325|375|425|SMALL,MEDIUM,LARGE");
            out.println("ADDON|Extra Shot|75");
            out.println("ADDON|Oat Milk|60");
            out.close();
        } catch (java.io.FileNotFoundException e) {
            fail("could not write old menu.txt");
        }
        Menu old = new DataStore(folder).load().getMenu();
        check("D1 old menu.txt: Latte allows both, Green Tea only Oat Milk",
                old.findItem("Latte").getAllowedAddOns().size() == 2
                && old.findItem("Green Tea").getAllowedAddOns().size() == 1
                && old.findItem("Green Tea").allowsAddOn("Oat Milk"));
    }

    // ---------- Helpers ----------

    /** names("Oat Milk,Vanilla Syrup") -> a list with those 2 names. names("") -> an empty list. */
    // ---------- Edit a line in the draft (F20) ----------

    static void testEditLine() {
        System.out.println("--- Edit a line (F20) ---");
        Menu menu = Menu.createSample();
        CoffeeShop shop = new CoffeeShop(menu);
        Order draft = shop.getDraft();
        draft.addLine(menu, "Latte", Size.SMALL, names("Oat Milk"), 1);
        draft.addLine(menu, "Espresso", Size.SMALL, names(""), 2);
        draft.addLine(menu, "Green Tea", Size.MEDIUM, names(""), 1);

        draft.changeLine(menu, 0, Size.LARGE, names("Vanilla Syrup"), 3);
        OrderLine latte = draft.getLines().get(0);
        check("F20 Latte is now Large", latte.getSize() == Size.LARGE);
        check("F20 add-ons are now only Vanilla Syrup", latte.getAddOnText().equals("Vanilla Syrup"));
        check("F20 quantity is now 3", latte.getQuantity() == 3);
        check("F20 new price: Large $5.00 + $0.50 = $5.50 each", latte.getUnitPrice(menu) == 550);
        check("F20 still 3 lines, other lines not changed", draft.getLines().size() == 3
                && draft.getLines().get(1).getQuantity() == 2);

        draft.changeLine(menu, 0, Size.LARGE, names(""), 3);
        check("F20 all add-ons can be removed", draft.getLines().get(0).getAddOnNames().isEmpty());

        // Same rules and messages as adding a drink. A failed change changes nothing.
        try {
            draft.changeLine(menu, 1, Size.MEDIUM, names(""), 2);
            fail("C1 Medium Espresso: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("C1 Medium Espresso", "Espresso does not come in Medium.", e);
        }
        try {
            draft.changeLine(menu, 2, Size.MEDIUM, names("Extra Shot"), 1);
            fail("C2 tea + Extra Shot: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("C2 tea + Extra Shot", "Tea drinks cannot have Extra Shot.", e);
        }
        try {
            draft.changeLine(menu, 0, Size.LARGE, names("Oat Milk,oat milk"), 3);
            fail("C3 add-on twice: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("C3 add-on twice", "Each add-on can be added only once.", e);
        }
        menu.setAddOnAllowed("Latte", "Whipped Cream", false);
        try {
            draft.changeLine(menu, 0, Size.LARGE, names("Whipped Cream"), 3);
            fail("C4 add-on not allowed: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("C4 add-on not allowed", "Latte cannot have Whipped Cream.", e);
        }
        try {
            draft.changeLine(menu, 0, Size.SMALL, names(""), 0);
            fail("Q1 quantity 0: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("Q1 quantity 0", "Quantity must be from 1 to 20.", e);
        }
        try {
            draft.changeLine(menu, 0, Size.SMALL, names(""), 21);
            fail("Q1 quantity 21: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("Q1 quantity 21", "Quantity must be from 1 to 20.", e);
        }
        OrderLine same = draft.getLines().get(0);
        check("F20 failed changes left the line as it was", same.getSize() == Size.LARGE
                && same.getQuantity() == 3 && same.getAddOnNames().isEmpty());

        menu.findItem("Green Tea").setAvailable(false);
        try {
            draft.changeLine(menu, 2, Size.SMALL, names(""), 1);
            fail("A1 unavailable drink: no error");
        } catch (IllegalArgumentException e) {
            checkMessage("A1 unavailable drink", "Sorry, Green Tea is not available right now.", e);
        }
        draft.removeLine(2);

        // The changed price is the one that gets locked.
        shop.submitDraft();
        Order submitted = shop.findOrder(1001);
        check("P5 locked price is the changed price ($5.00)", submitted.getLines().get(0).getLockedUnitPrice() == 500);

        // O4: a submitted order cannot be changed.
        try {
            submitted.changeLine(menu, 0, Size.SMALL, names(""), 1);
            fail("O4 change a submitted order: no error");
        } catch (IllegalStateException e) {
            checkMessage("O4 change a submitted order", "This order is submitted and cannot be changed.", e);
        }
    }

    // ---------- Drinks sold (F21) ----------

    static void testDrinksSold() {
        System.out.println("--- Drinks sold (F21) ---");
        Menu menu = Menu.createSample();
        CoffeeShop shop = new CoffeeShop(menu);
        check("F21 no orders: empty list", shop.getDrinksSold().isEmpty());

        shop.getDraft().addLine(menu, "Latte", Size.MEDIUM, names(""), 2);
        shop.getDraft().addLine(menu, "Espresso", Size.SMALL, names(""), 1);
        shop.submitDraft();                                                        // 1001
        shop.getDraft().addLine(menu, "Green Tea", Size.SMALL, names(""), 3);
        shop.getDraft().addLine(menu, "Latte", Size.SMALL, names("Oat Milk"), 1);
        shop.submitDraft();                                                        // 1002
        shop.getDraft().addLine(menu, "Espresso", Size.SMALL, names(""), 5);
        shop.submitDraft();                                                        // 1003
        shop.getDraft().addLine(menu, "Mocha", Size.SMALL, names(""), 4);
        shop.submitDraft();                                                        // 1004
        shop.getDraft().addLine(menu, "Mocha", Size.SMALL, names(""), 9);         // still the draft
        shop.changeOrderStatus(1001, OrderStatus.READY);
        shop.changeOrderStatus(1002, OrderStatus.READY);
        shop.changeOrderStatus(1003, OrderStatus.PREPARING);

        ArrayList<DrinkCount> sold = shop.getDrinksSold();
        check("F21 3 drinks (only READY orders)", sold.size() == 3);
        check("F21 Latte 2 + 1 = 3 (sizes added together)", findCount(sold, "Latte") == 3);
        check("F21 Espresso 1 (the PREPARING order is not counted)", findCount(sold, "Espresso") == 1);
        check("F21 Mocha not counted (SUBMITTED and draft)", findCount(sold, "Mocha") == -1);
        check("F21 sorted: Green Tea 3, Latte 3, Espresso 1", sold.get(0).getName().equals("Green Tea")
                && sold.get(1).getName().equals("Latte") && sold.get(2).getName().equals("Espresso"));

        shop.changeOrderStatus(1003, OrderStatus.READY);
        sold = shop.getDrinksSold();
        check("F21 Espresso 1 + 5 = 6 is now first", sold.get(0).getName().equals("Espresso")
                && sold.get(0).getCount() == 6);
    }

    /** The count of this drink in the list, or -1 if it is not there. */
    static int findCount(ArrayList<DrinkCount> sold, String name) {
        for (DrinkCount drink : sold) {
            if (drink.getName().equals(name)) {
                return drink.getCount();
            }
        }
        return -1;
    }

    static ArrayList<String> names(String text) {
        ArrayList<String> list = new ArrayList<>();
        if (!text.isEmpty()) {
            String[] parts = text.split(",");
            for (int i = 0; i < parts.length; i++) {
                list.add(parts[i]);
            }
        }
        return list;
    }

    static void check(String name, boolean ok) {
        if (ok) {
            pass(name);
        } else {
            fail(name);
        }
    }

    static void checkMessage(String name, String expected, Exception e) {
        if (e.getMessage().equals(expected)) {
            pass(name + ": " + e.getMessage());
        } else {
            fail(name + ": expected \"" + expected + "\" but got \"" + e.getMessage() + "\"");
        }
    }

    static void pass(String name) {
        passed++;
        System.out.println("PASS " + name);
    }

    static void fail(String name) {
        failed++;
        System.out.println("FAIL " + name);
    }
}
