package ui;

import data.DataStore;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import model.*;

/**
 * Customer tab: pick a drink, size, add-ons and quantity, then build and submit the draft order.
 * Every button does: try { change the shop; save; refresh } catch { show the rule's message }.
 */
public class CustomerPanel extends JPanel {
    private CoffeeShop shop;
    private DataStore store;

    // Left side: "Add a drink"
    private JLabel message = new JLabel(" ");
    private JComboBox<String> drinkBox = new JComboBox<>();
    private JPanel sizePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private ArrayList<JRadioButton> sizeButtons = new ArrayList<>();
    private ArrayList<Size> sizeChoices = new ArrayList<>();   // sizeChoices.get(i) is the size of sizeButtons.get(i)
    private JPanel addOnPanel = new JPanel();
    private ArrayList<JCheckBox> addOnBoxes = new ArrayList<>();
    private JTextField quantityField = new JTextField("1", 4);
    private JLabel preview = new JLabel(" ");

    // Right side: "Your order"
    private TitledBorder orderBorder = BorderFactory.createTitledBorder("Your order");
    private DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"Qty", "Drink", "Size", "Add-ons", "Unit", "Line"}, 0);
    private JTable table = new JTable(tableModel);
    private JTextField newQuantityField = new JTextField(4);
    private JLabel totalLabel = new JLabel();

    /** True while refresh() refills the drink list, so the list's own events are ignored. */
    private boolean updating = false;

    public CustomerPanel(CoffeeShop shop, DataStore store) {
        this.shop = shop;
        this.store = store;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        message.setOpaque(true);
        message.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        add(message, BorderLayout.NORTH);
        add(buildAddDrinkPanel(), BorderLayout.WEST);
        add(buildOrderPanel(), BorderLayout.CENTER);

        refresh();
    }

    // ---------------- Building the screen ----------------

    private JPanel buildAddDrinkPanel() {
        // A column of rows, placed at the top (NORTH) so it keeps its natural height.
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBorder(BorderFactory.createTitledBorder("Add a drink"));
        outer.add(panel, BorderLayout.NORTH);

        panel.add(leftRow(new JLabel("Drink")));
        panel.add(leftRow(drinkBox));
        panel.add(leftRow(new JLabel("Size")));
        sizePanel.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(sizePanel);
        panel.add(leftRow(new JLabel("Add-ons")));
        addOnPanel.setLayout(new BoxLayout(addOnPanel, BoxLayout.Y_AXIS));
        panel.add(leftRow(addOnPanel));
        panel.add(leftRow(new JLabel("Quantity")));
        panel.add(leftRow(quantityField));
        panel.add(leftRow(preview));

        JButton addButton = new JButton("Add to order");
        panel.add(leftRow(addButton));

        // "e -> addDrink()" means: when the button is clicked, run addDrink().
        addButton.addActionListener(e -> addDrink());
        drinkBox.addActionListener(e -> {
            if (!updating) {
                rebuildSizes();
                updatePreview();
            }
        });
        quantityField.addActionListener(e -> updatePreview());   // Enter in the box
        return outer;
    }

    private JPanel buildOrderPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(orderBorder);

        table.setDefaultEditor(Object.class, null);   // the table is read-only; use the boxes below to edit
        table.getColumnModel().getColumn(0).setPreferredWidth(40);    // Qty
        table.getColumnModel().getColumn(1).setPreferredWidth(240);   // Drink, room for "(size now unavailable)"
        table.getColumnModel().getColumn(3).setPreferredWidth(180);   // Add-ons
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));

        JPanel editRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton changeButton = new JButton("Change quantity");
        JButton removeButton = new JButton("Remove");
        editRow.add(new JLabel("Selected line: new quantity"));
        editRow.add(newQuantityField);
        editRow.add(changeButton);
        editRow.add(removeButton);
        bottom.add(editRow);

        JPanel submitRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD, 16f));
        JButton submitButton = new JButton("Submit order");
        submitRow.add(totalLabel);
        submitRow.add(submitButton);
        bottom.add(submitRow);

        panel.add(bottom, BorderLayout.SOUTH);

        changeButton.addActionListener(e -> changeQuantity());
        removeButton.addActionListener(e -> removeLine());
        submitButton.addActionListener(e -> submitOrder());
        return panel;
    }

    /** Puts one component in a left-aligned row, so BoxLayout does not stretch or center it. */
    private JPanel leftRow(java.awt.Component component) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
        row.add(component);
        row.setAlignmentX(LEFT_ALIGNMENT);
        return row;
    }

    // ---------------- Refresh (shows the current data) ----------------

    /** Called after every change, and when this tab is opened (staff may have changed the menu). */
    public void refresh() {
        Menu menu = shop.getMenu();

        // Drink list. Unavailable drinks stay in the list with "(unavailable)", so A1 can explain.
        updating = true;
        int oldIndex = drinkBox.getSelectedIndex();
        drinkBox.removeAllItems();
        for (MenuItem item : menu.getItems()) {
            String text = item.getName();
            if (!item.isAvailable()) {
                text = text + " (unavailable)";
            }
            drinkBox.addItem(text);
        }
        if (oldIndex >= 0 && oldIndex < drinkBox.getItemCount()) {
            drinkBox.setSelectedIndex(oldIndex);
        }
        updating = false;

        // Add-on checkboxes (staff may have added one or changed a price). Keep what was checked.
        ArrayList<String> checked = getCheckedAddOns();
        addOnPanel.removeAll();
        addOnBoxes.clear();
        for (AddOn addOn : menu.getAddOns()) {
            JCheckBox box = new JCheckBox(addOn.getName() + " (+" + Money.format(addOn.getPrice()) + ")");
            box.setSelected(checked.contains(addOn.getName()));
            box.addActionListener(e -> updatePreview());
            addOnPanel.add(box);
            addOnBoxes.add(box);
        }

        rebuildSizes();
        refreshDraft();
        updatePreview();
        revalidate();
        repaint();
    }

    /** Shows radio buttons for only the sizes the picked drink has (C1), each with its price. */
    private void rebuildSizes() {
        Size oldSize = getSelectedSize();
        sizePanel.removeAll();
        sizeButtons.clear();
        sizeChoices.clear();

        MenuItem item = getSelectedItem();
        if (item != null) {
            ButtonGroup group = new ButtonGroup();   // only one button in a group can be picked
            for (Size size : item.getSizes()) {
                JRadioButton button = new JRadioButton(size.getLabel() + " – " + Money.format(item.getPrice(size)));
                button.addActionListener(e -> updatePreview());
                group.add(button);
                sizePanel.add(button);
                sizeButtons.add(button);
                sizeChoices.add(size);
                if (size == oldSize) {
                    button.setSelected(true);
                }
            }
            if (getSelectedSize() == null && !sizeButtons.isEmpty()) {
                sizeButtons.get(0).setSelected(true);   // the old size is gone, so pick the first one
            }
        }
        sizePanel.revalidate();
        sizePanel.repaint();
    }

    /** The draft table, the total, and the draft number in the title. */
    private void refreshDraft() {
        Menu menu = shop.getMenu();
        Order draft = shop.getDraft();
        orderBorder.setTitle("Your order (draft #" + draft.getNumber() + ")");

        tableModel.setRowCount(0);
        for (OrderLine line : draft.getLines()) {
            String drink = line.getItemName();
            MenuItem item = menu.findItem(line.getItemName());
            if (!item.isAvailable()) {
                drink = drink + " (now unavailable)";        // A2: warn before Submit
            } else if (!item.hasSize(line.getSize())) {
                drink = drink + " (size now unavailable)";
            }
            tableModel.addRow(new Object[] {
                line.getQuantity(), drink, line.getSize().getLabel(), line.getAddOnText(),
                Money.format(line.getUnitPrice(menu)), Money.format(line.getLinePrice(menu))
            });
        }
        totalLabel.setText("Total: " + Money.format(draft.getTotal(menu)));
    }

    /** "Price: $5.10 each → $10.20" under the quantity box. */
    private void updatePreview() {
        MenuItem item = getSelectedItem();
        Size size = getSelectedSize();
        if (item == null || size == null) {
            preview.setText(" ");
            return;
        }
        int unit = shop.getMenu().calculateUnitPrice(item.getName(), size, getCheckedAddOns());
        String text = "Price: " + Money.format(unit) + " each";
        try {
            int qty = Integer.parseInt(quantityField.getText().trim());
            if (qty >= 1 && qty <= 20) {
                text = text + " → " + Money.format(unit * qty);
            }
        } catch (NumberFormatException e) {
            // Not a whole number yet: show only the price each. "Add to order" will show the error.
        }
        preview.setText(text);
    }

    // ---------------- Buttons ----------------

    private void addDrink() {
        try {
            MenuItem item = getSelectedItem();
            if (item == null) {
                throw new IllegalArgumentException("Pick a drink first.");
            }
            int qty = readQuantity(quantityField.getText());
            shop.getDraft().addLine(shop.getMenu(), item.getName(), getSelectedSize(), getCheckedAddOns(), qty);
            store.save(shop);
            showSuccess("Added " + qty + " × " + item.getName() + ".");
            for (JCheckBox box : addOnBoxes) {
                box.setSelected(false);
            }
            quantityField.setText("1");
            refresh();
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    private void changeQuantity() {
        try {
            int row = getSelectedRow();
            int qty = readQuantity(newQuantityField.getText());
            shop.getDraft().changeQuantity(row, qty);
            store.save(shop);
            showSuccess("Quantity changed to " + qty + ".");
            newQuantityField.setText("");
            refresh();
            table.setRowSelectionInterval(row, row);
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    private void removeLine() {
        try {
            int row = getSelectedRow();
            shop.getDraft().removeLine(row);
            store.save(shop);
            showSuccess("Line removed.");
            refresh();
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    private void submitOrder() {
        try {
            int number = shop.getDraft().getNumber();
            shop.submitDraft();
            store.save(shop);
            showSuccess("Order #" + number + " submitted. Status: SUBMITTED.");
            refresh();
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    // ---------------- Small helpers ----------------

    /** I2: text that is not a whole number gets the same message as Q1. */
    private int readQuantity(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Quantity must be from 1 to 20.");
        }
    }

    private int getSelectedRow() {
        int row = table.getSelectedRow();
        if (row == -1) {
            throw new IllegalArgumentException("Select a line first.");
        }
        return row;
    }

    /** The drink picked in the list, or null. The list has the same order as menu.getItems(). */
    private MenuItem getSelectedItem() {
        int index = drinkBox.getSelectedIndex();
        if (index == -1) {
            return null;
        }
        return shop.getMenu().getItems().get(index);
    }

    /** The size whose radio button is picked, or null. */
    private Size getSelectedSize() {
        for (int i = 0; i < sizeButtons.size(); i++) {
            if (sizeButtons.get(i).isSelected()) {
                return sizeChoices.get(i);
            }
        }
        return null;
    }

    /** Names of the checked add-ons. addOnBoxes has the same order as menu.getAddOns(). */
    private ArrayList<String> getCheckedAddOns() {
        ArrayList<String> names = new ArrayList<>();
        for (int i = 0; i < addOnBoxes.size(); i++) {
            if (addOnBoxes.get(i).isSelected()) {
                names.add(shop.getMenu().getAddOns().get(i).getName());
            }
        }
        return names;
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
