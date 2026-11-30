# My Next Steps – Coffee Shop Order System

This is my step-by-step guide from now until the final project is due.
Each step says **what to do**, **why**, and **how I know it is done**.

Dates assume the final project is due **Mon Dec 14, 2026**. When I get the real dates, I will move the steps.

> **Golden rules for every step**
> 1. **Write the code myself and understand every line.** In Q&A, the teacher may ask "why is this here?"
>    (Also check my teacher's rules about using AI tools, and follow them.)
> 2. **Small steps.** Write one method → compile → test → then the next method.
> 3. **Commit after each working piece**, not once at the end. Commits show my progress.
> 4. **The plan is my map.** If I change a rule, I also update `02-project-plan.md` and `03-class-design.md`.

---

## Step 0 – Get ready for Monday (Sun Nov 29 – Mon Nov 30)

**What to do**
1. Open the link and check that all files are there:
   https://github.com/mateo123-art/coffee-shop/tree/plan-design-prototype
2. Open `docs/03-class-design.md` on GitHub. Check that the class diagram shows as a picture (not as text).
3. Read **section 3 "Rules I decided"** in `02-project-plan.md`. For each rule, say the "why" out loud in one sentence.
4. Read **section 4** in `04-ui-prototype.md` (what I found and changed).
5. Open `docs/prototype/index.html` and practice a short demo:
   pick Espresso (only Small is shown) → add a drink → show an error (Mocha is unavailable) → submit → Staff tab →
   Mark Ready → receipt → sales summary → Menu tab (turn a size off, + Add / − Subtract).
   Note: the tagged (submitted) version still has the old design. Section 7 of the plan lists what changed after it.

**Why**
The teacher grades the files, but in Q&A they check that **I** understand my decisions.

**Done when**
I can explain these 5 decisions without reading:
money in int cents, the 3 combination rules, status only forward one step, prices locked at submit, sales counted fresh from READY orders.

---

## Step 1 – Set up the Java project (Tue Dec 1, ~30 min)

**What to do**
1. Make these folders inside `coffee-shop`:
   ```
   src/model   src/data   src/ui   src/test
   ```
2. Every Java file starts with its package line, for example `package model;` for a file in `src/model`.
3. Add a file `.gitignore` in the project folder with these lines:
   ```
   out/
   data/
   *.class
   .DS_Store
   ```
4. Learn the two commands (run them in the `coffee-shop` folder):
   ```
   javac -d out src/model/*.java src/data/*.java src/test/*.java
   java -cp out test.ModelTest
   ```
   The first line **compiles** all files into the `out` folder. The second line **runs** the test program.
   (If I use an IDE like IntelliJ or VS Code, I can use its Run button instead.)

**Why**
Packages keep the model (rules) apart from the UI (Swing). That is a design requirement: **no Swing code in model classes**.
`.gitignore` stops compiled files and my test save files from going into GitHub.

**Done when**
An empty `ModelTest` with `System.out.println("Hello");` compiles and runs.
**Commit:** "Set up project folders".

---

## Step 2 – Menu classes (Tue Dec 1 – Wed Dec 2)

**What to do** (in this order, each in `src/model`)
1. `Category`, `Size`, `OrderStatus` – three small enums.
2. `Money` – `format(int cents)` first. `parse(String text)` comes after.
3. `AddOn` – 2 fields, constructor, getters, `setPrice`.
4. `MenuItem` – 5 fields (two of them are arrays: `sizePrices`, `sizeOn`); `getPrice`, `hasSize`, `getSizes`,
   `setSizePrice` (M3), `setSizeOn` (M4), `addToAllSizes` / `subtractFromAllSizes` (M8).
5. `Menu` – lists, `addItem`, `addAddOn`, `findItem`, `findAddOn`,
   `checkName` (M2, M7), `checkExtraPrice` (M6), `calculateUnitPrice` (P1), `checkCombination` (C1–C3), `createSample`.

**Why**
Everything else uses the menu. Orders need it to find items and calculate prices, so it must work first.

**How to test** (in `ModelTest`)
```java
Menu menu = Menu.createSample();
System.out.println(Money.format(menu.calculateUnitPrice("Latte", Size.MEDIUM, new ArrayList<>(List.of("Oat Milk"))))); // expect $5.10
```
Then try each bad input from the checklist (empty name, size price 0, negative add-on price, "Latte|Hot",
turning off Espresso's only size, subtracting $4.00 from Latte).
Print `PASS` or `FAIL` for each, as shown in section 6 of the class design.

**Tips**
- Money is always `int` cents. `Money.format`: `"$" + (c / 100) + "." + String.format("%02d", c % 100)`.
- Compare names with `equalsIgnoreCase`, not `==`.
- To throw an error: `throw new IllegalArgumentException("Price must be more than $0.00.");`
- Size arrays: `sizePrices[size.ordinal()]`. In `subtractFromAllSizes`, check **all** sizes in a first loop, then subtract in a second loop.
  Copy the **exact** message text from the plan.

**Done when** all menu tests print PASS.
**Commit:** "Add menu classes and tests".

---

## Step 3 – Order classes (Thu Dec 3 – Fri Dec 4)

**What to do**
1. `OrderLine` – fields, the normal constructor, `setQuantity` (Q1), `lockPrice` (P5), `isLocked`,
   `getUnitPrice(Menu)` (P4), `getLinePrice(Menu)` (P2).
2. `Order` – `requireDraft` (O4) first, then `addLine` (A1 + calls `checkCombination`), `changeQuantity`,
   `removeLine`, `getTotal` (P3), `submit` (O4, E1, A2, P5), `moveTo` (S2–S6), `buildReceipt`.
3. Add the two **load constructors** too (they are needed in Step 5).

**Why**
This is the heart of the project: requirements 2 and 3. Most of my rules live here.

**How to test** – the most important tests:
- 2 × Latte Medium Oat Milk → total `1020`.
- Submit, then `menu.findItem("Latte").setSizePrice(Size.MEDIUM, 999)` → the order total is **still** `1020`. (This proves P5.)
- After submit, `changeQuantity` → error "This order is submitted and cannot be changed."
- `moveTo(READY)` from SUBMITTED → works (skipping is allowed). `moveTo(PREPARING)` on a PREPARING order → "Order is already preparing."
- `addLine(menu, "Espresso", Size.MEDIUM, …)` → "Espresso does not come in Medium."

**Tips**
- In `addLine`, **check first, add last**. If a check fails, nothing must change.
- `lockPrice` uses the menu **one last time**. After that, `getUnitPrice` returns `lockedUnitPrice` and never asks the menu.
- For `moveTo`, compare positions with `status.ordinal()` (DRAFT=0, SUBMITTED=1, PREPARING=2, READY=3).

**Done when** all requirement-2 and requirement-3 tests in the plan print PASS.
**Commit:** "Add order classes and tests".

---

## Step 4 – The shop: queue, find, filter, summary (Sat Dec 5 – Sun Dec 6)

**What to do**
`CoffeeShop` – constructor, `startNewDraft` (O1–O3), `submitDraft`, `findOrder` (O5), `filterByStatus`,
`changeOrderStatus`, `countCompleted` and `getSalesTotal` (R1–R3), and the getters.

**Why**
The Swing screens will talk **only** to `CoffeeShop`. This keeps the UI simple: one object to call.

**How to test**
- Submit 3 orders. Check that the numbers are 1001, 1002, 1003.
- Move one to PREPARING then READY, and one straight to READY. `countCompleted()` → 2. Call it again → still 2 (R2: counted fresh, not added up).
- `findOrder(draft number)` → error (O5). `filterByStatus(null)` → all submitted orders.

**Tip**
`countCompleted` and `getSalesTotal` must **loop over the list every time**. There is **no** `int totalSales` field.
That is why each order is counted exactly once.

**Done when** all requirement-4 and requirement-5 tests print PASS.
**Commit:** "Add CoffeeShop queue and sales summary".

---

## Step 5 – Save and load (Mon Dec 7 – Tue Dec 8)

**What to do**
`DataStore` in `src/data`: `save(CoffeeShop)` writes `data/menu.txt` and `data/orders.txt`; `load()` reads them back.
Use the exact format in section 5 of the class design.

**Why**
Requirement 6. Without it, all orders are lost when the app closes.

**How to test**
1. Build a shop: change one price, submit 2 orders, move one to READY, and add a line to the draft.
2. `save`, then `load` into a **new** `CoffeeShop` object.
3. Compare: same orders, same lines, same locked prices, same statuses, same draft, and same next number.
4. Open the `.txt` files and read them. They should look like the examples in the design.

**Tips**
- Writing: `PrintWriter out = new PrintWriter(new FileWriter("data/orders.txt"));` – remember `out.close()`.
- Reading: `Scanner` or `BufferedReader`, one line at a time, then `line.split("\\|", -1)`.
  (`|` needs `\\` because `split` uses regex. `-1` keeps an empty last field for a line with no add-ons.)
- Text → enum: `Size.valueOf("MEDIUM")`. Text → int: `Integer.parseInt("510")`.
- Use the **load constructors**. They do not run the rules again. For example, a READY order is loaded as READY;
  it does not go through `moveTo`.
- If `data/menu.txt` does not exist → `Menu.createSample()` (rule D4).

**Done when** the save → load → compare test prints PASS.
**Commit:** "Add save and load".

---

## Step 6 – Swing screens (Wed Dec 9 – Fri Dec 11)

**What to do** (in `src/ui`, one tab per day)
1. **Wed – `CoffeeShopApp` + `MenuPanel`:** `main` loads the shop, builds a `JFrame` with a `JTabbedPane`.
   The Menu tab is the easiest, so I start there.
2. **Thu – `CustomerPanel`:** `JComboBox` for drinks, `JRadioButton` for sizes, `JCheckBox` for add-ons,
   `JTextField` for quantity, `JTable` for the draft, and the Add / Remove / Submit buttons.
3. **Fri – `StaffPanel`:** filter combo box, find box, queue `JTable`, Mark Preparing / Mark Ready buttons, receipt dialog, sales summary.

Use the prototype (`docs/prototype/index.html`) as my picture of each screen.

**Why**
The model already works and is tested, so Swing only has to **call methods and show the results**.

**The button pattern** (the same for every button):
```java
try {
    shop.submitDraft();
    store.save(shop);          // rule D2: save after every change
    refresh();                 // redraw tables and totals
} catch (RuntimeException e) {
    JOptionPane.showMessageDialog(this, e.getMessage());
}
```

**Tips**
- Never put a rule (like `qty > 20`) in the UI. The UI calls the model, and the model checks.
  The only UI checks are I2 (quantity text that is not a number) and I3 (no row selected).
- To start the app, compile `src/ui/*.java` too, then run `java -cp out ui.CoffeeShopApp`.
- Plain screens are fine. Working is more important than pretty.

**Done when** I can do every manual test from the plan **in the window**.
**Commit after each tab:** "Add Menu tab", "Add Customer tab", "Add Staff tab".

---

## Step 7 – Extras, only if there is time (Sat Dec 12)

In order: **F20** (change the size or add-ons of a draft line), then **F21** (per-item sales), then **F22** (remove a menu item).
F19 (saving the draft) is already done in Step 5.

**Why**
These are Should/Could features. If I am late, I **skip this step**. All Must features are more important.

---

## Step 8 – Final test and clean-up (Sun Dec 13)

**What to do**
1. Delete the `data` folder, start the app, and go through the **whole** manual test checklist in the plan.
   Tick each box. Write down anything that fails, fix it, and test again.
2. If I changed any rule or class, update `02-project-plan.md` and `03-class-design.md` to match the code.
3. Update `README.md`: how to compile and run, and 1–2 new screenshots of the **real** Swing app.
4. Run `ModelTest` one last time. Everything should print PASS.

**Why**
The teacher will test it like a user. It is better that I find the bugs first.

**Commit:** "Final testing and README".

---

## Step 9 – Submit (Mon Dec 14)

1. Make sure everything is pushed: `git status` should say "nothing to commit", and `git push` should say "Everything up-to-date".
2. If the teacher wants a tag (like this week), make one, for example:
   ```
   git tag -a final -m "Final project"
   git push origin final
   ```
3. Submit the link the teacher asks for.
4. Practice the demo once more: Menu tab → Customer tab (include one error) → Staff tab → close → reopen (data is still there).

---

## If I fall behind

| If I am late on… | Do this |
|------------------|---------|
| Step 2 or 3 | Ask the teacher or tutor early. These steps are the base for everything else. |
| Step 5 (saving) | Save only the menu and submitted orders first; add the draft later. |
| Step 6 (Swing) | Make plain screens: no colors, simple layouts (`BorderLayout`, `GridLayout`). |
| Any step | Skip Step 7. Never skip testing. |

## Quick git reminder

```
git add -A                      # pick all changed files
git commit -m "What I did"      # save a checkpoint
git push                        # send it to GitHub
git status                      # see what changed
```
