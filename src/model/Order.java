package model;

import java.util.ArrayList;

/**
 * One customer order with its lines and status.
 * It checks the edit rules (O4), the submit rules (E1, A2, P5) and the status rules (S2-S6).
 */
public class Order {
    private int number;
    private OrderStatus status;
    private ArrayList<OrderLine> lines;

    /** A new, empty draft (O3: it gets its number now). */
    public Order(int number) {
        this.number = number;
        this.status = OrderStatus.DRAFT;
        this.lines = new ArrayList<>();
    }

    /** Load constructor, used only by DataStore. */
    public Order(int number, OrderStatus status) {
        this.number = number;
        this.status = status;
        this.lines = new ArrayList<>();
    }

    /** Adds a drink line to the draft (O4, A1, C1-C3, Q1). */
    public void addLine(Menu menu, String itemName, Size size, ArrayList<String> addOnNames, int qty) {
        requireDraft();
        MenuItem item = menu.findItem(itemName);
        if (!item.isAvailable()) {
            throw new IllegalArgumentException("Sorry, " + item.getName() + " is not available right now.");
        }
        menu.checkCombination(item, size, addOnNames);
        lines.add(new OrderLine(item.getName(), item.getCategory(), size, addOnNames, qty));
    }

    /**
     * F20: changes the size, add-ons and quantity of a line that is already in the draft.
     * The drink stays the same. It uses the same rules and messages as addLine (O4, A1, C1-C4, Q1).
     * The old line is replaced only after every check passed, so a failed change changes nothing.
     */
    public void changeLine(Menu menu, int index, Size size, ArrayList<String> addOnNames, int qty) {
        requireDraft();
        OrderLine oldLine = lines.get(index);
        MenuItem item = menu.findItem(oldLine.getItemName());
        if (!item.isAvailable()) {
            throw new IllegalArgumentException("Sorry, " + item.getName() + " is not available right now.");
        }
        menu.checkCombination(item, size, addOnNames);
        OrderLine newLine = new OrderLine(item.getName(), item.getCategory(), size, addOnNames, qty);   // checks Q1
        lines.set(index, newLine);
    }

    /** O4, Q1 */
    public void changeQuantity(int index, int qty) {
        requireDraft();
        lines.get(index).setQuantity(qty);
    }

    /** O4 */
    public void removeLine(int index) {
        requireDraft();
        lines.remove(index);
    }

    /** Used only by DataStore. Adds with no checks. */
    public void addLoadedLine(OrderLine line) {
        lines.add(line);
    }

    /** P3: total = sum of the line prices. No tax. */
    public int getTotal(Menu menu) {
        int total = 0;
        for (OrderLine line : lines) {
            total += line.getLinePrice(menu);
        }
        return total;
    }

    /** Submits the draft: checks it, locks every price, and sets SUBMITTED. */
    public void submit(Menu menu) {
        if (status != OrderStatus.DRAFT) {
            throw new IllegalStateException("This order is already submitted.");             // O4
        }
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("Add at least one drink before you submit."); // E1
        }
        // A2: check every line again, because staff may have changed the menu.
        for (OrderLine line : lines) {
            MenuItem item = menu.findItem(line.getItemName());
            if (!item.isAvailable()) {
                throw new IllegalArgumentException("Cannot submit: " + item.getName()
                        + " is no longer available. Remove it first.");
            }
            if (!item.hasSize(line.getSize())) {
                throw new IllegalArgumentException("Cannot submit: " + line.getSize().getLabel() + " "
                        + item.getName() + " is no longer available. Remove it first.");
            }
            for (String addOnName : line.getAddOnNames()) {   // C4: staff may have stopped an add-on
                if (!item.allowsAddOn(addOnName)) {
                    throw new IllegalArgumentException("Cannot submit: " + item.getName() + " can no longer have "
                            + addOnName + ". Remove it first.");
                }
            }
        }
        // P5: lock only after every check passed, so a failed submit changes nothing.
        for (OrderLine line : lines) {
            line.lockPrice(menu);
        }
        status = OrderStatus.SUBMITTED;
    }

    /** Staff move the order to PREPARING or READY. The checks run in this order (S2-S6). */
    public void moveTo(OrderStatus target) {
        if (status == OrderStatus.DRAFT) {
            throw new IllegalStateException("Submit the order first.");                       // S6
        }
        if (status == OrderStatus.READY) {
            throw new IllegalStateException("Order is already ready.");                       // S5
        }
        if (target == status) {
            throw new IllegalStateException("Order is already " + status.name().toLowerCase() + "."); // S3
        }
        if (target.ordinal() < status.ordinal()) {
            throw new IllegalStateException("Cannot go back.");                               // S4
        }
        status = target;   // SUBMITTED -> READY is allowed (S2)
    }

    /** The receipt text (F15). The fixed widths line the prices up in a column. */
    public String buildReceipt(Menu menu) {
        String dashes = "----------------------------------\n";
        String text = "           COFFEE SHOP\n";
        text += "Order #" + number + "   Status: " + status + "\n";
        text += dashes;
        for (OrderLine line : lines) {
            String left = line.getQuantity() + " x " + line.getItemName() + " (" + line.getSize().getLabel() + ")";
            if (left.length() > 24) {   // a long name gets its own line, so the prices stay in one column
                text += left + "\n";
                left = "";
            }
            text += String.format("%-24s%10s%n", left, Money.format(line.getLinePrice(menu)));
            for (String addOn : line.getAddOnNames()) {
                text += "    + " + addOn + "\n";
            }
            text += "    " + Money.format(line.getUnitPrice(menu)) + " each\n";
        }
        text += dashes;
        text += String.format("%-24s%10s%n", "TOTAL", Money.format(getTotal(menu)));
        return text;
    }

    /** O4: only a draft can be changed. */
    private void requireDraft() {
        if (status != OrderStatus.DRAFT) {
            throw new IllegalStateException("This order is submitted and cannot be changed.");
        }
    }

    public int getNumber() {
        return number;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public ArrayList<OrderLine> getLines() {
        return lines;
    }
}
