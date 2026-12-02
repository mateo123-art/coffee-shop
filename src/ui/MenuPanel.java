package ui;

import data.DataStore;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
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
 * Menu tab (staff): the item list, Add item, the sizes and prices of the selected drink
 * (with Yes / No availability), and the add-ons.
 */
public class MenuPanel extends JPanel {
    private CoffeeShop shop;
    private DataStore store;

    private JLabel message = new JLabel(" ");

    // Menu items table and the "Add item" row
    private DefaultTableModel itemModel = new DefaultTableModel(
            new String[] {"Name", "Category", "Available", "Small", "Medium", "Large"}, 0);
    private JTable itemTable = new JTable(itemModel);
    private JTextField newNameField = new JTextField(10);
    private JComboBox<Category> newCategoryBox = new JComboBox<>(Category.values());
    private JTextField[] newPriceFields = {new JTextField(5), new JTextField(5), new JTextField(5)};

    // "Sizes and prices" for the selected drink. Index i belongs to Size.values()[i].
    private String selectedName = null;   // the drink picked in the table, or null
    private TitledBorder sizesBorder = BorderFactory.createTitledBorder("Sizes and prices");
    private JRadioButton yesButton = new JRadioButton("Yes");
    private JRadioButton noButton = new JRadioButton("No");
    private JCheckBox[] onBoxes = new JCheckBox[3];
    private JLabel[] priceLabels = new JLabel[3];
    private JTextField[] sizePriceFields = new JTextField[3];
    private JButton[] setButtons = new JButton[3];

    // Add-ons
    private DefaultTableModel addOnModel = new DefaultTableModel(new String[] {"Name", "Price"}, 0);
    private JTable addOnTable = new JTable(addOnModel);
    private JTextField addOnPriceField = new JTextField(5);
    private JTextField newAddOnNameField = new JTextField(10);
    private JTextField newAddOnPriceField = new JTextField(5);

    /** True while refresh() refills the item table, so the table's own selection events are ignored. */
    private boolean updating = false;

    public MenuPanel(CoffeeShop shop, DataStore store) {
        this.shop = shop;
        this.store = store;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        message.setOpaque(true);
        message.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        add(message, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(2, 1, 10, 10));
        center.add(buildItemsPanel());
        JPanel bottom = new JPanel(new GridLayout(1, 2, 10, 10));
        bottom.add(buildSizesPanel());
        bottom.add(buildAddOnsPanel());
        center.add(bottom);
        add(center, BorderLayout.CENTER);

        refresh();
    }

    // ---------------- Building the screen ----------------

    private JPanel buildItemsPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Menu items (click a row to change its sizes, prices and availability)"));

        itemTable.setDefaultEditor(Object.class, null);   // read-only
        panel.add(new JScrollPane(itemTable), BorderLayout.CENTER);

        JPanel addRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add item");
        addRow.add(new JLabel("Add item:  Name"));
        addRow.add(newNameField);
        addRow.add(newCategoryBox);
        addRow.add(new JLabel("Small"));
        addRow.add(newPriceFields[0]);
        addRow.add(new JLabel("Medium"));
        addRow.add(newPriceFields[1]);
        addRow.add(new JLabel("Large"));
        addRow.add(newPriceFields[2]);
        addRow.add(addButton);
        addRow.add(new JLabel("(leave a size empty if the drink does not come in it)"));
        panel.add(addRow, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addItem());
        itemTable.getSelectionModel().addListSelectionListener(e -> {
            int row = itemTable.getSelectedRow();
            if (!updating && row != -1) {
                selectedName = shop.getMenu().getItems().get(row).getName();
                showSelectedItem();
            }
        });
        return panel;
    }

    private JPanel buildSizesPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(sizesBorder);

        JPanel availableRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ButtonGroup group = new ButtonGroup();
        group.add(yesButton);
        group.add(noButton);
        availableRow.add(new JLabel("Available:"));
        availableRow.add(yesButton);
        availableRow.add(noButton);
        panel.add(availableRow, BorderLayout.NORTH);

        // A grid: a header row, then one row per size.
        JPanel grid = new JPanel(new GridLayout(4, 5, 8, 4));
        grid.add(new JLabel("Size"));
        grid.add(new JLabel("On"));
        grid.add(new JLabel("Price"));
        grid.add(new JLabel("New price"));
        grid.add(new JLabel(""));
        for (int i = 0; i < 3; i++) {
            Size size = Size.values()[i];
            onBoxes[i] = new JCheckBox();
            priceLabels[i] = new JLabel();
            sizePriceFields[i] = new JTextField(5);
            setButtons[i] = new JButton("Set");
            grid.add(new JLabel(size.getLabel()));
            grid.add(onBoxes[i]);
            grid.add(priceLabels[i]);
            grid.add(sizePriceFields[i]);
            grid.add(setButtons[i]);

            int index = i;   // the button below remembers which size it belongs to
            onBoxes[i].addActionListener(e -> setSizeOn(size, onBoxes[index].isSelected()));
            setButtons[i].addActionListener(e -> setSizePrice(size, sizePriceFields[index].getText()));
        }
        JPanel gridHolder = new JPanel(new FlowLayout(FlowLayout.LEFT));   // keeps the grid from stretching
        gridHolder.add(grid);
        panel.add(gridHolder, BorderLayout.CENTER);
        panel.add(new JLabel("  A size that is turned off keeps its price for later."), BorderLayout.SOUTH);

        yesButton.addActionListener(e -> setAvailable(true));
        noButton.addActionListener(e -> setAvailable(false));
        return panel;
    }

    private JPanel buildAddOnsPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Add-ons"));

        addOnTable.setDefaultEditor(Object.class, null);   // read-only
        panel.add(new JScrollPane(addOnTable), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(2, 1));
        JPanel priceRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton setButton = new JButton("Set");
        priceRow.add(new JLabel("Selected add-on: new price"));
        priceRow.add(addOnPriceField);
        priceRow.add(setButton);
        bottom.add(priceRow);

        JPanel addRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add add-on");
        addRow.add(new JLabel("Name"));
        addRow.add(newAddOnNameField);
        addRow.add(new JLabel("Price"));
        addRow.add(newAddOnPriceField);
        addRow.add(addButton);
        bottom.add(addRow);
        panel.add(bottom, BorderLayout.SOUTH);

        setButton.addActionListener(e -> setAddOnPrice());
        addButton.addActionListener(e -> addAddOn());
        return panel;
    }

    // ---------------- Refresh ----------------

    public void refresh() {
        Menu menu = shop.getMenu();

        updating = true;
        itemModel.setRowCount(0);
        for (MenuItem item : menu.getItems()) {
            String available = "No";
            if (item.isAvailable()) {
                available = "Yes";
            }
            itemModel.addRow(new Object[] {
                item.getName(), item.getCategory(), available,
                priceText(item, Size.SMALL), priceText(item, Size.MEDIUM), priceText(item, Size.LARGE)
            });
        }
        // Select the same drink again (refilling the table clears the selection).
        for (int i = 0; i < menu.getItems().size(); i++) {
            if (menu.getItems().get(i).getName().equals(selectedName)) {
                itemTable.setRowSelectionInterval(i, i);
            }
        }
        updating = false;

        addOnModel.setRowCount(0);
        for (AddOn addOn : menu.getAddOns()) {
            addOnModel.addRow(new Object[] {addOn.getName(), Money.format(addOn.getPrice())});
        }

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

    /** Fills the "Sizes and prices" area for the selected drink, or empties it if none is selected. */
    private void showSelectedItem() {
        boolean hasItem = selectedName != null;
        yesButton.setEnabled(hasItem);
        noButton.setEnabled(hasItem);
        for (int i = 0; i < 3; i++) {
            onBoxes[i].setEnabled(hasItem);
            sizePriceFields[i].setEnabled(hasItem);
            setButtons[i].setEnabled(hasItem);
        }

        if (!hasItem) {
            sizesBorder.setTitle("Sizes and prices (click a drink above)");
            for (int i = 0; i < 3; i++) {
                onBoxes[i].setSelected(false);
                priceLabels[i].setText("");
            }
        } else {
            MenuItem item = shop.getMenu().findItem(selectedName);
            sizesBorder.setTitle("Sizes and prices: " + item.getName());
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
        }
        repaint();
    }

    // ---------------- Buttons ----------------

    private void addItem() {
        try {
            int small = priceOrZero(newPriceFields[0].getText());
            int medium = priceOrZero(newPriceFields[1].getText());
            int large = priceOrZero(newPriceFields[2].getText());
            Category category = (Category) newCategoryBox.getSelectedItem();
            shop.getMenu().addItem(newNameField.getText(), category, small, medium, large);
            store.save(shop);
            selectedName = newNameField.getText().trim();
            showSuccess("Added " + selectedName + ".");
            newNameField.setText("");
            for (JTextField field : newPriceFields) {
                field.setText("");
            }
            refresh();
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    /** An empty price box means "this size is off" (0). Otherwise the text must be a price (I1). */
    private int priceOrZero(String text) {
        if (text.trim().isEmpty()) {
            return 0;
        }
        return Money.parse(text);
    }

    private void setAvailable(boolean available) {
        try {
            MenuItem item = shop.getMenu().findItem(selectedName);
            item.setAvailable(available);
            store.save(shop);
            if (available) {
                showSuccess(item.getName() + " is now available.");
            } else {
                showSuccess(item.getName() + " is now unavailable.");
            }
            refresh();
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    private void setSizeOn(Size size, boolean on) {
        try {
            MenuItem item = shop.getMenu().findItem(selectedName);
            item.setSizeOn(size, on);
            store.save(shop);
            if (on) {
                showSuccess(item.getName() + " " + size.getLabel() + " is now on.");
            } else {
                showSuccess(item.getName() + " " + size.getLabel() + " is now off.");
            }
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
        refresh();   // also puts the checkbox back if the change was not allowed
    }

    private void setSizePrice(Size size, String text) {
        try {
            MenuItem item = shop.getMenu().findItem(selectedName);
            item.setSizePrice(size, Money.parse(text));
            store.save(shop);
            showSuccess(item.getName() + " " + size.getLabel() + " is now " + Money.format(item.getPrice(size)) + ".");
            for (JTextField field : sizePriceFields) {
                field.setText("");
            }
            refresh();
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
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
            showSuccess(name + " is now " + Money.format(shop.getMenu().findAddOn(name).getPrice()) + ".");
            addOnPriceField.setText("");
            refresh();
            addOnTable.setRowSelectionInterval(row, row);
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    private void addAddOn() {
        try {
            int price = Money.parse(newAddOnPriceField.getText());
            shop.getMenu().addAddOn(newAddOnNameField.getText(), price);
            store.save(shop);
            showSuccess("Added add-on " + newAddOnNameField.getText().trim() + ".");
            newAddOnNameField.setText("");
            newAddOnPriceField.setText("");
            refresh();
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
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
