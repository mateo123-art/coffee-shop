# 04 – UI Prototype: What I Learned

**Prototype:** [`docs/prototype/index.html`](prototype/index.html). Open it in any browser. It uses fake data, and nothing is saved.
**Plan:** [`02-project-plan.md`](02-project-plan.md) · **Design:** [`03-class-design.md`](03-class-design.md)

The prototype has the same 3 tabs as the Swing app will have. I used only controls that Swing also has
(drop-down list = `JComboBox`, radio buttons = `JRadioButton` in a `ButtonGroup`, checkboxes = `JCheckBox`,
table = `JTable`, dialog = `JOptionPane` / `JDialog`), so the prototype shows only what I can really build.

Shortcut links: `index.html#staff` opens the Staff tab with a receipt, `index.html#menu` opens the Menu tab (with Latte Large turned off as an example),
`index.html#customer-espresso` shows that Espresso has only Small, and `index.html#customer-error` shows an error example.

---

## 1. My screens

### Customer tab
- **Left, "Add a drink":** drink list (unavailable items show "(unavailable)"), size buttons for **only the sizes the picked drink has**, each with its price ("Medium – $4.50"),
  add-on checkboxes with prices, quantity box, a price preview ("Price: $5.10 each → $10.20"), and the **Add to order** button.
- **Right, "Your order (draft #1005)":** a table with Qty (can be edited), Drink, Size, Add-ons, Unit, Line, and **Remove**.
  A line shows "(now unavailable)" or "(size now unavailable)" if staff turned the drink or its size off.
  The total is under it, with the **Submit order** button.
- **Message bar** at the top: red for errors, green for success.

![Customer tab showing the error "Sorry, Mocha is not available right now."](images/customer-error.png)

### Staff tab
- **Order queue:** Show filter (All / Submitted / Preparing / Ready), Find by order number, and a table of orders.
  Click a row to select it, then **Mark Preparing**, **Mark Ready**, or **View receipt**. A Submitted order can go straight to Ready.
- **Sales summary:** completed (READY) order count and sales total, plus a **Refresh summary** button.
- **Receipt dialog:** order number, status, each line with its add-ons and price each, and the total.

![Staff tab with the receipt for order #1001 and the sales summary](images/staff-receipt.png)

### Menu tab
- **Menu items:** name, category, availability as two radio buttons **Yes / No**, and the Small / Medium / Large prices
  ("–" = the drink does not have that size, "off ($5.00)" = turned off but the price is kept). Click a row to edit it.
  Under it is an **Add item** row: name, category, and Small / Medium / Large price boxes (leave a box empty if the drink does not have that size).
- **Sizes and prices: (drink)** for the selected drink: each size has an **On** checkbox, its price, and a new-price box with **Set**.
  Under it: one amount box with **+ Add** and **− Subtract** to change every size that is on.
- **Add-ons:** name, price, a new-price box and **Set**, and an **Add add-on** row.

![Menu tab: Latte selected, Large turned off but keeping its $5.00 price](images/menu-sizes.png)

---

## 2. Fake data used

| Order | Status | Lines | Total |
|-------|--------|-------|-------|
| #1001 | READY | 2 × Latte, Medium, Oat Milk | $10.20 |
| #1002 | READY | 1 × Espresso, Small | $3.00 |
| #1003 | PREPARING | 1 × Green Tea, Large, Vanilla Syrup · 1 × Latte, Small | $8.75 |
| #1004 | SUBMITTED | 2 × Mocha, Large, Whipped Cream | $11.80 |
| #1005 | DRAFT | 1 × Latte, Large, Extra Shot | $5.75 |

Menu prices (Small / Medium / Large): Latte $4.00 / $4.50 / $5.00, Mocha $4.50 / $5.00 / $5.50,
Espresso $3.00 / – / –, Green Tea $3.25 / $3.75 / $4.25. These give the same totals as the old base price + size extra prices.

Mocha is unavailable. The expected sales summary is **2 completed orders, $13.20**, and the prototype shows exactly that.

---

## 3. What I tested

I built the screens, then went through the manual test checklist in the plan (section 6) on the prototype.
Every price and every error message matched the plan:

| Test | Result |
|------|--------|
| 2 × Latte, Medium, Oat Milk | $5.10 each, $10.20 line ✔ |
| Espresso, Medium (C1) | "Espresso drinks come in Small only." ✔ *(rule changed later, see section 6)* |
| Green Tea + Extra Shot (C2) | "Tea drinks cannot have Extra Shot." ✔ |
| Quantity 0, 21, 1.5 (Q1) | "Quantity must be from 1 to 20." ✔ |
| Mocha while unavailable (A1) | "Sorry, Mocha is not available right now." ✔ |
| Latte made unavailable, then Submit (A2) | "Cannot submit: Latte is no longer available. Remove it first." ✔ |
| Submit empty order (E1) | "Add at least one drink before you submit." ✔ |
| Submit, then Latte price → $9.99 (P5) | The submitted order keeps $5.10 each ✔ |
| Next status on a READY order (S5) | "Order is already ready." ✔ *(button replaced later, see section 6)* |
| Find "abc", 9999, the draft number (O5) | "Please enter a number." / "No order with number …" ✔ |
| Size extra -0.10 (M6) | "Price cannot be negative." ✔ *(size extras removed later, see section 6)* |
| Item "Latte\|Hot" (M7), item "latte" (M2) | "Name cannot contain \| or ," / "An item with this name already exists." ✔ |

---

## 4. What was missing, confusing, or wrong, and what I changed

| # | Type | What I found | What I changed |
|---|------|--------------|----------------|
| 1 | Missing | Price boxes are **text**. The design had no rule for text like "abc" or "4.555", and no method to turn "4.50" into 450 cents. | New rule **I1**: "Please enter a price like 4.50." New method **`Money.parse(String)`** in the design. New test in the plan. |
| 2 | Missing | Quantity is also typed as text. "abc" or "1.5" would crash `Integer.parseInt` in Java. | New rule **I2**: the UI catches `NumberFormatException` and shows the **same** Q1 message, so the user sees one rule. Written in the design (`CustomerPanel`) and as a new test. |
| 3 | Missing | While building the Staff tab, I had to decide what **Next status** and **View receipt** do when no row is selected. The design did not say. | New rule **I3**: "Select an order first." Added to `StaffPanel` in the design and as a new test. |
| 4 | Wrong | The plan's test said "Try to change the quantity of order #1001". But the Staff tab correctly has **no edit controls** for submitted orders, so this test cannot be done on the screen. | Changed the plan: one test checks that the screen has no edit controls, and the O4 checks (`changeQuantity`, a second `submit`) now run in the **code test** (`ModelTest`). The model still throws the error, so the rule is enforced twice. |
| 5 | Confusing | The duplicate-name message said "An **item** with this name already exists." even when adding an **add-on**. | Two messages: "An item …" and "An add-on … with this name already exists." Added the add-on test to the plan. |
| 6 | Confusing | A draft line can hold an item that staff later make unavailable. In the design, the customer would only learn this when Submit fails. | The draft table now shows **"(now unavailable)"** next to that drink, so the customer knows before clicking Submit. Added to `CustomerPanel` in the design. |
| 7 | Missing | The design had no way for the customer to see the price before clicking Add. | Added a **price preview** under the quantity ("Price: $5.10 each → $10.20"). It uses the same `Menu.calculateUnitPrice`, so no new rule was needed. |
| 8 | Kept on purpose | Unavailable drinks can still be **picked** in the list, and the error appears only after clicking Add. | Not changed. Swing's `JComboBox` cannot easily grey out one item. The list shows "(unavailable)", and the A1 message explains why. |
| 9 | Kept on purpose | Espresso can still be set to Medium or Large; the C1 error appears after clicking Add. | Not changed at the time. **Changed later** (section 6): each drink now has its own sizes, and only those are shown. |

---

## 5. Changes made to the other files

- `02-project-plan.md`: added rules **I1, I2, I3**, added them to the requirement map, and added 5 new tests. The O4 tests are now code tests.
- `03-class-design.md`: added **`Money.parse`** (with the class diagram), the I1–I3 rows in the rule table, and more detail for `CustomerPanel` and `StaffPanel`.
- `prototype/index.html`: separate duplicate-name messages for items and add-ons, and the shortcut links for screenshots.

---

## 6. Changes after submission (Mon Nov 30, 2026)

These changes came after the `plan-design-prototype` tag was submitted. The tag was not moved.
The full list of rule changes is in section 7 of the plan.

**What changed in the prototype**

| Tab | Before | Now |
|-----|--------|-----|
| Customer | All three size buttons for every drink, with the shared extra price. | Only the sizes the picked drink has, each with its own price. Espresso shows only Small. |
| Customer | Draft line showed "(now unavailable)" only for a drink. | Also "(size now unavailable)" if staff turn that size off. |
| Staff | One **Next status ▶** button, one step at a time. | **Mark Preparing** and **Mark Ready**. Submitted → Ready is allowed. |
| Menu | Available checkbox, base price, shared size extras table. | Yes / No radio buttons, a price for each size, an On checkbox for each size, and **+ Add** / **− Subtract** for all sizes of one drink. |

**What I tested again**

I ran the updated test checklist from the plan (section 6) on the new prototype. All 55 checks passed, for example:

| Test | Result |
|------|--------|
| Pick Espresso on the Customer tab | Only the Small button is shown ✔ |
| Add Chai with Small $3.50, Medium empty, Large $4.50 | Customer tab shows Small and Large for Chai ✔ |
| Add an item with all size boxes empty (M4) | "A drink needs at least one size." ✔ |
| Turn off Espresso Small, its only size (M4) | "A drink needs at least one size." ✔ |
| Turn on Espresso Medium, no price yet (M4) | "Set a price for Medium first." ✔ |
| Turn Latte Large off, then on again (M4) | Price is $5.00 again ✔ |
| Latte with Large off, + Add $0.25 (M8) | $4.25 / $4.75 / Large stays $5.00 ✔ |
| Latte − Subtract $4.00 (M8) | "Cannot subtract $4.00: Small would be $0.00 or less." and no price changed ✔ |
| Amount 0 (M8) | "Amount must be more than $0.00." ✔ |
| Latte Small price 0.00 (M3) | "Price must be more than $0.00." ✔ |
| Espresso, Medium in code (C1) | "Espresso does not come in Medium." ✔ |
| Medium Latte in draft, Medium turned off, Submit (A2) | "(size now unavailable)", then "Cannot submit: Medium Latte is no longer available. Remove it first." ✔ |
| Submitted order → Mark Ready (S2) | Ready ✔ |
| Preparing order → Mark Preparing (S3) | "Order is already preparing." ✔ |
| Ready order → Mark Ready or Mark Preparing (S5) | "Order is already ready." ✔ |
| Mocha set to No, then Yes (F2) | "(unavailable)" shown, then removed ✔ |
| All old price tests (2 × Medium Latte + Oat Milk, P4, P5, sales $13.20) | Same totals as before ✔ |

**Things I decided while building it**

| What I found | What I decided |
|--------------|----------------|
| If a size can be turned off, what is its price when it is turned on again? | It keeps its old price (M4). A size that never had a price must get one first. |
| Should "add / subtract" change sizes that are off? | No, only sizes that are on. Sizes that are off keep their saved price. |
| A subtraction can make only one size go to $0.00. | All or nothing: nothing changes, and the message names the size (M8). |
| Clicking Yes / No in a menu row should not also select that row. | In the prototype, clicking the radio buttons does not change the selected drink. |
