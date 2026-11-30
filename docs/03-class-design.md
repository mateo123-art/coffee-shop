# 03 – Class Design: Coffee Shop Order System

This file describes every class, which class owns each rule, and the save-file format.
Rule IDs (M1, C1, S3, …) come from `02-project-plan.md`, section 3.

---

## 1. Design decisions

| Decision | Choice | Why |
|----------|--------|-----|
| How errors are reported | The model **throws** `IllegalArgumentException` (bad input) or `IllegalStateException` (wrong time, like editing a submitted order). The message is the text the user sees. Swing catches it and shows it in a dialog. | A bad object can never be created by accident, and the model needs no UI code. |
| Fixed lists | `enum` for `Category`, `Size`, `OrderStatus`. | A typo like `"Medum"` will not compile. `valueOf("LARGE")` turns save-file text back into a value. |
| Money | `int` cents everywhere. Only `Money.format()` turns cents into `"$4.50"`. | Exact math, no rounding errors. |
| How a line remembers its drink | An `OrderLine` stores **names** (item name, add-on names) plus `lockedUnitPrice`. In a draft, `lockedUnitPrice` is `0` and the price is calculated from the `Menu`. On submit, the price is copied in and the menu is never used again. | The save file holds only simple text, and price locking is one clear step (rule P5). A real price is never 0, because every size price is more than $0.00 (M3). |
| Sizes and prices of a drink *(changed after submission)* | Each `MenuItem` has two arrays of length 3: `int[] sizePrices` and `boolean[] sizeOn`. The index is `size.ordinal()` (SMALL = 0, MEDIUM = 1, LARGE = 2). A price of `0` means "this size never had a price". | Arrays are simple and easy to save. Keeping the price when a size is off makes turning it on again easy (M4). |
| Model has no UI | Classes in `model` and `data` never import `javax.swing` or `java.awt`. | The model can be tested with a plain `main` method, and it is easier to explain. |

### Packages (folders)

```
src/
  model/   Category, Size, OrderStatus, Money, AddOn, MenuItem, Menu, OrderLine, Order, CoffeeShop
  data/    DataStore
  ui/      CoffeeShopApp, MenuPanel, CustomerPanel, StaffPanel
  test/    ModelTest   (plain main method, prints PASS / FAIL)
```

---

## 2. Classes

### 2.1 `Category` (enum)
**Job:** the kind of drink, used by the combination rules.
- Values: `COFFEE`, `ESPRESSO`, `TEA`

### 2.2 `Size` (enum)
**Job:** the three possible drink sizes (M4).
- Values: `SMALL`, `MEDIUM`, `LARGE`
- Which sizes a drink has, and their prices, are stored in each `MenuItem`, because every drink is different. *(changed after submission)*

### 2.3 `OrderStatus` (enum)
**Job:** the steps of an order (S1).
- Values: `DRAFT`, `SUBMITTED`, `PREPARING`, `READY` (in this order, so `ordinal()` gives 0, 1, 2, 3)

### 2.4 `Money`
**Job:** turn int cents into text for the screen (M5).

| Method | Does |
|--------|------|
| `static String format(int cents)` | `450` → `"$4.50"` |
| `static int parse(String text)` | `"4.50"` or `"$4.50"` → `450`. Throws `"Please enter a price like 4.50."` if the text is not a price (I1). *Added after the prototype.* |

No fields and no objects. It has only static methods.

### 2.5 `AddOn`
**Job:** one paid extra, like Oat Milk.

| Private fields | |
|---|---|
| `String name` | for example "Oat Milk" (never changes, M7) |
| `int price` | cents |

| Constructor / method | Does |
|---|---|
| `AddOn(String name, int price)` | Creates it. The checks happen in `Menu.addAddOn` first. |
| `String getName()`, `int getPrice()` | getters |
| `void setPrice(int price)` | Changes the price. Called only by `Menu.setAddOnPrice`, after the M6 check. |

### 2.6 `MenuItem`
**Job:** one drink on the menu, with its own sizes and the price of each size. *(changed after submission)*

| Private fields | |
|---|---|
| `String name` | "Latte" (never changes, M7) |
| `Category category` | COFFEE |
| `int[] sizePrices` | cents, index = `size.ordinal()`. `0` = no price yet. Latte: `{400, 450, 500}` |
| `boolean[] sizeOn` | which sizes the drink has. Espresso: `{true, false, false}` |
| `boolean available` | true / false |

| Constructor / method | Does | Rules |
|---|---|---|
| `MenuItem(String name, Category category, int small, int medium, int large)` | Creates an available item. A price of `0` means that size is off. Throws if the category is `null` (M1), if a price is negative (`"Price must be more than $0.00."`, M3), or if all three are `0` (`"A drink needs at least one size."`, M4). | M1, M3, M4 |
| `MenuItem(String name, Category category, int[] prices, boolean[] on, boolean available)` | **Load constructor**, used only by `DataStore`. | |
| `int getPrice(Size size)` | `sizePrices[size.ordinal()]` | P1 |
| `boolean hasSize(Size size)` | `sizeOn[size.ordinal()]` | M4, C1 |
| `ArrayList<Size> getSizes()` | The sizes that are on, in order. The Customer tab shows only these. | M4 |
| `void setSizePrice(Size size, int cents)` | Throws `"Price must be more than $0.00."` if cents ≤ 0. Does not turn the size on or off. | M3 |
| `void setSizeOn(Size size, boolean on)` | Turning on a size whose price is `0` → `"Set a price for Medium first."`. Turning off the last size that is on → `"A drink needs at least one size."`. The price is kept when a size is turned off. | M4 |
| `void addToAllSizes(int cents)` | Throws `"Amount must be more than $0.00."` if cents ≤ 0. Adds cents to every size that is on. | M8 |
| `void subtractFromAllSizes(int cents)` | Same amount check. **First** loops over every size that is on and throws `"Cannot subtract $1.00: Small would be $0.00 or less."` if one would be ≤ 0. **Then** loops again and subtracts. So nothing changes if there is an error. | M8 |
| `void setAvailable(boolean available)` | Yes / No in the Menu tab. | F2 |
| `getName()`, `getCategory()`, `isAvailable()` | getters | |

There is no `setName` and no `setCategory` (M7).

### 2.7 `Menu`
**Job:** holds all items and add-ons, and checks the menu and combination rules.

| Private fields | |
|---|---|
| `ArrayList<MenuItem> items` | |
| `ArrayList<AddOn> addOns` | |

The shared size extras (`smallExtra`, `mediumExtra`, `largeExtra`) were removed, because each `MenuItem` now has its own size prices. *(changed after submission)*

| Constructor / method | Does | Rules |
|---|---|---|
| `Menu()` | Empty lists. | |
| `void addItem(String name, Category category, int small, int medium, int large)` | Calls `checkName`, then adds a new `MenuItem` (which checks M1, M3, M4). | M2, M7, M3, M4 |
| `void addAddOn(String name, int price)` | Calls `checkName` and `checkExtraPrice`, then adds. | M2, M6, M7 |
| `void setAddOnPrice(String name, int price)` | Finds the add-on, calls `checkExtraPrice`, then sets the price. | M6 |
| `MenuItem findItem(String name)` | Ignores case. Throws `"No menu item called …"` if it is not found. | |
| `AddOn findAddOn(String name)` | Same, for add-ons. | |
| `ArrayList<MenuItem> getItems()`, `ArrayList<AddOn> getAddOns()` | For the screens. | |
| `void checkCombination(MenuItem item, Size size, ArrayList<String> addOnNames)` | Throws `"Espresso does not come in Medium."` if `!item.hasSize(size)` (C1). Throws if C2 or C3 is broken. Also calls `findAddOn` for each name. | C1, C2, C3 |
| `int calculateUnitPrice(String itemName, Size size, ArrayList<String> addOnNames)` | `item.getPrice(size)` + each add-on price. | P1 |
| `private void checkName(String name, boolean isItem)` | Not empty, no `\|` or `,`, and not already used (ignores case). | M2, M7 |
| `private void checkExtraPrice(int cents)` | Throws `"Price cannot be negative."` if cents < 0. | M6 |
| `static Menu createSample()` | Builds the sample menu from the plan (used when there is no save file). Espresso is `(300, 0, 0)`. | D4 |

The Menu tab changes sizes with `menu.findItem(name).setSizePrice(…)`, `setSizeOn(…)`, `addToAllSizes(…)` and `subtractFromAllSizes(…)`.

### 2.8 `OrderLine`
**Job:** one row of an order: "2 × Latte, Medium, Oat Milk".

| Private fields | |
|---|---|
| `String itemName` | "Latte" |
| `Category category` | copied from the item (for the receipt and the save file) |
| `Size size` | MEDIUM |
| `ArrayList<String> addOnNames` | ["Oat Milk"] |
| `int quantity` | 1 to 20 |
| `int lockedUnitPrice` | `0` while it is a draft, the agreed price after submit |

| Constructor / method | Does | Rules |
|---|---|---|
| `OrderLine(String itemName, Category category, Size size, ArrayList<String> addOnNames, int quantity)` | New draft line. Copies the list. Calls `setQuantity`. | Q1 |
| `OrderLine(…same…, int quantity, int lockedUnitPrice)` | **Load constructor**, used only by `DataStore`. | |
| `void setQuantity(int qty)` | Throws `"Quantity must be from 1 to 20."` if qty < 1 or qty > 20. | Q1 |
| `void lockPrice(Menu menu)` | `lockedUnitPrice = menu.calculateUnitPrice(…)`. | P5 |
| `boolean isLocked()` | `lockedUnitPrice > 0` | |
| `int getUnitPrice(Menu menu)` | If locked, returns `lockedUnitPrice`. If not, asks the menu. | P4, P5 |
| `int getLinePrice(Menu menu)` | `getUnitPrice(menu) * quantity` | P2 |
| getters for all fields | | |

### 2.9 `Order`
**Job:** one customer order with its lines and status. It checks the edit, submit, and status rules.

| Private fields | |
|---|---|
| `int number` | 1001, 1002, … |
| `OrderStatus status` | starts as DRAFT |
| `ArrayList<OrderLine> lines` | |

| Constructor / method | Does | Rules |
|---|---|---|
| `Order(int number)` | New draft, empty lines. | O3 |
| `Order(int number, OrderStatus status)` | **Load constructor**, used only by `DataStore`. | |
| `void addLine(Menu menu, String itemName, Size size, ArrayList<String> addOnNames, int qty)` | `requireDraft()`, find the item, throw `"Sorry, X is not available right now."` if it is unavailable, `menu.checkCombination(…)`, then add a new `OrderLine`. | O4, A1, C1–C3, Q1 |
| `void changeQuantity(int index, int qty)` | `requireDraft()`, then `lines.get(index).setQuantity(qty)`. | O4, Q1 |
| `void removeLine(int index)` | `requireDraft()`, then remove. | O4 |
| `void addLoadedLine(OrderLine line)` | Used only by `DataStore`. Adds with no checks. | |
| `int getTotal(Menu menu)` | Sum of `getLinePrice(menu)`. | P3 |
| `void submit(Menu menu)` | Throws `"This order is already submitted."` if not DRAFT. Throws if empty (E1). Throws if any item, or any line's size, is now unavailable (A2): `"Cannot submit: Latte is no longer available. Remove it first."` or `"Cannot submit: Medium Latte is no longer available. Remove it first."`. Then `lockPrice` on every line and `status = SUBMITTED`. | O4, E1, A2, P5, S6 |
| `void moveTo(OrderStatus target)` | Checks in this order: current is DRAFT → `"Submit the order first."` (S6); current is READY → `"Order is already ready."` (S5); target is the current status → `"Order is already preparing."` (S3); target ordinal < current → `"Cannot go back."` (S4); else set it. SUBMITTED → READY is allowed (S2). *(changed after submission)* | S2–S6 |
| `String buildReceipt(Menu menu)` | Many-line text: number, status, each line, total. | F15 |
| `private void requireDraft()` | Throws `"This order is submitted and cannot be changed."` if not DRAFT. | O4 |
| `getNumber()`, `getStatus()`, `getLines()` | getters | |

### 2.10 `CoffeeShop`
**Job:** the whole shop: menu, draft, order queue, and sales summary. The screens talk only to this class.

| Private fields | |
|---|---|
| `Menu menu` | |
| `Order draft` | the one current draft (O1) |
| `ArrayList<Order> orders` | submitted orders only (O5) |
| `int nextOrderNumber` | starts at 1001 |

| Constructor / method | Does | Rules |
|---|---|---|
| `CoffeeShop(Menu menu)` | New shop, `nextOrderNumber = 1001`, then `startNewDraft()`. | O2 |
| `CoffeeShop(Menu menu, ArrayList<Order> orders, Order draft, int nextOrderNumber)` | **Load constructor**, used only by `DataStore`. | |
| `private void startNewDraft()` | `draft = new Order(nextOrderNumber); nextOrderNumber++;` | O1, O2, O3 |
| `void submitDraft()` | `draft.submit(menu)`, `orders.add(draft)`, `startNewDraft()`. | O2 |
| `Order findOrder(int number)` | Searches `orders` only. Throws `"No order with number N."` if it is not found. | O5 |
| `ArrayList<Order> filterByStatus(OrderStatus status)` | `null` means all. Searches `orders` only. | O5 |
| `void changeOrderStatus(int number, OrderStatus target)` | `findOrder(number).moveTo(target)`. Replaces `advanceOrder`. *(changed after submission)* | S2 |
| `int countCompleted()` | Loops over `orders`, counts READY. | R1, R2 |
| `int getSalesTotal()` | Loops over `orders`, adds `getTotal(menu)` of READY orders (their prices are locked). | R1, R2, R3 |
| `getMenu()`, `getDraft()`, `getOrders()`, `getNextOrderNumber()` | getters | |

### 2.11 `DataStore` (package `data`)
**Job:** save and load the whole `CoffeeShop` as text files.

| Private fields | |
|---|---|
| `String folder` | for example `"data"` |

| Constructor / method | Does | Rules |
|---|---|---|
| `DataStore(String folder)` | | |
| `void save(CoffeeShop shop)` | Writes `menu.txt` and `orders.txt` (the format is in section 5). | D1, D3 |
| `CoffeeShop load()` | Reads both files. If `menu.txt` is missing, it uses `Menu.createSample()`. If `orders.txt` is missing, there are no orders. Uses the load constructors. | D1, D4 |
| `private String joinNames(ArrayList<String> names)` / `splitNames(String text)` | `"Oat Milk,Vanilla Syrup"` ↔ list | D3 |

The UI calls `store.save(shop)` after every change (D2).

### 2.12 UI classes (package `ui`, not model)

| Class | Job |
|-------|-----|
| `CoffeeShopApp` | Has `main`. Loads the shop with `DataStore`, builds a `JFrame` with a `JTabbedPane` (Customer, Staff, Menu). |
| `CustomerPanel` | Picks an item, size, add-ons (checkboxes), and quantity (text field). When the drink changes, the size radio buttons are **rebuilt** from `item.getSizes()`, so only the drink's sizes are shown, each with its price ("Medium – $4.50"). *(changed after submission)* Shows "(unavailable)" after unavailable items in the list, and "(now unavailable)" or "(size now unavailable)" on draft lines. Shows a price preview, the draft table, total, and the Remove and Submit buttons. |
| `StaffPanel` | Queue table, status filter, find by number, **Mark Preparing** and **Mark Ready** buttons (call `shop.changeOrderStatus(number, OrderStatus.PREPARING / READY)`) *(changed after submission)*, Receipt dialog, sales summary. Shows "Select an order first." when no row is selected (I3). Has no edit buttons for submitted orders. |
| `MenuPanel` | Item list: name, category, availability as two radio buttons **Yes / No** (`JRadioButton` ×2 in a `ButtonGroup`), and the Small / Medium / Large prices. Clicking a drink fills the **Sizes and prices** area: for each size an On checkbox, the price, and a new-price box with **Set**; plus one amount box with **+ Add** and **− Subtract**. **Add item** row: name, category, and Small / Medium / Large price boxes; an empty box means `0` (size off), so `Money.parse` is called only on boxes that are not empty. Add-ons list. *(changed after submission)* |

Each button: `try { shop.something(...); store.save(shop); refresh(); } catch (RuntimeException e) { show e.getMessage(); }`

Quantity text: the panel uses `Integer.parseInt`. A `NumberFormatException` shows `"Quantity must be from 1 to 20."` (I2), the same message as Q1, so the user sees one rule.

---

## 3. Class diagram

```mermaid
classDiagram
    direction LR

    class Category {
        <<enumeration>>
        COFFEE
        ESPRESSO
        TEA
    }
    class Size {
        <<enumeration>>
        SMALL
        MEDIUM
        LARGE
    }
    class OrderStatus {
        <<enumeration>>
        DRAFT
        SUBMITTED
        PREPARING
        READY
    }
    class Money {
        +format(int cents)$ String
        +parse(String text)$ int
    }
    class AddOn {
        -String name
        -int price
        +getName() String
        +getPrice() int
        +setPrice(int price)
    }
    class MenuItem {
        -String name
        -Category category
        -int[] sizePrices
        -boolean[] sizeOn
        -boolean available
        +getPrice(Size) int
        +hasSize(Size) boolean
        +getSizes() ArrayList~Size~
        +setSizePrice(Size, int)
        +setSizeOn(Size, boolean)
        +addToAllSizes(int cents)
        +subtractFromAllSizes(int cents)
        +setAvailable(boolean a)
    }
    class Menu {
        -ArrayList~MenuItem~ items
        -ArrayList~AddOn~ addOns
        +addItem(String, Category, int, int, int)
        +addAddOn(String, int)
        +setAddOnPrice(String, int)
        +findItem(String) MenuItem
        +checkCombination(MenuItem, Size, ArrayList~String~)
        +calculateUnitPrice(String, Size, ArrayList~String~) int
        +createSample()$ Menu
    }
    class OrderLine {
        -String itemName
        -Category category
        -Size size
        -ArrayList~String~ addOnNames
        -int quantity
        -int lockedUnitPrice
        +setQuantity(int qty)
        +lockPrice(Menu menu)
        +getUnitPrice(Menu menu) int
        +getLinePrice(Menu menu) int
    }
    class Order {
        -int number
        -OrderStatus status
        -ArrayList~OrderLine~ lines
        +addLine(Menu, String, Size, ArrayList~String~, int)
        +changeQuantity(int index, int qty)
        +removeLine(int index)
        +getTotal(Menu menu) int
        +submit(Menu menu)
        +moveTo(OrderStatus target)
        +buildReceipt(Menu menu) String
    }
    class CoffeeShop {
        -Menu menu
        -Order draft
        -ArrayList~Order~ orders
        -int nextOrderNumber
        +submitDraft()
        +findOrder(int number) Order
        +filterByStatus(OrderStatus) ArrayList~Order~
        +changeOrderStatus(int, OrderStatus)
        +countCompleted() int
        +getSalesTotal() int
    }
    class DataStore {
        -String folder
        +save(CoffeeShop shop)
        +load() CoffeeShop
    }

    CoffeeShop "1" *-- "1" Menu
    CoffeeShop "1" *-- "1" Order : draft
    CoffeeShop "1" *-- "0..*" Order : orders
    Menu "1" *-- "0..*" MenuItem
    Menu "1" *-- "0..*" AddOn
    Order "1" *-- "0..*" OrderLine
    MenuItem --> Category
    MenuItem --> Size
    OrderLine --> Category
    OrderLine --> Size
    Order --> OrderStatus
    OrderLine ..> Menu : asks price while draft
    DataStore ..> CoffeeShop : saves / loads
```

---

## 4. Rule → class and method

| Rule | Short rule | Class.method |
|------|-----------|--------------|
| M1 | Every item has a category | `MenuItem(…)` constructor |
| M2 | Names not empty, unique | `Menu.checkName` |
| M3 | Every size price > $0.00 | `MenuItem` constructor and `MenuItem.setSizePrice` |
| M4 | Each drink has its own sizes and prices; at least one size; off keeps the price | `MenuItem.setSizeOn`, `MenuItem` constructor |
| M5 | Money in int cents | all classes; text only from `Money.format` |
| M6 | Add-on prices ≥ $0.00 | `Menu.checkExtraPrice` |
| M7 | Names never change; no `\|` or `,` | `Menu.checkName` (and no `setName` method exists) |
| M8 | Add / subtract an amount on all sizes that are on, all or nothing | `MenuItem.addToAllSizes` / `subtractFromAllSizes` |
| P1 | Unit = size price + add-ons | `Menu.calculateUnitPrice` |
| P2 | Line = unit × quantity | `OrderLine.getLinePrice` |
| P3 | Total = sum of lines, no tax | `Order.getTotal` |
| P4 | Draft follows the current menu | `OrderLine.getUnitPrice` (not locked → asks the menu) |
| P5 | Lock prices on submit | `OrderLine.lockPrice` (called by `Order.submit`) |
| C1 | Size must be one the drink has | `Menu.checkCombination` (`item.hasSize`); `CustomerPanel` shows only `item.getSizes()` |
| C2 | TEA no Extra Shot | `Menu.checkCombination` |
| C3 | No add-on twice | `Menu.checkCombination` |
| Q1 | Quantity 1–20 | `OrderLine.setQuantity` |
| A1 | Cannot add an unavailable item | `Order.addLine` |
| A2 | Submit checks item and size availability again | `Order.submit` |
| E1 | Cannot submit an empty order | `Order.submit` |
| O1 | Only one draft | `CoffeeShop.startNewDraft` (one `draft` field) |
| O2 | Numbers from 1001, never reused | `CoffeeShop.startNewDraft` (`nextOrderNumber` is saved) |
| O3 | Draft gets its number when created | `CoffeeShop.startNewDraft` |
| O4 | Submitted → no edit, no second submit | `Order.requireDraft` (edit) and `Order.submit` (second submit) |
| O5 | Drafts are not in the queue, search, or sales | `CoffeeShop.findOrder` / `filterByStatus` (search only `orders`) |
| S1 | The four statuses | `OrderStatus` enum |
| S2 | Staff pick Preparing or Ready; skipping Preparing is allowed | `Order.moveTo`, `CoffeeShop.changeOrderStatus`, `StaffPanel` buttons |
| S3 | Same status again is an error | `Order.moveTo` |
| S4 | No going back | `Order.moveTo` |
| S5 | READY is final | `Order.moveTo` |
| S6 | Only submit leaves DRAFT | `Order.moveTo` |
| R1 | Completed = READY | `CoffeeShop.countCompleted` |
| R2 | Calculated fresh, counted once | `CoffeeShop.countCompleted` / `getSalesTotal` (loop, no stored total) |
| R3 | Sales use locked prices | `CoffeeShop.getSalesTotal` |
| D1 | Save everything | `DataStore.save` / `load` |
| D2 | Auto-save after each change | UI button code calls `DataStore.save` |
| D3 | Text, one record per line, `\|` separator | `DataStore.save` |
| D4 | Missing file → sample menu | `DataStore.load` + `Menu.createSample` |
| I1 | Typed price must look like 4.50 | `Money.parse` |
| I2 | Typed quantity must be a whole number | `CustomerPanel` (catches `NumberFormatException`) |
| I3 | Staff buttons need a selected order | `StaffPanel` |

---

## 5. Save-file format

Two plain text files in the `data/` folder. One record per line. Fields are separated by `|`.
Add-on names inside one field are separated by `,`. Names cannot contain `|` or `,` (M7).
Java tip: read with `line.split("\\|", -1)`. The `-1` keeps an empty last field (a line with no add-ons).

### `data/menu.txt`

```
ITEM|<name>|<CATEGORY>|<available true/false>|<smallCents>|<mediumCents>|<largeCents>|<SIZES that are on, SIZE1,SIZE2,...>
ADDON|<name>|<priceCents>
```

A price of `0` means that size never had a price. The `SIZE` lines were removed. *(changed after submission)*

Example:

```
ITEM|Latte|COFFEE|true|400|450|500|SMALL,MEDIUM
ITEM|Espresso|ESPRESSO|true|300|0|0|SMALL
ADDON|Oat Milk|60
```

Here Latte Large is turned off but keeps its $5.00 price for later (M4).

### `data/orders.txt`

```
NEXT|<nextOrderNumber>
ORDER|<number>|<STATUS>
LINE|<orderNumber>|<itemName>|<CATEGORY>|<SIZE>|<quantity>|<lockedUnitPriceCents>|<addOn1,addOn2,...>
```

Each `LINE` belongs to the `ORDER` with the same number. A `DRAFT` order has `lockedUnitPrice` 0 (P4).

Example:

```
NEXT|1004
ORDER|1001|READY
LINE|1001|Latte|COFFEE|MEDIUM|2|510|Oat Milk
ORDER|1003|DRAFT
LINE|1003|Green Tea|TEA|LARGE|1|0|
```

Here order 1001 is READY and keeps its agreed price of $5.10 each, even if the menu changes later.
Order 1003 is the saved draft, so its price comes from the menu again after loading.

---

## 6. How to test the model without Swing

`test/ModelTest.java` has a `main` method that builds `Menu.createSample()` and a `CoffeeShop`, then runs each test from the plan's checklist. Example:

```java
try {
    shop.getDraft().addLine(menu, "Espresso", Size.MEDIUM, new ArrayList<>(), 1);
    System.out.println("FAIL C1: no error");   // expected "Espresso does not come in Medium."
} catch (IllegalArgumentException e) {
    System.out.println("PASS C1: " + e.getMessage());
}
```
