# Steering Log

One line each time I ask Claude (my AI coding assistant) to build or change something:
what I asked for, what Claude did, and why.

| Date | What I asked for | What Claude did | Why |
|------|------------------|-----------------|-----|
| Wed Dec 2, 2026 | Set up the Java project and build the menu classes one at a time, with an explanation of each. | Made `src/model`, `src/data`, `src/ui`, `src/test` and `.gitignore`. Wrote `Category`, `Size`, `OrderStatus`, `Money`, `AddOn`, `MenuItem`, `Menu` and a `ModelTest`. Changed `.gitignore` from `data/` to `/data/`. Added `Size.getLabel()`. | `data/` would also have ignored `src/data/`, so `DataStore.java` would never be committed. Messages like "Set a price for Medium first." need "Medium", not "MEDIUM". |
| Wed Dec 2, 2026 | Build the full app: only Must features, beginner-level code, in 3 parts (model, save/load, Swing), with tests, a run command, this log, then run it, commit and push. | Added `OrderLine`, `Order`, `CoffeeShop`, `DataStore`, `CoffeeShopApp`, `CustomerPanel`, `StaffPanel`, `MenuPanel`, `run.sh`, `test.sh`, and save/load tests (78 tests). Rewrote `Money.parse` with a plain loop instead of a regex. Small screen changes from the prototype are listed below. | Keeps the code at CSC110 level, and each part was compiled and tested before the next one started. |
| Wed Dec 2, 2026 | Customer tab: only show the sizes and add-ons the picked drink can have (no Extra Shot for a tea), update right away when the drink changes, and keep the rule in the model. | The size buttons and add-on checkboxes are rebuilt from the picked drink every time it changes. The model still checks it: new rule **C4** in `Menu.checkCombination` ("Mocha cannot have Oat Milk."), C2 kept, and `Order.submit` checks again ("Cannot submit: Latte can no longer have Whipped Cream. Remove it first."). The draft table shows "(Whipped Cream now unavailable)". | Customers should not see choices that only lead to an error, but the screen is not a safe place for rules. The model must still stop a bad order, for example if staff change the menu while a draft is open. |
| Wed Dec 2, 2026 | Make the app look like a Mac app: Aqua look and feel, the Mac system font, clean spacing, soft colors, no big library. | New class `ui/Style`: sets the system look and feel (Aqua on a Mac), the Mac system font (San Francisco, `.AppleSystemUIFont`) for every component, a soft gray background, "cards" with thin rounded lines instead of titled borders, taller table rows with light lines, and the red/green message bar (moved here from the three panels). Light mode is forced so the colors always match. No library added. | Java on a Mac already used Aqua, but with the old font Lucida Grande, which made it look dated. One `Style` class keeps the look in one place and removed copied code from the panels. |
| Wed Dec 2, 2026 | Menu tab: when adding a drink, pick its sizes and the add-ons it can have; change them later for any drink; save them. | New rule **M9**: each `MenuItem` has a list of allowed add-on names. `Menu.addItem` now takes that list, and the new `Menu.setAddOnAllowed` changes it (a tea can never allow Extra Shot, C2). New "New drink" form: a checkbox and price box for each size, plus add-on checkboxes. The "Edit" area has add-on checkboxes for the selected drink. A new add-on starts allowed on every drink. The `ITEM` line in `menu.txt` has a new last field with the allowed add-ons. An older `menu.txt` without it still loads (all add-ons allowed, except Extra Shot on tea). 91 tests. | Not every drink should get every add-on. Saving the list keeps it after a restart (D1). Reading old files means my saved data is not lost. |

## Differences from `03-class-design.md` and the prototype

These came up while building. If I keep them, I should also update `03-class-design.md` (golden rule 4).

| What | Design / prototype | What the code does | Why |
|------|--------------------|--------------------|-----|
| `Size.getLabel()` | Not in the design. | `MEDIUM` → `"Medium"`. | Needed for messages. `name()` stays `"MEDIUM"` for the save file. |
| `OrderLine.getAddOnText()` | Not in the design. | `"Oat Milk, Vanilla Syrup"` for tables. | Used by the Customer table and tests. |
| `Money.parse` | Text like 4, 4.5, 4.50, $4.50. | Also accepts a leading minus (`-0.10`). | So "Set Oat Milk to -$0.10" shows the M6 message "Price cannot be negative.", as the plan's test expects. |
| M1 message | No text given. | "Please choose a category." | The design only says "throws". |
| Customer: change quantity | Qty is a text box inside the table. | Select a row, type the new quantity, click **Change quantity**. Remove works on the selected row. | Boxes inside a `JTable` need cell editors, which is beyond CSC110. |
| Menu: availability | Yes / No radio buttons in each table row. | Yes / No radio buttons in the **Edit** area for the selected drink. The table shows Yes / No as text. | Same reason: radio buttons inside a table need custom renderers. |
| Menu: add-on price | A "Set" button in each add-on row. | Select a row, type the new price, click **Set**. | Same reason. |
| F24 (+ Add / − Subtract) | In the prototype. | `MenuItem.addToAllSizes` / `subtractFromAllSizes` are built and tested, but there are no buttons. | F24 is a Should feature, and I asked for Must features only. |
| New rules M9 and C4 | Not in the plan or design. | Each drink has a list of allowed add-ons (M9). An order line can only use allowed add-ons (C4): "Mocha cannot have Oat Milk." Checked again on submit. | Asked for on Dec 2 (see the log above). |
| `menu.txt` format | `ITEM\|name\|CATEGORY\|available\|small\|medium\|large\|SIZES` | One more field at the end: the allowed add-ons, for example `\|Extra Shot,Oat Milk`. | Saves M9. Older files without it still load. |
| `Style` class | Not in the design. | The Mac look, font, colors, cards, tables and message bar for all panels. | Asked for on Dec 2. |
| New messages | – | "Select a line first.", "Select an add-on first.", "Pick a drink first." | Like I3, buttons that need a selection explain what to do. |
