package model;

import java.util.ArrayList;

/**
 * The whole shop: menu, the one draft, the order queue, and the sales summary.
 * The screens talk only to this class.
 */
public class CoffeeShop {
    private Menu menu;
    private Order draft;                // the one current draft (O1)
    private ArrayList<Order> orders;    // submitted orders only (O5)
    private int nextOrderNumber;        // never goes down, so a number is never reused (O2)

    /** A new shop with no orders. */
    public CoffeeShop(Menu menu) {
        this.menu = menu;
        this.orders = new ArrayList<>();
        this.nextOrderNumber = 1001;
        startNewDraft();
    }

    /** Load constructor, used only by DataStore. */
    public CoffeeShop(Menu menu, ArrayList<Order> orders, Order draft, int nextOrderNumber) {
        this.menu = menu;
        this.orders = orders;
        this.draft = draft;
        this.nextOrderNumber = nextOrderNumber;
    }

    /** O1, O2, O3: one draft, numbered when it is created. */
    private void startNewDraft() {
        draft = new Order(nextOrderNumber);
        nextOrderNumber++;
    }

    /** Submits the draft, puts it in the queue, and starts a new empty draft. */
    public void submitDraft() {
        draft.submit(menu);   // throws if the draft breaks a rule; then nothing below runs
        orders.add(draft);
        startNewDraft();
    }

    /**
     * M10: a drink cannot be removed while the draft uses it, because a draft line
     * still asks the menu for its price (P4). Submitted orders do not matter here:
     * they keep their own copy of the name and the agreed price (P5).
     */
    public void checkCanRemove(String itemName) {
        MenuItem item = menu.findItem(itemName);   // throws if there is no such drink
        for (OrderLine line : draft.getLines()) {
            if (line.getItemName().equalsIgnoreCase(item.getName())) {
                throw new IllegalStateException("Cannot remove " + item.getName()
                        + ": it is in the current order. Remove it from the order first.");
            }
        }
    }

    /** F22: removes a drink from the menu, if M10 allows it. */
    public void removeItem(String itemName) {
        checkCanRemove(itemName);
        menu.removeItem(itemName);
    }

    /** O5: searches submitted orders only, so the draft cannot be found. */
    public Order findOrder(int number) {
        for (Order order : orders) {
            if (order.getNumber() == number) {
                return order;
            }
        }
        throw new IllegalArgumentException("No order with number " + number + ".");
    }

    /** The orders with this status. null means all submitted orders. */
    public ArrayList<Order> filterByStatus(OrderStatus status) {
        ArrayList<Order> result = new ArrayList<>();
        for (Order order : orders) {
            if (status == null || order.getStatus() == status) {
                result.add(order);
            }
        }
        return result;
    }

    /** S2: staff pick PREPARING or READY. */
    public void changeOrderStatus(int number, OrderStatus target) {
        findOrder(number).moveTo(target);
    }

    /** R1, R2: counted fresh every time from the list. */
    public int countCompleted() {
        int count = 0;
        for (Order order : orders) {
            if (order.getStatus() == OrderStatus.READY) {
                count++;
            }
        }
        return count;
    }

    /** R1, R2, R3: the total of READY orders. Their prices are locked, so menu changes do not matter. */
    public int getSalesTotal() {
        int total = 0;
        for (Order order : orders) {
            if (order.getStatus() == OrderStatus.READY) {
                total += order.getTotal(menu);
            }
        }
        return total;
    }

    public Menu getMenu() {
        return menu;
    }

    public Order getDraft() {
        return draft;
    }

    public ArrayList<Order> getOrders() {
        return orders;
    }

    public int getNextOrderNumber() {
        return nextOrderNumber;
    }
}
