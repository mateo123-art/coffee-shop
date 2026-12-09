# 02 – Project Plan: Coffee Shop Order System

**Course:** CSC110AB final project
**Language:** Java (Swing for the user interface)
**Plan date:** Sun Nov 29, 2026

---

## 1. Goal

A Java desktop app for a small coffee shop. In one app:

- **Menu panel (staff):** set up drinks, the sizes each drink comes in, the price of each size, add-ons, and availability.
- **Customer panel:** build a drink order, change it, and submit it.
- **Staff panel:** see the order queue, mark orders Preparing or Ready, view receipts and the sales summary.

All data is saved to files and loaded again when the app starts.

---

## 2. Features

Priority: **Must** = needed to meet the official requirements.
**Should** = important, build it if time allows. **Could** = extra, only if there is time left.

| ID  | Feature | Priority |
|-----|---------|----------|
| F1  | Add a menu item (name, category, and a price for each size it comes in) *(changed after submission)* | Must |
| F2  | Set a menu item's availability with two options, Yes and No *(changed after submission)* | Must |
| F3  | For each drink: turn each size (Small, Medium, Large) on or off, and set each size's price separately *(changed after submission)* | Must |
| F4  | Add an add-on (name, price) and edit its price | Must |
| F5  | Add a drink line to the draft order: item, size, add-ons, quantity | Must |
| F6  | Change the quantity of a line in the draft | Must |
| F7  | Remove a line from the draft | Must |
| F8  | Show each line price and the order total, updated after every change | Must |
| F9  | Check every rule and show a clear error message (see section 3) | Must |
| F10 | Submit the order: lock prices, give status SUBMITTED, put it in the queue | Must |
| F11 | Block editing and second submit of a submitted order | Must |
| F12 | Change an order's status: staff pick Preparing or Ready directly, so they can skip Preparing *(changed after submission)* | Must |
| F13 | Find an order by its number | Must |
| F14 | Filter the queue by status | Must |
| F15 | Show a receipt for one order | Must |
| F16 | Sales summary: number of READY orders and total sales | Must |
| F17 | Save menu and orders to files; load them when the app starts | Must |
| F18 | Swing window with tabs: Customer, Staff, Menu | Must |
| F19 | Save and reopen the draft order | Should |
| F20 | Change the size or add-ons of a line that is already in the draft **✔ Done (Dec 9)** *(also the quantity: select a line, click Edit, then Save changes; `Order.changeLine`)* | Should |
| F21 | Sales summary per item (how many of each drink were sold) **✔ Done (Dec 9)** *(READY orders only, most sold first; `CoffeeShop.getDrinksSold`)* | Could |
| F22 | Remove an item from the menu (only if the draft does not use it) | Could |
| F23 | Payment, user accounts, online ordering | Won't (optional in the requirements, no time) |
| F24 | For each drink: add an amount to all its sizes at once, or subtract an amount from all its sizes at once *(changed after submission)* | Should |

---

## 3. Rules I decided

The official requirements leave these rules open. I chose them myself.
Each rule has an ID so the class design (file 03) and the tests can point to it.

### Menu rules

| ID | Rule | Why I chose it |
|----|------|----------------|
| M1 | Every menu item has a **category**: COFFEE, ESPRESSO, or TEA. | Rule C2 uses the category, so adding a new tea does not need new rule code. |
| M2 | Item and add-on names cannot be empty and must be unique (ignore upper/lower case). | Two items called "Latte" would confuse the customer and the save file. |
| M3 | Every size price must be more than $0.00. Message: "Price must be more than $0.00." *(changed after submission)* | A drink cannot be free. |
| M4 | The sizes are Small, Medium, Large. **Each drink** has its own price for each size, and its own sizes turned on or off. A drink must have **at least one size** on ("A drink needs at least one size."). A size that is turned off **keeps its price**, so turning it on again brings the old price back. A size that never had a price cannot be turned on ("Set a price for Medium first."). *(changed after submission)* | Real drinks differ (Espresso is Small only). One price per size is simpler than base price + shared extras, and easy to explain. |
| M5 | Money is stored as **int cents** ($4.50 is stored as 450). | `double` can give rounding errors (0.1 + 0.2 ≠ 0.3). Int math is always exact. |
| M6 | Add-on prices must be $0.00 or more. *(changed after submission)* | An add-on may be free (for example, "No ice"), but never negative. |
| M7 | A name cannot be changed after it is created, and it cannot contain `\|` or `,`. | A draft line finds its item by name, so a rename would break it. `\|` and `,` are separators in the save file. |
| M8 | Staff can **add** an amount to, or **subtract** an amount from, every size of one drink at once. Only sizes that are **on** change. The amount must be more than $0.00 ("Amount must be more than $0.00."). If a subtraction would make any size $0.00 or less, **nothing changes** ("Cannot subtract $1.00: Small would be $0.00 or less."). *(changed after submission)* | All or nothing: staff never end up with half the prices changed. Sizes that are off keep their saved price, as M4 says. |

### Price rules

| ID | Rule | Why I chose it |
|----|------|----------------|
| P1 | **Unit price** = the drink's price for that size + sum of add-on prices. *(changed after submission)* | One clear formula. |
| P2 | **Line price** = unit price × quantity. | |
| P3 | **Order total** = sum of all line prices. There is no tax and no tip. | Tax adds rounding questions and is not in the requirements. |
| P4 | A **draft** follows the current menu prices. If staff change a price, the draft total changes too. | The customer has not agreed to the price yet. |
| P5 | On **submit**, each line copies the item name, size, add-on names, and unit price into itself. After that, the line never reads the menu again. | This is how "later menu-price changes cannot change agreed prices" (requirement 3) is met. |

### Combination and input rules

| ID | Rule | Error message |
|----|------|---------------|
| C1 | The size must be one that the drink has (M4). The Customer tab shows only those sizes, and the model checks it again. *(changed after submission)* | "Espresso does not come in Medium." |
| C2 | TEA drinks cannot have the Extra Shot add-on. | "Tea drinks cannot have Extra Shot." |
| C3 | The same add-on cannot be picked twice on one line. | "Each add-on can be added only once." |
| Q1 | Quantity must be from 1 to 20. | "Quantity must be from 1 to 20." |
| A1 | An unavailable item cannot be added to the draft. | "Sorry, Latte is not available right now." |
| A2 | Submit checks every line again. If an item, or the line's size, is unavailable now, submit is rejected. The draft table shows "(now unavailable)" or "(size now unavailable)" so the customer knows before clicking Submit. *(changed after submission)* | "Cannot submit: Latte is no longer available. Remove it first." / "Cannot submit: Medium Latte is no longer available. Remove it first." |
| E1 | An empty order cannot be submitted. | "Add at least one drink before you submit." |
| I1 | A typed price must be a number with up to 2 decimals (4, 4.5, 4.50, $4.50). *(added after the prototype)* | "Please enter a price like 4.50." |
| I2 | A typed quantity that is not a whole number counts as a bad quantity. *(added after the prototype)* | "Quantity must be from 1 to 20." |
| I3 | Staff buttons need a selected order. *(added after the prototype)* | "Select an order first." |

### Order rules

| ID | Rule | Why I chose it |
|----|------|----------------|
| O1 | There is only **one draft** at a time. | A single shop counter. This keeps the Customer panel simple. |
| O2 | Order numbers start at **1001** and go up by 1. A number is never reused, even after a restart. | Each order can be found by one unique number. The next number is saved in the file. |
| O3 | The draft gets its number when it is created. | The saved draft can then be written to the file in the same way as other orders. |
| O4 | After submit, an order **cannot be edited** and **cannot be submitted again**. | Requirement 3. |
| O5 | Draft orders are not in the queue, cannot be found by number, and do not count in sales. | A draft is not a real order yet. |

### Status rules

| ID | Rule | Error message |
|----|------|---------------|
| S1 | Statuses: DRAFT → SUBMITTED → PREPARING → READY. | |
| S2 | Staff pick the new status directly with two buttons, **Mark Preparing** and **Mark Ready**. Skipping Preparing (SUBMITTED → READY) is allowed. *(changed after submission)* | |
| S3 | Picking the status the order already has is an error. *(changed after submission)* | "Order is already preparing." |
| S4 | No going back. | "Cannot go back." |
| S5 | READY is the last status. | "Order is already ready." |
| S6 | Only submit can move an order from DRAFT to SUBMITTED. New orders always start as SUBMITTED. | "Submit the order first." |

### Sales rules

| ID | Rule | Why I chose it |
|----|------|----------------|
| R1 | **Completed** means status READY. | Requirement 5 says to use ready orders. |
| R2 | The summary is **calculated fresh** from the order list each time. It is not a running total. | Each order is counted exactly once, even if the summary is opened 10 times or the app restarts. |
| R3 | Sales total = sum of the locked totals of READY orders. | Uses agreed prices, not today's menu prices. |

### Save rules

| ID | Rule | Why I chose it |
|----|------|----------------|
| D1 | The app saves the menu, all orders (including the draft), their lines, locked prices, statuses, and the next order number. | Requirement 6. |
| D2 | Save happens automatically after every change (add, submit, status change, menu edit, size on/off, add/subtract). | The user cannot forget to save. |
| D3 | Files are plain text with one record per line, fields separated by `\|`. | Easy to read and check by hand. The format is in file 03. |
| D4 | If a file is missing, the app starts with a sample menu and no orders. | First start works without setup. |

---

## 4. Requirement → feature map

| Requirement | Features | Rules |
|-------------|----------|-------|
| 1. Configure menu items, prices, sizes, paid add-ons, availability | F1, F2, F3, F4, F22, F24 | M1–M8 |
| 2. Build an order with many lines and quantities, edit before submit, calculate line prices and total | F5, F6, F7, F8, F20 | P1–P4, O1 |
| 3. Reject invalid combinations, nonpositive quantities, unavailable items; submitted order cannot be edited or submitted again; later price changes do not change it | F9, F10, F11 | C1–C3, Q1, A1, A2, E1, O4, P5, I1–I3 |
| 4. Move orders submitted → preparing → ready by documented rules; find by number; filter by status | F12, F13, F14 | S1–S6, O2, O5 |
| 5. Receipt; sales summary with completed count and totals, ready orders counted once | F15, F16, F21 | R1–R3 |
| 6. Save and reopen menu, orders, selections, agreed prices, statuses | F17, F19 | D1–D4 |
| Customer and staff panels in one app | F18 | |
| Optional: payments, accounts, online | F23 (not built) | |

---

## 5. Build order and calendar

The final due date is **assumed to be Mon Dec 14, 2026**. I will update this when I get the real dates.
Order: **model and rules first, then saving, then Swing.** Each step is tested (with a small `main` test class) before the next step starts.

| Dates | Step | Features | Done when |
|-------|------|----------|-----------|
| Sun Nov 29 – Mon Nov 30 | Plan, class design, HTML prototype | – | Tag `plan-design-prototype` pushed |
| Tue Dec 1 – Wed Dec 2 | Menu model: `Category`, `Size`, `AddOn`, `MenuItem`, `Menu` | F1–F4, F24 | Can build the sample menu in code; M2, M3, M4 and M8 errors work |
| Thu Dec 3 – Fri Dec 4 | Order model: `OrderLine`, `Order`, `OrderStatus`, all checks | F5–F11 | Tests for C1–C3, Q1, A1, A2, E1, O4, P1–P5 pass |
| Sat Dec 5 – Sun Dec 6 | `CoffeeShop` (queue): status changes, find, filter, receipt, sales summary | F12–F16 | Tests for S1–S6 and R1–R3 pass |
| Mon Dec 7 – Tue Dec 8 | Saving: `DataStore` save and load | F17, F19 | Save, close, reopen, and everything is the same |
| Wed Dec 9 – Fri Dec 11 | Swing: Menu tab, Customer tab, Staff tab | F18 | Every manual test in section 6 can be done in the window |
| Sat Dec 12 | Should / Could features if time | F20, F21, F22 (F24 is built with the menu model, since it is small) | |
| Sun Dec 13 | Full manual test run, fix bugs, update README and screenshots | – | All tests in section 6 pass |
| Mon Dec 14 | Submit final project | – | |

**If I fall behind:** skip all Should/Could features first. Swing screens can be plain (no colors), as long as every Must feature works.

---

## 6. Manual test checklist

Start each group from the sample menu (prices are Small / Medium / Large):

| Drink | Category | Small | Medium | Large |
|-------|----------|-------|--------|-------|
| Latte | COFFEE | $4.00 | $4.50 | $5.00 |
| Mocha | COFFEE | $4.50 | $5.00 | $5.50 |
| Espresso | ESPRESSO | $3.00 | – (off) | – (off) |
| Green Tea | TEA | $3.25 | $3.75 | $4.25 |

Add-ons: Extra Shot $0.75, Oat Milk $0.60, Vanilla Syrup $0.50, Whipped Cream $0.40.

### Requirement 1 – Configure the menu
- [ ] Add item "Chai", TEA, Small $3.50, Medium empty, Large $4.50 → expect it in the menu list, and the Customer panel shows only Small and Large for Chai.
- [ ] Add item with empty name → expect "Name cannot be empty."
- [ ] Add item "latte" (already exists) → expect "An item with this name already exists."
- [ ] Add add-on "oat milk" (already exists) → expect "An add-on with this name already exists."
- [ ] Type price "abc" → expect "Please enter a price like 4.50." (I1)
- [ ] Add item "Flat White" with all three price boxes empty → expect "A drink needs at least one size." (M4)
- [ ] Set the Latte Small price to $0.00 → expect "Price must be more than $0.00." (M3)
- [ ] Set the Oat Milk price to -$0.10 → expect "Price cannot be negative." (M6)
- [ ] Add item "Latte|Hot" → expect "Name cannot contain | or ," (M7)
- [ ] Set the Latte Medium price to $4.70 → expect a new Medium Latte to cost $4.70. Small and Large do not change.
- [ ] Turn Latte Large off → expect the Customer panel to show only Small and Medium for Latte. (M4)
- [ ] Turn Latte Large on again → expect its price to be $5.00 again. (M4)
- [ ] Turn off Espresso Small (its only size) → expect "A drink needs at least one size." (M4)
- [ ] Turn on Espresso Medium (it has no price) → expect "Set a price for Medium first." (M4)
- [ ] Latte: add $0.25 → expect $4.25 / $4.75 / $5.25. Subtract $0.25 → expect $4.00 / $4.50 / $5.00 again. (M8)
- [ ] Latte with Large off: add $0.25 → expect Small and Medium to change and Large to stay $5.00. (M8)
- [ ] Latte: subtract $4.00 → expect "Cannot subtract $4.00: Small would be $0.00 or less." and **no** price changes. (M8)
- [ ] Add or subtract $0.00 → expect "Amount must be more than $0.00." (M8)
- [ ] Add add-on "Caramel" $0.55 → expect it as a choice in the Customer panel.
- [ ] Set Mocha's availability to **No** → expect the Customer panel to show Mocha as "(unavailable)". Set it to **Yes** → the note goes away. (F2)

### Requirement 2 – Build and edit an order, calculate prices
- [ ] Add 2 × Latte, Medium, Oat Milk → expect unit $5.10, line $10.20, total $10.20.
- [ ] Add 1 × Espresso, Small → expect line $3.00, total $13.20.
- [ ] Change the Latte quantity to 3 → expect line $15.30, total $18.30.
- [ ] Remove the Espresso line → expect total $15.30.
- [ ] Staff change the Latte Medium price to $4.70 while the order is a draft → expect the draft unit price $5.30 (P4).
- [ ] Pick Espresso on the Customer tab → expect only the Small size button. (C1)

### Requirement 3 – Reject bad input, lock submitted orders
- [ ] In code test, add Espresso, Medium → expect "Espresso does not come in Medium." (C1) (The screen cannot pick it.)
- [ ] Add Green Tea with Extra Shot → expect "Tea drinks cannot have Extra Shot." (C2)
- [ ] Add a line with Oat Milk twice (in code test) → expect "Each add-on can be added only once." (C3)
- [ ] Type quantity "abc" or "1.5" → expect "Quantity must be from 1 to 20." (I2)
- [ ] Quantity 0 → expect "Quantity must be from 1 to 20." Also try -1 and 21 → same message. Try 1 and 20 → accepted. (Q1)
- [ ] Add Mocha while it is unavailable → expect "Sorry, Mocha is not available right now." (A1)
- [ ] Draft has Latte, staff set Latte to No, click Submit → expect "Cannot submit: Latte is no longer available. Remove it first." (A2)
- [ ] Draft has a Medium Latte, staff turn Latte Medium off → expect "(size now unavailable)" in the draft table. Click Submit → expect "Cannot submit: Medium Latte is no longer available. Remove it first." (A2)
- [ ] Submit an empty order → expect "Add at least one drink before you submit." (E1)
- [ ] Submit a valid order → expect status SUBMITTED, a number like #1001, and a new empty draft.
- [ ] Look at order #1001 on the Staff tab → expect no quantity box and no Remove button (the screen cannot edit it).
- [ ] In code test, call `changeQuantity` on order #1001 → expect "This order is submitted and cannot be changed." (O4)
- [ ] In code test, call `submit` on order #1001 again → expect "This order is already submitted." (O4)
- [ ] Change the Latte Medium price to $9.99 → expect order #1001 to still show the old prices and total. (P5)

### Requirement 4 – Status, find, filter
- [ ] Order #1001 SUBMITTED, click Mark Preparing → expect PREPARING. Click Mark Ready → expect READY.
- [ ] Another SUBMITTED order, click Mark Ready → expect READY (skipping Preparing is allowed). (S2)
- [ ] PREPARING order, click Mark Preparing → expect "Order is already preparing." (S3)
- [ ] READY order, click Mark Ready or Mark Preparing → expect "Order is already ready." (S5)
- [ ] In code test, set PREPARING → SUBMITTED → expect "Cannot go back." (S4)
- [ ] In code test, set the draft to READY → expect "Submit the order first." (S6)
- [ ] Submit a new order → expect it to start as SUBMITTED. (S6)
- [ ] Find order 1001 → expect that order. Find 9999 → expect "No order with number 9999." Find "abc" → expect "Please enter a number."
- [ ] Click Mark Ready with no row selected → expect "Select an order first." (I3)
- [ ] Find the draft's number → expect "No order with number …" (O5)
- [ ] Filter PREPARING → expect only PREPARING orders. Filter ALL → expect all submitted orders.

### Requirement 5 – Receipt and sales summary
- [ ] Open the receipt for #1001 → expect order number, status, each line (qty, item, size, add-ons, line price), and the total.
- [ ] Make 3 orders: one READY ($10.20), one READY ($3.00), one PREPARING ($5.00) → expect summary "Completed orders: 2, Sales total: $13.20".
- [ ] Open the summary 3 times → expect the same numbers each time. (R2)
- [ ] Restart the app, open the summary → expect the same numbers. (R2)
- [ ] Change the menu prices, open the summary → expect the same total. (R3)

### Requirement 6 – Save and reopen
- [ ] Make menu changes (turn Latte Large off, set Mocha Small to $4.60), 2 submitted orders in different statuses, and a draft with 1 line. Close the app and open it again → expect the same menu (Latte Large still off, with its $5.00 price kept), the same orders with the same lines, add-ons, prices, and statuses, and the same draft.
- [ ] After reopening, submit a new order → expect the next number (not a reused one). (O2)
- [ ] Delete the save files and start the app → expect the sample menu and no orders. (D4)

---

## 7. Changes after submission (Mon Nov 30, 2026)

The version tagged `plan-design-prototype` was submitted before these changes. The tag was not moved.
Rules marked *(changed after submission)* above are new or different.

| What changed | Before | Now | Rules / features |
|---|---|---|---|
| Sizes per drink | All drinks had all three sizes; Espresso was blocked by a special rule (C1). | Each drink has its own sizes on or off. The Customer tab shows only those sizes. | M4, C1, A2, F3 |
| Size prices | Base price + one shared size extra for all drinks. | Each drink has its own price for each size. | M3, M4, M6, P1, F1, F3 |
| Add / subtract | – | Change every size of one drink by one amount, all or nothing. | M8, F24 |
| Availability | One checkbox. | Two options: Yes and No. | F2 |
| Order status | One "Next status" button, one step at a time. | "Mark Preparing" and "Mark Ready" buttons; Preparing can be skipped. New orders still start as SUBMITTED. | S2, S3, S6, F12 |
