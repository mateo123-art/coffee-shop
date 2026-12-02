package model;

import java.util.ArrayList;

/**
 * One drink on the menu, with its own sizes and the price of each size.
 *
 * The two arrays always have length 3 and use size.ordinal() as the index:
 *   sizePrices[0] = Small price, [1] = Medium, [2] = Large   (cents, 0 = never had a price)
 *   sizeOn[0]     = is Small on?  ...
 * Example: Espresso -> sizePrices {300, 0, 0}, sizeOn {true, false, false}.
 *
 * allowedAddOns holds the names of the add-ons this drink can have (M9), for example
 * Green Tea: ["Oat Milk", "Vanilla Syrup", "Whipped Cream"]. Menu checks the names before they get here.
 *
 * Rules: M1 (category), M3 (prices > $0.00), M4 (sizes), M8 (add/subtract), M9 (allowed add-ons).
 * There is no setName and no setCategory (M7).
 */
public class MenuItem {
    private String name;
    private Category category;
    private int[] sizePrices;
    private boolean[] sizeOn;
    private boolean available;
    private ArrayList<String> allowedAddOns;

    /**
     * Creates an available item. A price of 0 means that size is off.
     * new MenuItem("Espresso", Category.ESPRESSO, 300, 0, 0)
     */
    public MenuItem(String name, Category category, int small, int medium, int large) {
        if (category == null) {
            throw new IllegalArgumentException("Please choose a category.");   // M1
        }
        int[] prices = {small, medium, large};

        boolean anySize = false;
        for (int price : prices) {
            if (price < 0) {
                throw new IllegalArgumentException("Price must be more than $0.00.");   // M3
            }
            if (price > 0) {
                anySize = true;
            }
        }
        if (!anySize) {
            throw new IllegalArgumentException("A drink needs at least one size.");     // M4
        }

        this.name = name;
        this.category = category;
        this.sizePrices = prices;
        this.sizeOn = new boolean[3];
        for (int i = 0; i < 3; i++) {
            sizeOn[i] = prices[i] > 0;   // a size with a price starts on
        }
        this.available = true;
        this.allowedAddOns = new ArrayList<>();   // Menu.addItem fills it
    }

    /**
     * Load constructor, used only by DataStore. No checks: the data was checked
     * when it was first entered. The arrays are copied (clone) so the caller
     * cannot change this item's prices later through its own array.
     */
    public MenuItem(String name, Category category, int[] prices, boolean[] on, boolean available,
                    ArrayList<String> allowedAddOns) {
        this.name = name;
        this.category = category;
        this.sizePrices = prices.clone();
        this.sizeOn = on.clone();
        this.available = available;
        this.allowedAddOns = new ArrayList<>(allowedAddOns);
    }

    /** The price for one size, in cents (P1). The price is kept even if the size is off. */
    public int getPrice(Size size) {
        return sizePrices[size.ordinal()];
    }

    /** Does this drink come in this size right now? (M4, C1) */
    public boolean hasSize(Size size) {
        return sizeOn[size.ordinal()];
    }

    /** The sizes that are on, Small to Large. The Customer tab shows only these. */
    public ArrayList<Size> getSizes() {
        ArrayList<Size> result = new ArrayList<>();
        for (Size size : Size.values()) {   // values() is in order: SMALL, MEDIUM, LARGE
            if (hasSize(size)) {
                result.add(size);
            }
        }
        return result;
    }

    /** Changes one size's price (M3). Does not turn the size on or off. */
    public void setSizePrice(Size size, int cents) {
        if (cents <= 0) {
            throw new IllegalArgumentException("Price must be more than $0.00.");
        }
        sizePrices[size.ordinal()] = cents;
    }

    /** Turns one size on or off (M4). Turning it off keeps its price. */
    public void setSizeOn(Size size, boolean on) {
        if (on && getPrice(size) == 0) {
            throw new IllegalArgumentException("Set a price for " + size.getLabel() + " first.");
        }
        if (!on && hasSize(size) && getSizes().size() == 1) {   // it is the last size that is on
            throw new IllegalArgumentException("A drink needs at least one size.");
        }
        sizeOn[size.ordinal()] = on;
    }

    /** Adds cents to every size that is on (M8). Sizes that are off keep their saved price. */
    public void addToAllSizes(int cents) {
        checkAmount(cents);
        for (Size size : getSizes()) {
            sizePrices[size.ordinal()] += cents;
        }
    }

    /**
     * Subtracts cents from every size that is on, all or nothing (M8).
     * Loop 1 only checks. Loop 2 only changes. So if loop 1 throws, nothing has changed.
     */
    public void subtractFromAllSizes(int cents) {
        checkAmount(cents);
        for (Size size : getSizes()) {
            if (getPrice(size) - cents <= 0) {
                throw new IllegalArgumentException("Cannot subtract " + Money.format(cents) + ": "
                        + size.getLabel() + " would be $0.00 or less.");
            }
        }
        for (Size size : getSizes()) {
            sizePrices[size.ordinal()] -= cents;
        }
    }

    /** Used by add and subtract: the amount must be more than $0.00. */
    private void checkAmount(int cents) {
        if (cents <= 0) {
            throw new IllegalArgumentException("Amount must be more than $0.00.");
        }
    }

    /** M9: can this drink have this add-on? Ignores upper/lower case. */
    public boolean allowsAddOn(String addOnName) {
        for (String allowed : allowedAddOns) {
            if (allowed.equalsIgnoreCase(addOnName)) {
                return true;
            }
        }
        return false;
    }

    /** The names of the add-ons this drink can have. */
    public ArrayList<String> getAllowedAddOns() {
        return allowedAddOns;
    }

    /**
     * Allows or stops one add-on for this drink (M9).
     * Called only by Menu, after it checked that the add-on exists and that C2 is not broken.
     */
    public void setAddOnAllowed(String addOnName, boolean allowed) {
        if (allowed && !allowsAddOn(addOnName)) {
            allowedAddOns.add(addOnName);
        } else if (!allowed) {
            for (int i = 0; i < allowedAddOns.size(); i++) {
                if (allowedAddOns.get(i).equalsIgnoreCase(addOnName)) {
                    allowedAddOns.remove(i);
                    return;
                }
            }
        }
    }

    /** Yes / No in the Menu tab (F2). */
    public void setAvailable(boolean available) {
        this.available = available;
    }

    public String getName() {
        return name;
    }

    public Category getCategory() {
        return category;
    }

    public boolean isAvailable() {
        return available;
    }
}
