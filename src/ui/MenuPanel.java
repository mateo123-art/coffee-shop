package ui;

import data.DataStore;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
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
 * Menu tab (staff): the item list, a "New drink" form (sizes, prices and add-ons),
 * an "Edit" area for the selected drink (availability, sizes, prices and add-ons), and the add-ons.
 */
public class MenuPanel extends JPanel {
    private CoffeeShop shop;
    private DataStore store;

    private MessageBar message = new MessageBar();

    // Menu items table
    private DefaultTableModel itemModel = new DefaultTableModel(
            new String[] {"Name", "Category", "Available", "Small", "Medium", "Large", "Add-ons"}, 0);
    private SoftTable itemTable = new SoftTable(itemModel, "No drinks on the menu.");

    private JTextField searchField = new RoundTextField(16);
    private JComboBox<String> typeBox = Style.typeBox();
    private JLabel countLabel = Style.hint("");
    private ArrayList<MenuItem> shownItems = new ArrayList<>();   // shownItems.get(row) is the drink in that table row

    // "New drink" form. Index i of the arrays belongs to Size.values()[i].
    private JTextField newNameField = new RoundTextField(11);
    private JComboBox<Category> newCategoryBox = new RoundComboBox<>(Category.values());
    private JCheckBox[] newSizeBoxes = new JCheckBox[3];
    private JTextField[] newPriceFields = new JTextField[3];
    private JPanel newAddOnPanel = new JPanel(new GridLayout(0, 2, 4, 0));
    private ArrayList<JCheckBox> newAddOnBoxes = new ArrayList<>();
    private ArrayList<String> newAddOnNames = new ArrayList<>();   // newAddOnNames.get(i) belongs to newAddOnBoxes.get(i)

    // "Edit" area for the selected drink. Index i of the arrays belongs to Size.values()[i].
    private String selectedName = null;   // the drink picked in the table, or null
    private JLabel editTitle = new JLabel("Edit drink");
    private JRadioButton yesButton = new JRadioButton("Yes");
    private JRadioButton noButton = new JRadioButton("No");
    private ButtonGroup yesNoGroup = new ButtonGroup();
    private JCheckBox[] onBoxes = new JCheckBox[3];
    private JLabel[] priceLabels = new JLabel[3];
    private JTextField[] sizePriceFields = new JTextField[3];
    private JButton[] setButtons = new JButton[3];
    private RoundButton removeButton = new RoundButton("Remove drink");
    private JTextField amountField = new RoundTextField(3);
    private RoundButton plusButton = new RoundButton("+ Add");
    private RoundButton minusButton = new RoundButton("− Subtract");
    private JPanel editAddOnPanel = new JPanel(new GridLayout(0, 2, 4, 0));

    // Add-ons
    private DefaultTableModel addOnModel = new DefaultTableModel(new String[] {"Name", "Price"}, 0);
    private SoftTable addOnTable = new SoftTable(addOnModel, "No add-ons yet.");
    private JTextField addOnPriceField = new RoundTextField(5);
    private JTextField newAddOnNameField = new RoundTextField(9);
    private JTextField newAddOnPriceField = new RoundTextField(5);

    /** True while refresh() refills the item table, so the table's own selection events are ignored. */
    private boolean updating = false;

    public MenuPanel(CoffeeShop shop, DataStore store) {
        this.shop = shop;
        this.store = store;
        setLayout(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(6, 24, 24, 24));
        add(Style.pageHeader("Menu", message), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(14, 14));
        center.add(buildItemsCard(), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new GridLayout(1, 3, 14, 0));
        bottom.add(buildNewDrinkCard());
        bottom.add(buildEditCard());
        bottom.add(buildAddOnsCard());
        center.add(bottom, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        refresh();
    }

    // ---------------- Building the screen ----------------

    private JPanel buildItemsCard() {
        JPanel card = Style.card("Menu items");
        JPanel searchRow = Style.row();
        searchRow.add(Style.hint("Search"));
        searchRow.add(searchField);
        searchRow.add(typeBox);
        searchRow.add(countLabel);
        JPanel list = new JPanel(new BorderLayout(0, 8));
        list.add(searchRow, BorderLayout.NORTH);
        list.add(itemTable.inScrollPane(), BorderLayout.CENTER);
        card.add(list, BorderLayout.CENTER);
        Style.onTyping(searchField, () -> refresh());
        typeBox.addActionListener(e -> refresh());
        itemTable.setColumnWidths(330, 100, 80, 90, 90, 90, 340);
        card.add(Style.hint("Click a drink to edit it below.  \"off ($5.00)\" = size turned off, price kept."),
                BorderLayout.SOUTH);

        itemTable.getSelectionModel().addListSelectionListener(e -> {
            int row = itemTable.getSelectedRow();
            if (!updating && row != -1) {
                selectedName = shownItems.get(row).getName();
                for (JTextField field : sizePriceFields) {
                    field.setText("");   // a price typed for another drink must not be used here
                }
                amountField.setText("");
                showSelectedItem();
            }
        });
        return card;
    }

    private JPanel buildNewDrinkCard() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel nameLabel = Style.hint("Name");
        JLabel categoryLabel = Style.hint("Category");
        nameLabel.setPreferredSize(new java.awt.Dimension(70, 28));       // same width, so the boxes line up
        categoryLabel.setPreferredSize(new java.awt.Dimension(70, 28));
        JPanel nameRow = Style.row();
        nameRow.add(nameLabel);
        nameRow.add(newNameField);
        JPanel categoryRow = Style.row();
        categoryRow.add(categoryLabel);
        categoryRow.add(newCategoryBox);
        form.add(leftAligned(nameRow));
        form.add(leftAligned(categoryRow));

        form.add(leftAligned(Style.hint("Sizes and prices")));
        JPanel sizeGrid = new JPanel(new GridLayout(3, 2, 6, 2));
        for (int i = 0; i < 3; i++) {
            newSizeBoxes[i] = new JCheckBox(Size.values()[i].getLabel());
            newPriceFields[i] = new RoundTextField(5);
            newPriceFields[i].setEnabled(false);   // turned on with its checkbox
            sizeGrid.add(newSizeBoxes[i]);
            sizeGrid.add(newPriceFields[i]);

            int index = i;   // the checkbox below remembers which price box it belongs to
            newSizeBoxes[i].addActionListener(e -> newPriceFields[index].setEnabled(newSizeBoxes[index].isSelected()));
        }
        form.add(leftAligned(sizeGrid));

        form.add(leftAligned(Style.hint("Add-ons it can have")));
        form.add(leftAligned(newAddOnPanel));

        RoundButton addButton = new RoundButton("Add drink");
        addButton.setPrimary(true);
        form.add(leftAligned(addButton));

        JPanel card = Style.card("New drink");
        Style.addToTop(card, form);

        addButton.addActionListener(e -> addItem());
        newCategoryBox.addActionListener(e -> rebuildNewAddOns());   // Tea: hide Extra Shot (C2)
        return card;
    }

    private JPanel buildEditCard() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JPanel availableRow = Style.row();
        yesNoGroup.add(yesButton);
        yesNoGroup.add(noButton);
        availableRow.add(Style.hint("Available"));
        availableRow.add(yesButton);
        availableRow.add(noButton);
        availableRow.add(removeButton);
        form.add(leftAligned(availableRow));

        // A grid: one row per size: checkbox (ticked = the size is on), price, new price box, Set.
        JPanel grid = new JPanel(new GridLayout(3, 1, 0, 4));   // one row per size
        for (int i = 0; i < 3; i++) {
            Size size = Size.values()[i];
            onBoxes[i] = new JCheckBox(size.getLabel());
            priceLabels[i] = new JLabel();
            sizePriceFields[i] = new RoundTextField(3);
            setButtons[i] = new RoundButton("Set");
            onBoxes[i].setPreferredSize(new java.awt.Dimension(95, 28));      // same width on every row,
            priceLabels[i].setPreferredSize(new java.awt.Dimension(60, 28));  // so the rows line up
            JPanel sizeRow = Style.row();
            sizeRow.add(onBoxes[i]);
            sizeRow.add(priceLabels[i]);
            sizeRow.add(sizePriceFields[i]);
            sizeRow.add(setButtons[i]);
            grid.add(sizeRow);

            int index = i;   // the listeners below remember which size they belong to
            onBoxes[i].addActionListener(e -> setSizeOn(size, onBoxes[index].isSelected()));
            setButtons[i].addActionListener(e -> setSizePrice(size, sizePriceFields[index].getText()));
        }
        form.add(leftAligned(Style.hint("Sizes (ticked = on, off keeps its price)")));
        form.add(leftAligned(grid));

        JPanel amountRow = Style.row();
        amountRow.add(Style.hint("All sizes"));
        amountRow.add(amountField);
        amountRow.add(plusButton);
        amountRow.add(minusButton);
        form.add(leftAligned(amountRow));

        form.add(leftAligned(Style.hint("Add-ons it can have")));
        form.add(leftAligned(editAddOnPanel));

        JPanel card = Style.card(editTitle);
        Style.addToTop(card, form);

        yesButton.addActionListener(e -> setAvailable(true));
        noButton.addActionListener(e -> setAvailable(false));
        removeButton.addActionListener(e -> removeDrink());
        plusButton.addActionListener(e -> changeAllSizes(true));
        minusButton.addActionListener(e -> changeAllSizes(false));
        return card;
    }

    private JPanel buildAddOnsCard() {
        JPanel card = Style.card("Add-ons");
        card.add(addOnTable.inScrollPane(), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(3, 1, 0, 4));
        JPanel priceRow = Style.row();
        JButton setButton = new RoundButton("Set");
        priceRow.add(Style.hint("New price"));
        priceRow.add(addOnPriceField);
        priceRow.add(setButton);
        bottom.add(priceRow);

        JPanel addRow = Style.row();
        JButton addButton = new RoundButton("Add");
        bottom.add(Style.hint("Add a new add-on (name, price)"));
        addRow.add(newAddOnNameField);
        addRow.add(newAddOnPriceField);
        addRow.add(addButton);
        bottom.add(addRow);
        card.add(bottom, BorderLayout.SOUTH);

        setButton.addActionListener(e -> setAddOnPrice());
        addButton.addActionListener(e -> addAddOn());
        return card;
    }

    /** Wraps a component so BoxLayout lines it up on the left. */
    private JPanel leftAligned(java.awt.Component component) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 3));
        row.add(component);
        row.setAlignmentX(LEFT_ALIGNMENT);
        return row;
    }

    /** Removes an old message. Called when the user opens another page. */
    public void clearMessage() {
        message.clear();
    }

    // ---------------- Refresh ----------------

    public void refresh() {
        Menu menu = shop.getMenu();

        updating = true;
        itemModel.setRowCount(0);
        shownItems = menu.searchItems(searchField.getText(), Style.pickedType(typeBox));
        countLabel.setText(shownItems.size() + " of " + menu.getItems().size() + " drinks");
        for (MenuItem item : shownItems) {
            String available = "No";
            if (item.isAvailable()) {
                available = "Yes";
            }
            itemModel.addRow(new Object[] {
                item.getName(), Style.words(item.getCategory()), available,
                priceText(item, Size.SMALL), priceText(item, Size.MEDIUM), priceText(item, Size.LARGE),
                addOnsText(item)
            });
        }
        // Select the same drink again (refilling the table clears the selection).
        for (int i = 0; i < shownItems.size(); i++) {
            if (shownItems.get(i).getName().equals(selectedName)) {
                itemTable.showRow(i);
            }
        }
        updating = false;

        addOnModel.setRowCount(0);
        for (AddOn addOn : menu.getAddOns()) {
            addOnModel.addRow(new Object[] {addOn.getName(), Money.format(addOn.getPrice())});
        }

        rebuildNewAddOns();
        showSelectedItem();
    }

    /** "$4.00", "off ($5.00)" for a size that is off but keeps its price, or "–" for no price. */
    private String priceText(MenuItem item, Size size) {
        int price = item.getPrice(size);
        if (item.hasSize(size)) {
            return Money.format(price);
        } else if (price > 0) {
            return "off (" + Money.format(price) + ")";
        }
        return "–";
    }

    /** "Extra Shot, Oat Milk" in menu order, or "–". */
    private String addOnsText(MenuItem item) {
        String text = "";
        for (AddOn addOn : shop.getMenu().getAddOns()) {
            if (item.allowsAddOn(addOn.getName())) {
                if (!text.isEmpty()) {
                    text = text + ", ";
                }
                text = text + addOn.getName();
            }
        }
        if (text.isEmpty()) {
            return "–";
        }
        return text;
    }

    /** Add-on checkboxes in the "New drink" form. Keeps what was ticked. A tea does not see Extra Shot. */
    private void rebuildNewAddOns() {
        ArrayList<String> ticked = new ArrayList<>();
        for (int i = 0; i < newAddOnBoxes.size(); i++) {
            if (newAddOnBoxes.get(i).isSelected()) {
                ticked.add(newAddOnNames.get(i));
            }
        }
        newAddOnPanel.removeAll();
        newAddOnBoxes.clear();
        newAddOnNames.clear();

        Category category = (Category) newCategoryBox.getSelectedItem();
        for (AddOn addOn : shop.getMenu().getAddOns()) {
            if (!Menu.breaksTeaRule(category, addOn.getName())) {
                JCheckBox box = new JCheckBox(addOn.getName());
                box.setSelected(ticked.contains(addOn.getName()));
                newAddOnPanel.add(box);
                newAddOnBoxes.add(box);
                newAddOnNames.add(addOn.getName());
            }
        }
        Style.seeThrough(newAddOnPanel);
        newAddOnPanel.revalidate();
        newAddOnPanel.repaint();
    }

    /** Fills the "Edit" area for the selected drink, or turns it off if none is selected. */
    private void showSelectedItem() {
        boolean hasItem = selectedName != null;
        yesButton.setEnabled(hasItem);
        noButton.setEnabled(hasItem);
        removeButton.setEnabled(hasItem);
        amountField.setEnabled(hasItem);
        plusButton.setEnabled(hasItem);
        minusButton.setEnabled(hasItem);
        for (int i = 0; i < 3; i++) {
            onBoxes[i].setEnabled(hasItem);
            sizePriceFields[i].setEnabled(hasItem);
            setButtons[i].setEnabled(hasItem);
        }
        editAddOnPanel.removeAll();

        if (!hasItem) {
            editTitle.setText("Edit drink (click a drink above)");
            yesNoGroup.clearSelection();
            for (int i = 0; i < 3; i++) {
                onBoxes[i].setSelected(false);
                priceLabels[i].setText("");
            }
        } else {
            MenuItem item = shop.getMenu().findItem(selectedName);
            editTitle.setText("Edit: " + item.getName());
            yesButton.setSelected(item.isAvailable());
            noButton.setSelected(!item.isAvailable());
            for (int i = 0; i < 3; i++) {
                Size size = Size.values()[i];
                onBoxes[i].setSelected(item.hasSize(size));
                if (item.getPrice(size) == 0) {
                    priceLabels[i].setText("–");
                } else {
                    priceLabels[i].setText(Money.format(item.getPrice(size)));
                }
            }
            for (AddOn addOn : shop.getMenu().getAddOns()) {
                if (!Menu.breaksTeaRule(item.getCategory(), addOn.getName())) {   // a tea does not see Extra Shot
                    String addOnName = addOn.getName();
                    JCheckBox box = new JCheckBox(addOnName);
                    box.setSelected(item.allowsAddOn(addOnName));
                    box.addActionListener(e -> setAddOnAllowed(addOnName, box.isSelected()));
                    editAddOnPanel.add(box);
                }
            }
        }
        Style.seeThrough(this);
        editAddOnPanel.revalidate();
        repaint();
    }

    // ---------------- Buttons ----------------

    private void addItem() {
        try {
            int[] prices = new int[3];
            for (int i = 0; i < 3; i++) {
                prices[i] = readNewSizePrice(i);
            }
            ArrayList<String> addOns = new ArrayList<>();
            for (int i = 0; i < newAddOnBoxes.size(); i++) {
                if (newAddOnBoxes.get(i).isSelected()) {
                    addOns.add(newAddOnNames.get(i));
                }
            }
            Category category = (Category) newCategoryBox.getSelectedItem();
            shop.getMenu().addItem(newNameField.getText(), category, prices[0], prices[1], prices[2], addOns);
            store.save(shop);
            selectedName = newNameField.getText().trim();
            searchField.setText("");        // show all drinks, so the new one can be seen
            typeBox.setSelectedIndex(0);
            message.showSuccess("Added " + selectedName + ".");

            newNameField.setText("");
            for (int i = 0; i < 3; i++) {
                newSizeBoxes[i].setSelected(false);
                newPriceFields[i].setText("");
                newPriceFields[i].setEnabled(false);
            }
            for (JCheckBox box : newAddOnBoxes) {
                box.setSelected(false);
            }
            refresh();
        } catch (RuntimeException e) {
            message.showError(e.getMessage());
        }
    }

    /** An unticked size is off (0). A ticked size needs a price (M4) that looks like 4.50 (I1). */
    private int readNewSizePrice(int i) {
        if (!newSizeBoxes[i].isSelected()) {
            return 0;
        }
        String text = newPriceFields[i].getText();
        if (text.trim().isEmpty()) {
            throw new IllegalArgumentException("Set a price for " + Size.values()[i].getLabel() + " first.");
        }
        int cents = Money.parse(text);
        if (cents <= 0) {
            throw new IllegalArgumentException("Price must be more than $0.00.");   // M3 (0 would mean "off")
        }
        return cents;
    }

    private void setAvailable(boolean available) {
        try {
            MenuItem item = shop.getMenu().findItem(selectedName);
            item.setAvailable(available);
            store.save(shop);
            if (available) {
                message.showSuccess(item.getName() + " is now available.");
            } else {
                message.showSuccess(item.getName() + " is now unavailable.");
            }
            refresh();
        } catch (RuntimeException e) {
            message.showError(e.getMessage());
        }
    }

    /** F22: asks first, then removes the selected drink. The shop checks M10. */
    private void removeDrink() {
        try {
            String name = selectedName;
            shop.checkCanRemove(name);   // do not ask a question if the answer is no anyway
            int answer = Style.ask(this, "Remove " + name + " from the menu? You cannot undo this.",
                    "Remove drink", "Remove", "Cancel");
            if (answer == 0) {   // 0 = the first button, Remove
                shop.removeItem(name);
                store.save(shop);
                selectedName = null;
                message.showSuccess(name + " was removed from the menu.");
                refresh();
            }
        } catch (RuntimeException e) {
            message.showError(e.getMessage());
        }
    }

    /** F24, M8: adds the amount to every size that is on, or subtracts it. */
    private void changeAllSizes(boolean add) {
        try {
            MenuItem item = shop.getMenu().findItem(selectedName);
            int cents = Money.parse(amountField.getText());
            if (add) {
                item.addToAllSizes(cents);
                message.showSuccess("Added " + Money.format(cents) + " to every size of " + item.getName() + ".");
            } else {
                item.subtractFromAllSizes(cents);
                message.showSuccess("Subtracted " + Money.format(cents) + " from every size of " + item.getName() + ".");
            }
            store.save(shop);
            amountField.setText("");
            refresh();
        } catch (RuntimeException e) {
            message.showError(e.getMessage());
        }
    }

    private void setSizeOn(Size size, boolean on) {
        try {
            MenuItem item = shop.getMenu().findItem(selectedName);
            item.setSizeOn(size, on);
            store.save(shop);
            if (on) {
                message.showSuccess(item.getName() + " " + size.getLabel() + " is now on.");
            } else {
                message.showSuccess(item.getName() + " " + size.getLabel() + " is now off.");
            }
        } catch (RuntimeException e) {
            message.showError(e.getMessage());
        }
        refresh();   // also puts the checkbox back if the change was not allowed
    }

    private void setSizePrice(Size size, String text) {
        try {
            MenuItem item = shop.getMenu().findItem(selectedName);
            item.setSizePrice(size, Money.parse(text));
            store.save(shop);
            message.showSuccess(item.getName() + " " + size.getLabel() + " is now "
                    + Money.format(item.getPrice(size)) + ".");
            for (JTextField field : sizePriceFields) {
                field.setText("");
            }
            refresh();
        } catch (RuntimeException e) {
            message.showError(e.getMessage());
        }
    }

    /** M9: tick or untick an add-on for the selected drink. */
    private void setAddOnAllowed(String addOnName, boolean allowed) {
        try {
            shop.getMenu().setAddOnAllowed(selectedName, addOnName, allowed);
            store.save(shop);
            if (allowed) {
                message.showSuccess(selectedName + " can now have " + addOnName + ".");
            } else {
                message.showSuccess(selectedName + " can no longer have " + addOnName + ".");
            }
        } catch (RuntimeException e) {
            message.showError(e.getMessage());
        }
        refresh();   // also puts the checkbox back if the change was not allowed
    }

    private void setAddOnPrice() {
        try {
            int row = addOnTable.getSelectedRow();
            if (row == -1) {
                throw new IllegalArgumentException("Select an add-on first.");
            }
            String name = shop.getMenu().getAddOns().get(row).getName();
            shop.getMenu().setAddOnPrice(name, Money.parse(addOnPriceField.getText()));
            store.save(shop);
            message.showSuccess(name + " is now " + Money.format(shop.getMenu().findAddOn(name).getPrice()) + ".");
            addOnPriceField.setText("");
            refresh();
            addOnTable.setRowSelectionInterval(row, row);
        } catch (RuntimeException e) {
            message.showError(e.getMessage());
        }
    }

    private void addAddOn() {
        try {
            int price = Money.parse(newAddOnPriceField.getText());
            shop.getMenu().addAddOn(newAddOnNameField.getText(), price);
            store.save(shop);
            message.showSuccess("Added add-on " + newAddOnNameField.getText().trim()
                    + ". Every drink can have it; untick it in Edit for drinks that should not.");
            newAddOnNameField.setText("");
            newAddOnPriceField.setText("");
            refresh();
        } catch (RuntimeException e) {
            message.showError(e.getMessage());
        }
    }
}
