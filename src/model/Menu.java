package model;

import java.util.ArrayList;

/**
 * Holds all items and add-ons, and checks the menu and combination rules.
 * Rules: M2, M6, M7 (names and add-on prices), C1, C2, C3 (combinations), P1 (unit price).
 * The size rules (M3, M4, M8) live in MenuItem. The Menu tab calls them with
 * menu.findItem(name).setSizePrice(...), setSizeOn(...), addToAllSizes(...), subtractFromAllSizes(...).
 */
public class Menu {
    private ArrayList<MenuItem> items;
    private ArrayList<AddOn> addOns;

    public Menu() {
        items = new ArrayList<>();
        addOns = new ArrayList<>();
    }

    /** Adds a drink. A price of 0 means that size is off. MenuItem checks M1, M3, M4. */
    public void addItem(String name, Category category, int small, int medium, int large) {
        checkName(name, true);
        items.add(new MenuItem(name.trim(), category, small, medium, large));
    }

    /** Adds a paid extra (M2, M6, M7). */
    public void addAddOn(String name, int price) {
        checkName(name, false);
        checkExtraPrice(price);
        addOns.add(new AddOn(name.trim(), price));
    }

    /** Changes an add-on's price (M6). */
    public void setAddOnPrice(String name, int price) {
        AddOn addOn = findAddOn(name);
        checkExtraPrice(price);
        addOn.setPrice(price);
    }

    /** Finds an item by name, ignoring upper/lower case. */
    public MenuItem findItem(String name) {
        for (MenuItem item : items) {
            if (item.getName().equalsIgnoreCase(name)) {
                return item;
            }
        }
        throw new IllegalArgumentException("No menu item called " + name + ".");
    }

    /** Finds an add-on by name, ignoring upper/lower case. */
    public AddOn findAddOn(String name) {
        for (AddOn addOn : addOns) {
            if (addOn.getName().equalsIgnoreCase(name)) {
                return addOn;
            }
        }
        throw new IllegalArgumentException("No add-on called " + name + ".");
    }

    public ArrayList<MenuItem> getItems() {
        return items;
    }

    public ArrayList<AddOn> getAddOns() {
        return addOns;
    }

    /**
     * Throws if this drink + size + add-ons is not allowed.
     * Order.addLine calls this before it adds a line.
     */
    public void checkCombination(MenuItem item, Size size, ArrayList<String> addOnNames) {
        // C1: the size must be one the drink has right now.
        if (!item.hasSize(size)) {
            throw new IllegalArgumentException(item.getName() + " does not come in " + size.getLabel() + ".");
        }

        ArrayList<String> seen = new ArrayList<>();   // add-on names already checked
        for (String name : addOnNames) {
            AddOn addOn = findAddOn(name);   // throws if there is no such add-on

            // C3: no add-on twice ("Oat Milk" and "oat milk" count as the same).
            for (String earlier : seen) {
                if (earlier.equalsIgnoreCase(addOn.getName())) {
                    throw new IllegalArgumentException("Each add-on can be added only once.");
                }
            }
            seen.add(addOn.getName());

            // C2: tea drinks cannot have Extra Shot.
            if (item.getCategory() == Category.TEA && addOn.getName().equalsIgnoreCase("Extra Shot")) {
                throw new IllegalArgumentException("Tea drinks cannot have Extra Shot.");
            }
        }
    }

    /** P1: unit price = the drink's price for this size + each add-on's price. In cents. */
    public int calculateUnitPrice(String itemName, Size size, ArrayList<String> addOnNames) {
        int total = findItem(itemName).getPrice(size);
        for (String name : addOnNames) {
            total += findAddOn(name).getPrice();
        }
        return total;
    }

    /**
     * M2 and M7: a name is not empty, has no | or , (they are save-file separators),
     * and is not already used. isItem says which list to check.
     */
    private void checkName(String name, boolean isItem) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        if (name.contains("|") || name.contains(",")) {
            throw new IllegalArgumentException("Name cannot contain | or ,");
        }
        String trimmed = name.trim();
        if (isItem) {
            for (MenuItem item : items) {
                if (item.getName().equalsIgnoreCase(trimmed)) {
                    throw new IllegalArgumentException("An item with this name already exists.");
                }
            }
        } else {
            for (AddOn addOn : addOns) {
                if (addOn.getName().equalsIgnoreCase(trimmed)) {
                    throw new IllegalArgumentException("An add-on with this name already exists.");
                }
            }
        }
    }

    /** M6: an add-on may be free ($0.00) but never negative. */
    private void checkExtraPrice(int cents) {
        if (cents < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }
    }

    /** The sample menu from the plan, section 6. Used when there is no save file (D4). */
    public static Menu createSample() {
        Menu menu = new Menu();
        menu.addItem("Latte", Category.COFFEE, 400, 450, 500);
        menu.addItem("Mocha", Category.COFFEE, 450, 500, 550);
        menu.addItem("Espresso", Category.ESPRESSO, 300, 0, 0);   // Small only
        menu.addItem("Green Tea", Category.TEA, 325, 375, 425);
        menu.addAddOn("Extra Shot", 75);
        menu.addAddOn("Oat Milk", 60);
        menu.addAddOn("Vanilla Syrup", 50);
        menu.addAddOn("Whipped Cream", 40);
        return menu;
    }
}
