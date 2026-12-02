# Steering Log

One line each time I ask Claude (my AI coding assistant) to build or change something:
what I asked for, what Claude did, and why.

| Date | What I asked for | What Claude did | Why |
|------|------------------|-----------------|-----|
| Wed Dec 2, 2026 | Set up the Java project and build the menu classes one at a time, with an explanation of each. | Made `src/model`, `src/data`, `src/ui`, `src/test` and `.gitignore`. Wrote `Category`, `Size`, `OrderStatus`, `Money`, `AddOn`, `MenuItem`, `Menu` and a `ModelTest`. Changed `.gitignore` from `data/` to `/data/`. Added `Size.getLabel()`. | `data/` would also have ignored `src/data/`, so `DataStore.java` would never be committed. Messages like "Set a price for Medium first." need "Medium", not "MEDIUM". |
| Wed Dec 2, 2026 | Build the full app: only Must features, beginner-level code, in 3 parts (model, save/load, Swing), with tests, a run command, this log, then run it, commit and push. | Added `OrderLine`, `Order`, `CoffeeShop`, `DataStore`, `CoffeeShopApp`, `CustomerPanel`, `StaffPanel`, `MenuPanel`, `run.sh`, `test.sh`, and save/load tests (78 tests). Rewrote `Money.parse` with a plain loop instead of a regex. Small screen changes from the prototype are listed below. | Keeps the code at CSC110 level, and each part was compiled and tested before the next one started. |

## Differences from `03-class-design.md` and the prototype

These came up while building. If I keep them, I should also update `03-class-design.md` (golden rule 4).

| What | Design / prototype | What the code does | Why |
|------|--------------------|--------------------|-----|
| `Size.getLabel()` | Not in the design. | `MEDIUM` → `"Medium"`. | Needed for messages. `name()` stays `"MEDIUM"` for the save file. |
| `OrderLine.getAddOnText()` | Not in the design. | `"Oat Milk, Vanilla Syrup"` for tables. | Used by the Customer table and tests. |
| `Money.parse` | Text like 4, 4.5, 4.50, $4.50. | Also accepts a leading minus (`-0.10`). | So "Set Oat Milk to -$0.10" shows the M6 message "Price cannot be negative.", as the plan's test expects. |
| M1 message | No text given. | "Please choose a category." | The design only says "throws". |
| Customer: change quantity | Qty is a text box inside the table. | Select a row, type the new quantity, click **Change quantity**. Remove works on the selected row. | Boxes inside a `JTable` need cell editors, which is beyond CSC110. |
| Menu: availability | Yes / No radio buttons in each table row. | Yes / No radio buttons in the **Sizes and prices** area for the selected drink. The table shows Yes / No as text. | Same reason: radio buttons inside a table need custom renderers. |
| Menu: add-on price | A "Set" button in each add-on row. | Select a row, type the new price, click **Set**. | Same reason. |
| F24 (+ Add / − Subtract) | In the prototype. | `MenuItem.addToAllSizes` / `subtractFromAllSizes` are built and tested, but there are no buttons. | F24 is a Should feature, and I asked for Must features only. |
| New messages | – | "Select a line first.", "Select an add-on first.", "Pick a drink first." | Like I3, buttons that need a selection explain what to do. |
