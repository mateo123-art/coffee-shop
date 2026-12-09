package ui;

import data.DataStore;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.*;

/**
 * Staff tab: the order queue (filter, find, Mark Preparing, Mark Ready, receipt), the sales summary,
 * and how many of each drink were sold (F21).
 * There are no edit buttons here, because submitted orders cannot be changed (O4).
 */
public class StaffPanel extends JPanel {
    private CoffeeShop shop;
    private DataStore store;

    private MessageBar message = new MessageBar();
    private JComboBox<String> filterBox = new RoundComboBox<>(new String[] {"All", "Submitted", "Preparing", "Ready"});
    private JTextField findField = new RoundTextField(6);
    private DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"Order #", "Status", "Drinks", "Total"}, 0);
    private SoftTable table = new SoftTable(tableModel, "No orders here.");
    private ArrayList<Order> shown = new ArrayList<>();   // shown.get(row) is the order in that table row

    private JLabel completedLabel = new JLabel();
    private JLabel salesLabel = new JLabel();
    private DefaultTableModel soldModel = new DefaultTableModel(new String[] {"Drink", "Sold"}, 0);
    private SoftTable soldTable = new SoftTable(soldModel, "Nothing sold yet.");

    public StaffPanel(CoffeeShop shop, DataStore store) {
        this.shop = shop;
        this.store = store;
        setLayout(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(6, 24, 24, 24));

        add(Style.pageHeader("Orders", message), BorderLayout.NORTH);
        add(buildQueuePanel(), BorderLayout.CENTER);
        add(buildSummaryPanel(), BorderLayout.EAST);

        refresh();
        Style.seeThrough(this);
    }

    // ---------------- Building the screen ----------------

    private JPanel buildQueuePanel() {
        JPanel queue = new JPanel(new BorderLayout(0, 8));

        JPanel top = Style.row();
        JButton findButton = new RoundButton("Find");
        top.add(Style.hint("Show"));
        top.add(filterBox);
        top.add(Style.hint("    Find order #"));
        top.add(findField);
        top.add(findButton);
        queue.add(top, BorderLayout.NORTH);
        queue.add(table.inScrollPane(), BorderLayout.CENTER);
        table.setColumnWidths(80, 100, 480, 90);

        JPanel buttons = Style.row();
        JButton preparingButton = new RoundButton("Mark Preparing");
        JButton readyButton = new RoundButton("Mark Ready");
        JButton receiptButton = new RoundButton("View receipt");
        buttons.add(preparingButton);
        buttons.add(readyButton);
        buttons.add(receiptButton);
        buttons.add(Style.hint("  A Submitted order can go straight to Ready."));
        queue.add(buttons, BorderLayout.SOUTH);

        JPanel panel = Style.card("Order queue");
        panel.add(queue, BorderLayout.CENTER);

        filterBox.addActionListener(e -> refresh());
        findButton.addActionListener(e -> findOrder());
        findField.addActionListener(e -> findOrder());   // Enter in the box
        preparingButton.addActionListener(e -> markStatus(OrderStatus.PREPARING));
        readyButton.addActionListener(e -> markStatus(OrderStatus.READY));
        receiptButton.addActionListener(e -> showReceipt());
        return panel;
    }

    private JPanel buildSummaryPanel() {
        JPanel panel = Style.card("Sales summary");

        JPanel grid = new JPanel(new GridLayout(6, 1, 0, 4));
        completedLabel.setFont(Style.BIG);
        salesLabel.setFont(Style.BIG);
        grid.add(Style.hint("Completed orders"));
        grid.add(completedLabel);
        grid.add(Style.hint("Sales total (all Ready orders)"));   // orders have no date, so not "today"
        grid.add(salesLabel);
        grid.add(Style.hint("Orders have no date."));
        JButton refreshButton = new RoundButton("Refresh summary");
        grid.add(refreshButton);
        panel.add(grid, BorderLayout.CENTER);
        // F21: how many of each drink were sold. It fills the space under the summary.
        JPanel soldCard = Style.card("Drinks sold (Ready orders)");
        soldCard.add(soldTable.inScrollPane(), BorderLayout.CENTER);
        soldTable.setColumnWidths(200, 50);

        JPanel holder = new JPanel(new BorderLayout(0, 16));   // the summary keeps its natural height
        holder.add(panel, BorderLayout.NORTH);
        holder.add(soldCard, BorderLayout.CENTER);
        holder.setPreferredSize(new java.awt.Dimension(300, 0));

        refreshButton.addActionListener(e -> refresh());
        return holder;
    }

    /** Removes an old message. Called when the user opens another page. */
    public void clearMessage() {
        message.clear();
    }

    // ---------------- Refresh ----------------

    /** Refills the table with the filtered orders, keeps the selected order selected, and updates the summary. */
    public void refresh() {
        int selectedNumber = -1;
        int row = table.getSelectedRow();
        if (row != -1) {
            selectedNumber = shown.get(row).getNumber();
        }

        shown = shop.filterByStatus(getFilterStatus());
        tableModel.setRowCount(0);
        for (Order order : shown) {
            tableModel.addRow(new Object[] {
                "#" + order.getNumber(), Style.words(order.getStatus()), drinksText(order), Money.format(order.getTotal(shop.getMenu()))
            });
        }
        selectOrder(selectedNumber);

        // R1, R2: asked fresh from the shop each time, never kept in a field here.
        completedLabel.setText("" + shop.countCompleted());
        salesLabel.setText(Money.format(shop.getSalesTotal()));

        // F21: most sold first (the model sorts the list).
        soldModel.setRowCount(0);
        for (DrinkCount drink : shop.getDrinksSold()) {
            soldModel.addRow(new Object[] {drink.getName(), drink.getCount()});
        }
    }

    /** "All" -> null (every order), otherwise the status picked in the list. */
    private OrderStatus getFilterStatus() {
        String picked = (String) filterBox.getSelectedItem();
        if (picked.equals("Submitted")) {
            return OrderStatus.SUBMITTED;
        } else if (picked.equals("Preparing")) {
            return OrderStatus.PREPARING;
        } else if (picked.equals("Ready")) {
            return OrderStatus.READY;
        }
        return null;
    }

    /** "2× Latte, 1× Espresso" for the Drinks column. */
    private String drinksText(Order order) {
        String text = "";
        for (OrderLine line : order.getLines()) {
            if (!text.isEmpty()) {
                text = text + ", ";
            }
            text = text + line.getQuantity() + "× " + line.getItemName();
        }
        return text;
    }

    /** Selects the table row of this order number, if it is shown. */
    private void selectOrder(int number) {
        for (int i = 0; i < shown.size(); i++) {
            if (shown.get(i).getNumber() == number) {
                table.setRowSelectionInterval(i, i);
                table.scrollRectToVisible(table.getCellRect(i, 0, true));
            }
        }
    }

    // ---------------- Buttons ----------------

    private void markStatus(OrderStatus target) {
        try {
            Order order = getSelectedOrder();
            shop.changeOrderStatus(order.getNumber(), target);
            store.save(shop);
            message.showSuccess("Order #" + order.getNumber() + " is now " + Style.words(target) + ".");
            refresh();
        } catch (RuntimeException e) {
            message.showError(e.getMessage());
        }
    }

    private void findOrder() {
        try {
            int number;
            try {
                number = Integer.parseInt(findField.getText().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Please enter a number.");
            }
            Order order = shop.findOrder(number);   // throws "No order with number N." (also for the draft, O5)
            filterBox.setSelectedIndex(0);           // show All, so the found order is in the table
            refresh();
            selectOrder(order.getNumber());
            message.showSuccess("Found order #" + order.getNumber() + " (" + Style.words(order.getStatus()) + ").");
        } catch (RuntimeException e) {
            message.showError(e.getMessage());
        }
    }

    private void showReceipt() {
        try {
            Order order = getSelectedOrder();
            JTextArea area = new JTextArea(order.buildReceipt(shop.getMenu()));
            area.setEditable(false);
            area.setFont(new Font("Menlo", Font.PLAIN, 13));   // the Mac's fixed-width font, so prices line up
            area.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            Style.ask(this, area, "Receipt – Order #" + order.getNumber(), "Close");
        } catch (RuntimeException e) {
            message.showError(e.getMessage());
        }
    }

    /** I3: the buttons need a selected order. */
    private Order getSelectedOrder() {
        int row = table.getSelectedRow();
        if (row == -1) {
            throw new IllegalArgumentException("Select an order first.");
        }
        return shown.get(row);
    }
}
