package ui;

import data.DataStore;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.*;

/**
 * Staff tab: the order queue (filter, find, Mark Preparing, Mark Ready, receipt) and the sales summary.
 * There are no edit buttons here, because submitted orders cannot be changed (O4).
 */
public class StaffPanel extends JPanel {
    private CoffeeShop shop;
    private DataStore store;

    private JLabel message = new JLabel(" ");
    private JComboBox<String> filterBox = new JComboBox<>(new String[] {"All", "Submitted", "Preparing", "Ready"});
    private JTextField findField = new JTextField(6);
    private DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"Order #", "Status", "Drinks", "Total"}, 0);
    private JTable table = new JTable(tableModel);
    private ArrayList<Order> shown = new ArrayList<>();   // shown.get(row) is the order in that table row

    private JLabel completedLabel = new JLabel();
    private JLabel salesLabel = new JLabel();

    public StaffPanel(CoffeeShop shop, DataStore store) {
        this.shop = shop;
        this.store = store;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        message.setOpaque(true);
        message.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        add(message, BorderLayout.NORTH);
        add(buildQueuePanel(), BorderLayout.CENTER);
        add(buildSummaryPanel(), BorderLayout.EAST);

        refresh();
    }

    // ---------------- Building the screen ----------------

    private JPanel buildQueuePanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Order queue"));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton findButton = new JButton("Find");
        top.add(new JLabel("Show:"));
        top.add(filterBox);
        top.add(new JLabel("    Find order #"));
        top.add(findField);
        top.add(findButton);
        panel.add(top, BorderLayout.NORTH);

        table.setDefaultEditor(Object.class, null);   // read-only
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton preparingButton = new JButton("Mark Preparing");
        JButton readyButton = new JButton("Mark Ready");
        JButton receiptButton = new JButton("View receipt");
        buttons.add(preparingButton);
        buttons.add(readyButton);
        buttons.add(receiptButton);
        buttons.add(new JLabel("Click a row to select it. A Submitted order can go straight to Ready."));
        panel.add(buttons, BorderLayout.SOUTH);

        filterBox.addActionListener(e -> refresh());
        findButton.addActionListener(e -> findOrder());
        findField.addActionListener(e -> findOrder());   // Enter in the box
        preparingButton.addActionListener(e -> markStatus(OrderStatus.PREPARING));
        readyButton.addActionListener(e -> markStatus(OrderStatus.READY));
        receiptButton.addActionListener(e -> showReceipt());
        return panel;
    }

    private JPanel buildSummaryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Sales summary"));

        JPanel grid = new JPanel(new GridLayout(4, 1, 5, 5));
        completedLabel.setFont(completedLabel.getFont().deriveFont(Font.BOLD, 14f));
        salesLabel.setFont(salesLabel.getFont().deriveFont(Font.BOLD, 14f));
        grid.add(completedLabel);
        grid.add(salesLabel);
        grid.add(new JLabel("Counted fresh from the READY orders every time."));
        JButton refreshButton = new JButton("Refresh summary");
        grid.add(refreshButton);
        panel.add(grid, BorderLayout.NORTH);

        refreshButton.addActionListener(e -> refresh());
        return panel;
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
                "#" + order.getNumber(), order.getStatus(), drinksText(order), Money.format(order.getTotal(shop.getMenu()))
            });
        }
        selectOrder(selectedNumber);

        // R1, R2: asked fresh from the shop each time, never kept in a field here.
        completedLabel.setText("Completed orders (READY): " + shop.countCompleted());
        salesLabel.setText("Sales total: " + Money.format(shop.getSalesTotal()));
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
            showSuccess("Order #" + order.getNumber() + " is now " + target + ".");
            refresh();
        } catch (RuntimeException e) {
            showError(e.getMessage());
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
            showSuccess("Found order #" + order.getNumber() + " (" + order.getStatus() + ").");
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    private void showReceipt() {
        try {
            Order order = getSelectedOrder();
            JTextArea area = new JTextArea(order.buildReceipt(shop.getMenu()));
            area.setEditable(false);
            area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            JOptionPane.showMessageDialog(this, area, "Receipt – Order #" + order.getNumber(),
                    JOptionPane.PLAIN_MESSAGE);
        } catch (RuntimeException e) {
            showError(e.getMessage());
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

    private void showError(String text) {
        message.setText(text);
        message.setForeground(new Color(150, 20, 20));
        message.setBackground(new Color(253, 232, 232));
    }

    private void showSuccess(String text) {
        message.setText(text);
        message.setForeground(new Color(30, 100, 40));
        message.setBackground(new Color(232, 245, 233));
    }
}
