package ui;

import data.DataStore;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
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
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.*;

/**
 * Customer tab: pick a drink, size, add-ons and quantity, then build and submit the draft order.
 * Only the sizes and add-ons the picked drink can have are shown (C1, C4).
 * Every button does: try { change the shop; save; refresh } catch { show the rule's message }.
 * F20: select a line and click Edit. The left side shows that line's choices, and the main
 * button becomes "Save changes". Order.changeLine checks the rules, the same as adding.
 */
public class CustomerPanel extends JPanel {
    private CoffeeShop shop;
    private DataStore store;

    private MessageBar message = new MessageBar();

    // Left side: "Add a drink"
    private JTextField searchField = new RoundTextField(0);
    private JComboBox<String> typeBox = Style.typeBox();
    private JLabel typePicture = new JLabel();   // the picture of the picked drink's type, next to typeBox
    private JComboBox<String> drinkBox = new RoundComboBox<>();
    private ArrayList<MenuItem> shownDrinks = new ArrayList<>();   // shownDrinks.get(i) is choice i of drinkBox
    private JPanel sizePanel = new JPanel();
    private ArrayList<JRadioButton> sizeButtons = new ArrayList<>();
    private ArrayList<Size> sizeChoices = new ArrayList<>();       // sizeChoices.get(i) is the size of sizeButtons.get(i)
    private JPanel addOnPanel = new JPanel();
    private ArrayList<JCheckBox> addOnBoxes = new ArrayList<>();
    private ArrayList<String> addOnChoices = new ArrayList<>();    // addOnChoices.get(i) is the name of addOnBoxes.get(i)
    private JTextField quantityField = new RoundTextField("1", 4);
    private JLabel preview = Style.hint(" ");
    private JLabel leftTitle = new JLabel("Add a drink");
    private RoundButton addButton = new RoundButton("Add to order");
    private RoundButton cancelButton = new RoundButton("Cancel");

    // Right side: "Your order"
    private JLabel orderTitle = new JLabel("Your order");
    private DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"Qty", "Drink", "Size", "Add-ons", "Unit", "Line"}, 0);
    private SoftTable table = new SoftTable(tableModel, "No drinks yet. Pick one on the left.");
    private JTextField newQuantityField = new RoundTextField(4);
    private JLabel totalLabel = new JLabel();

    /** The name of the picked drink, so it stays picked when staff remove another drink. */
    private String pickedName = null;

    /** F20: the row of the draft line being edited, or -1 when the left side adds a new drink. */
    private int editingRow = -1;

    /** True while refresh() refills the drink list, so the list's own events are ignored. */
    private boolean updating = false;

    public CustomerPanel(CoffeeShop shop, DataStore store) {
        this.shop = shop;
        this.store = store;
        setLayout(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(6, 24, 24, 24));

        add(Style.pageHeader("New order", message), BorderLayout.NORTH);
        add(buildAddDrinkPanel(), BorderLayout.WEST);
        add(buildOrderPanel(), BorderLayout.CENTER);

        refresh();
    }

    // ---------------- Building the screen ----------------

    private JPanel buildAddDrinkPanel() {
        // A column of rows, placed at the top (NORTH) of the card so it keeps its natural height.
        JPanel column = new JPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        sizePanel.setLayout(new BoxLayout(sizePanel, BoxLayout.Y_AXIS));
        addOnPanel.setLayout(new BoxLayout(addOnPanel, BoxLayout.Y_AXIS));

        drinkBox.setPreferredSize(new java.awt.Dimension(236, 30));   // fixed, so long names do not make the card jump
        typeBox.setPreferredSize(new java.awt.Dimension(236, 30));
        searchField.setPreferredSize(new java.awt.Dimension(236, 30));
        column.add(leftRow(Style.hint("Search")));
        column.add(leftRow(searchField));
        column.add(leftRow(Style.hint("Type")));
        JPanel typeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        typeRow.add(typeBox);
        typePicture.setPreferredSize(new java.awt.Dimension(40, 30));   // fixed, so the row does not jump
        typePicture.setHorizontalAlignment(JLabel.CENTER);
        typeRow.add(typePicture);
        column.add(leftRow(typeRow));
        column.add(leftRow(Style.hint("Drink")));
        column.add(leftRow(drinkBox));
        column.add(gap());
        column.add(leftRow(Style.hint("Size")));
        column.add(leftRow(sizePanel));
        column.add(gap());
        column.add(leftRow(Style.hint("Add-ons")));
        column.add(leftRow(addOnPanel));
        column.add(gap());
        column.add(leftRow(Style.hint("Quantity")));
        column.add(leftRow(quantityField));
        column.add(leftRow(preview));
        column.add(gap());

        addButton.setPrimary(true);
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttonRow.add(addButton);
        buttonRow.add(cancelButton);
        cancelButton.setVisible(false);   // only shown while editing a line (F20)
        buttonRow.setAlignmentX(LEFT_ALIGNMENT);
        column.add(buttonRow);

        JPanel card = Style.card(leftTitle);
        Style.addToTop(card, column);

        // "e -> addOrSave()" means: when the button is clicked, run addOrSave().
        addButton.addActionListener(e -> addOrSave());
        cancelButton.addActionListener(e -> {
            stopEditing();
            message.clear();
        });
        drinkBox.addActionListener(e -> {
            if (!updating) {
                rebuildChoices();   // a new drink: show its own sizes and add-ons right away
                updatePreview();
            }
        });
        quantityField.addActionListener(e -> addOrSave());         // Enter in the box
        newQuantityField.addActionListener(e -> changeQuantity());
        Style.onTyping(quantityField, () -> updatePreview());
        Style.onTyping(searchField, () -> showDrinks());
        typeBox.addActionListener(e -> showDrinks());
        return card;
    }

    private JPanel buildOrderPanel() {
        JPanel card = Style.card(orderTitle);
        card.add(table.inScrollPane(), BorderLayout.CENTER);
        table.setColumnWidths(45, 300, 75, 220, 70, 70);

        JPanel editRow = Style.row();
        JButton changeButton = new RoundButton("Change quantity");
        JButton editButton = new RoundButton("Edit");
        JButton removeButton = new RoundButton("Remove");
        editRow.add(Style.hint("Selected line:"));
        editRow.add(newQuantityField);
        editRow.add(changeButton);
        editRow.add(editButton);
        editRow.add(removeButton);

        JPanel submitRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        totalLabel.setFont(Style.BIG);
        RoundButton submitButton = new RoundButton("Submit order");
        submitButton.setPrimary(true);
        submitRow.add(totalLabel);
        submitRow.add(submitButton);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(editRow, BorderLayout.WEST);
        bottom.add(submitRow, BorderLayout.EAST);
        card.add(bottom, BorderLayout.SOUTH);

        changeButton.addActionListener(e -> changeQuantity());
        editButton.addActionListener(e -> startEditing());
        removeButton.addActionListener(e -> removeLine());
        submitButton.addActionListener(e -> submitOrder());
        return card;
    }

    /** Puts one component in a left-aligned row, so BoxLayout does not stretch or center it. */
    private JPanel leftRow(Component component) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
        row.add(component);
        row.setAlignmentX(LEFT_ALIGNMENT);
        return row;
    }

    /** A little empty space between groups. */
    private JPanel gap() {
        JPanel gap = new JPanel();
        gap.setPreferredSize(new java.awt.Dimension(1, 8));
        gap.setAlignmentX(LEFT_ALIGNMENT);
        return gap;
    }

    /** Removes an old message. Called when the user opens another page. */
    public void clearMessage() {
        message.clear();
    }

    // ---------------- Refresh (shows the current data) ----------------

    /** Called after every change, and when this tab is opened (staff may have changed the menu). */
    public void refresh() {
        refreshDraft();
        showDrinks();
    }

    /** Fills the drink list with the drinks that fit the search and the type. */
    private void showDrinks() {
        // Unavailable drinks stay in the list with "(unavailable)", so A1 can explain.
        updating = true;
        shownDrinks = shop.getMenu().searchItems(searchField.getText(), Style.pickedType(typeBox));
        drinkBox.removeAllItems();
        int pickedIndex = 0;
        for (int i = 0; i < shownDrinks.size(); i++) {
            MenuItem item = shownDrinks.get(i);
            String text = item.getName();
            if (!item.isAvailable()) {
                text = text + " (unavailable)";
            }
            drinkBox.addItem(text);
            if (item.getName().equals(pickedName)) {
                pickedIndex = i;   // keep the same drink picked
            }
        }
        if (!shownDrinks.isEmpty()) {
            drinkBox.setSelectedIndex(pickedIndex);
        }
        updating = false;

        rebuildChoices();
        updatePreview();
    }

    /**
     * Shows radio buttons for only the sizes the picked drink has (C1),
     * and checkboxes for only the add-ons it can have (C4). Keeps what was picked if it is still there.
     */
    private void rebuildChoices() {
        Size oldSize = getSelectedSize();
        ArrayList<String> oldChecked = getCheckedAddOns();
        sizePanel.removeAll();
        sizeButtons.clear();
        sizeChoices.clear();
        addOnPanel.removeAll();
        addOnBoxes.clear();
        addOnChoices.clear();

        MenuItem item = getSelectedItem();
        typePicture.setIcon(null);
        if (item != null) {
            pickedName = item.getName();
            typePicture.setIcon(Picture.forCategory(item.getCategory(), 30));   // null for OTHER = no picture
            typePicture.setToolTipText(Style.words(item.getCategory()));
            ButtonGroup group = new ButtonGroup();   // only one button in a group can be picked
            for (Size size : item.getSizes()) {
                JRadioButton button = new JRadioButton(size.getLabel() + "  " + Money.format(item.getPrice(size)));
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

            for (AddOn addOn : shop.getMenu().getAddOns()) {
                if (item.allowsAddOn(addOn.getName())) {
                    JCheckBox box = new JCheckBox(addOn.getName() + "  +" + Money.format(addOn.getPrice()));
                    box.setSelected(oldChecked.contains(addOn.getName()));
                    box.addActionListener(e -> updatePreview());
                    addOnPanel.add(box);
                    addOnBoxes.add(box);
                    addOnChoices.add(addOn.getName());
                }
            }
            if (addOnBoxes.isEmpty()) {
                addOnPanel.add(Style.hint("None for this drink"));
            }
        }
        Style.seeThrough(this);
        revalidate();
        repaint();
    }

    /** The draft table, the total, and the draft number in the title. */
    private void refreshDraft() {
        Menu menu = shop.getMenu();
        Order draft = shop.getDraft();
        orderTitle.setText("Your order (draft #" + draft.getNumber() + ")");

        tableModel.setRowCount(0);
        for (OrderLine line : draft.getLines()) {
            tableModel.addRow(new Object[] {
                line.getQuantity(), drinkText(line), line.getSize().getLabel(), line.getAddOnText(),
                Money.format(line.getUnitPrice(menu)), Money.format(line.getLinePrice(menu))
            });
        }
        totalLabel.setText("Total: " + Money.format(draft.getTotal(menu)));
    }

    /** The drink name, with a warning if staff changed the menu since it was added (A2, C4). */
    private String drinkText(OrderLine line) {
        MenuItem item = shop.getMenu().findItem(line.getItemName());
        if (!item.isAvailable()) {
            return line.getItemName() + " (now unavailable)";
        }
        if (!item.hasSize(line.getSize())) {
            return line.getItemName() + " (size now unavailable)";
        }
        for (String addOnName : line.getAddOnNames()) {
            if (!item.allowsAddOn(addOnName)) {
                return line.getItemName() + " (" + addOnName + " now unavailable)";
            }
        }
        return line.getItemName();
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

    /** The main button on the left: "Add to order", or "Save changes" while editing a line (F20). */
    private void addOrSave() {
        if (editingRow == -1) {
            addDrink();
        } else {
            saveChanges();
        }
    }

    /**
     * F20: fills the left side with the selected line's drink, size, add-ons and quantity.
     * The drink cannot change while editing, so the search, type and drink lists are turned off.
     */
    private void startEditing() {
        try {
            int row = getSelectedRow();
            OrderLine line = shop.getDraft().getLines().get(row);
            editingRow = row;

            // Show all drinks, so the line's drink is surely in the list, then pick it.
            searchField.setText("");
            typeBox.setSelectedIndex(0);
            pickedName = line.getItemName();
            showDrinks();

            // Tick the line's size and add-ons. Only the ones the drink allows are on the screen.
            for (int i = 0; i < sizeButtons.size(); i++) {
                sizeButtons.get(i).setSelected(sizeChoices.get(i) == line.getSize());
            }
            for (int i = 0; i < addOnBoxes.size(); i++) {
                addOnBoxes.get(i).setSelected(line.getAddOnNames().contains(addOnChoices.get(i)));
            }
            quantityField.setText("" + line.getQuantity());
            updatePreview();

            searchField.setEnabled(false);
            typeBox.setEnabled(false);
            drinkBox.setEnabled(false);
            leftTitle.setText("Edit line " + (row + 1) + ": " + line.getItemName());
            addButton.setText("Save changes");
            cancelButton.setVisible(true);
            message.clear();
        } catch (RuntimeException e) {
            message.showError(e.getMessage());
        }
    }

    /** F20: saves the new choices. If a rule says no, the line stays as it was and editing goes on. */
    private void saveChanges() {
        try {
            int qty = readQuantity(quantityField.getText());
            shop.getDraft().changeLine(shop.getMenu(), editingRow, getSelectedSize(), getCheckedAddOns(), qty);
            store.save(shop);
            int row = editingRow;
            stopEditing();
            message.showSuccess("Line " + (row + 1) + " changed.");
            table.setRowSelectionInterval(row, row);
        } catch (RuntimeException e) {
            message.showError(e.getMessage());
        }
    }

    /** Back to "Add a drink": everything on the left works again and is cleared. */
    private void stopEditing() {
        editingRow = -1;
        searchField.setEnabled(true);
        typeBox.setEnabled(true);
        drinkBox.setEnabled(true);
        leftTitle.setText("Add a drink");
        addButton.setText("Add to order");
        cancelButton.setVisible(false);
        for (JCheckBox box : addOnBoxes) {
            box.setSelected(false);
        }
        quantityField.setText("1");
        int selected = table.getSelectedRow();   // refresh() empties the table, so remember the selected row
        refresh();
        if (selected != -1 && selected < table.getRowCount()) {
            table.setRowSelectionInterval(selected, selected);
        }
    }

    private void addDrink() {
        try {
            MenuItem item = getSelectedItem();
            if (item == null) {
                throw new IllegalArgumentException("Pick a drink first.");
            }
            int qty = readQuantity(quantityField.getText());
            shop.getDraft().addLine(shop.getMenu(), item.getName(), getSelectedSize(), getCheckedAddOns(), qty);
            store.save(shop);
            message.showSuccess("Added " + qty + " × " + item.getName() + ".");
            for (JCheckBox box : addOnBoxes) {
                box.setSelected(false);
            }
            quantityField.setText("1");
            refresh();
        } catch (RuntimeException e) {
            message.showError(e.getMessage());
        }
    }

    private void changeQuantity() {
        if (editingRow != -1) {
            stopEditing();   // the line may change, so editing starts again from the new values
        }
        try {
            int row = getSelectedRow();
            int qty = readQuantity(newQuantityField.getText());
            shop.getDraft().changeQuantity(row, qty);
            store.save(shop);
            message.showSuccess("Quantity changed to " + qty + ".");
            newQuantityField.setText("");
            refresh();
            table.setRowSelectionInterval(row, row);
        } catch (RuntimeException e) {
            message.showError(e.getMessage());
        }
    }

    private void removeLine() {
        if (editingRow != -1) {
            stopEditing();   // the row numbers change after a remove
        }
        try {
            int row = getSelectedRow();
            shop.getDraft().removeLine(row);
            store.save(shop);
            message.showSuccess("Line removed.");
            refresh();
        } catch (RuntimeException e) {
            message.showError(e.getMessage());
        }
    }

    private void submitOrder() {
        if (editingRow != -1) {
            stopEditing();   // the draft becomes a submitted order, which cannot be edited (O4)
        }
        try {
            int number = shop.getDraft().getNumber();
            shop.submitDraft();
            store.save(shop);
            message.showSuccess("Order #" + number + " submitted.");
            refresh();
        } catch (RuntimeException e) {
            message.showError(e.getMessage());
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

    /** The drink picked in the list, or null. */
    private MenuItem getSelectedItem() {
        int index = drinkBox.getSelectedIndex();
        if (index == -1) {
            return null;
        }
        return shownDrinks.get(index);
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

    /** Names of the checked add-ons. */
    private ArrayList<String> getCheckedAddOns() {
        ArrayList<String> names = new ArrayList<>();
        for (int i = 0; i < addOnBoxes.size(); i++) {
            if (addOnBoxes.get(i).isSelected()) {
                names.add(addOnChoices.get(i));
            }
        }
        return names;
    }
}
