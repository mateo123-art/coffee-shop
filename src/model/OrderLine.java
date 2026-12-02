package model;

import java.util.ArrayList;

/**
 * One row of an order: "2 x Latte, Medium, Oat Milk".
 * It stores names, not MenuItem objects, so the save file holds only simple text.
 * While the order is a draft, lockedUnitPrice is 0 and the price comes from the menu (P4).
 * On submit, lockPrice copies the price in, and the menu is never asked again (P5).
 */
public class OrderLine {
    private String itemName;
    private Category category;
    private Size size;
    private ArrayList<String> addOnNames;
    private int quantity;          // 1 to 20 (Q1)
    private int lockedUnitPrice;   // 0 while a draft, cents after submit

    /** A new draft line. */
    public OrderLine(String itemName, Category category, Size size, ArrayList<String> addOnNames, int quantity) {
        this.itemName = itemName;
        this.category = category;
        this.size = size;
        this.addOnNames = new ArrayList<>(addOnNames);   // a copy, so the caller's list cannot change this line
        setQuantity(quantity);
        this.lockedUnitPrice = 0;
    }

    /** Load constructor, used only by DataStore. */
    public OrderLine(String itemName, Category category, Size size, ArrayList<String> addOnNames,
                     int quantity, int lockedUnitPrice) {
        this.itemName = itemName;
        this.category = category;
        this.size = size;
        this.addOnNames = new ArrayList<>(addOnNames);
        this.quantity = quantity;
        this.lockedUnitPrice = lockedUnitPrice;
    }

    /** Q1: quantity must be from 1 to 20. */
    public void setQuantity(int qty) {
        if (qty < 1 || qty > 20) {
            throw new IllegalArgumentException("Quantity must be from 1 to 20.");
        }
        quantity = qty;
    }

    /** P5: copy today's price into the line. Called by Order.submit. */
    public void lockPrice(Menu menu) {
        lockedUnitPrice = menu.calculateUnitPrice(itemName, size, addOnNames);
    }

    /** A real price is never 0 (every size price is more than $0.00), so 0 means "not locked yet". */
    public boolean isLocked() {
        return lockedUnitPrice > 0;
    }

    /** P4 and P5: a locked line uses its own price; a draft line asks the menu. */
    public int getUnitPrice(Menu menu) {
        if (isLocked()) {
            return lockedUnitPrice;
        }
        return menu.calculateUnitPrice(itemName, size, addOnNames);
    }

    /** P2: line price = unit price x quantity. */
    public int getLinePrice(Menu menu) {
        return getUnitPrice(menu) * quantity;
    }

    /** "Oat Milk, Vanilla Syrup", or "" when there are no add-ons. For the screens. */
    public String getAddOnText() {
        String text = "";
        for (int i = 0; i < addOnNames.size(); i++) {
            if (i > 0) {
                text = text + ", ";
            }
            text = text + addOnNames.get(i);
        }
        return text;
    }

    public String getItemName() {
        return itemName;
    }

    public Category getCategory() {
        return category;
    }

    public Size getSize() {
        return size;
    }

    public ArrayList<String> getAddOnNames() {
        return addOnNames;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getLockedUnitPrice() {
        return lockedUnitPrice;
    }
}
