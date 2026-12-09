# Coffee Shop Order System

CSC110AB final project, written in Java with a Swing window.

## What the app does

- A **customer** picks drinks from the menu (size, add-ons, quantity) and submits an order.
- **Staff** see the order queue and move each order from **Submitted → Preparing → Ready**. They can find an order by number, filter by status, see a receipt, a sales summary, and how many of each drink were sold.
- On the **Menu** page, staff add and edit drinks and add-ons, remove drinks, change prices, and turn sizes or a drink on and off.
- Everything is saved to text files in `data/`, so it is still there next time.

## Who it is for

A small coffee shop: the customer at the counter (or a cashier helping them) and the staff who make the drinks.

## How to run it

You need **Java 17 or newer**. Check with `java -version`.

Open a terminal in the `coffee-shop` folder.

**Mac / Linux**

```
bash run.sh
```

**Windows** (Command Prompt, or double-click the file)

```
run.bat
```

The script compiles the code into `out/` and opens the app.

## How to run the tests

The tests check the rules in the model (no window needed). Each test prints PASS or FAIL, and the last line shows the totals, for example `129 passed, 0 failed`.

**Mac / Linux**

```
bash test.sh
```

**Windows**

```
test.bat
```

The tests use their own folders (`out-test/`, `out/test-data/`), so they never change the data in `data/`.

## Sample data

The repo includes `data/menu.txt` (188 drinks and 4 add-ons) and `data/orders.txt` (10 sample orders with different sizes, add-ons, quantities and statuses). The app opens with this data after a fresh download.

The app saves to these files after every change. To go back to the sample data, run `git checkout data/`.

## Code

- `src/model/` – the rules: `Category`, `Size`, `OrderStatus`, `Money`, `AddOn`, `MenuItem`, `Menu`, `OrderLine`, `Order`, `CoffeeShop`, `DrinkCount`
- `src/data/` – `DataStore` (save and load)
- `src/ui/` – Swing: `CoffeeShopApp` (main), `CustomerPanel`, `StaffPanel`, `MenuPanel`, and the soft Mac look: `Style`, `RoundButton`, `RoundPanel`, `RoundTextField`, `RoundComboBox`, `TickIcon`, `SoftTable`, `MessageBar`
- `src/test/` – `ModelTest`

## Features

- Menu with drinks, prices per size, paid add-ons, and availability
- Search drinks by name and filter by type
- Each drink has its own sizes and its own allowed add-ons (no Extra Shot on tea)
- Orders with many drink lines and quantities (1 to 20), editable until submitted
- Edit a drink in the order: change its size, add-ons or quantity (select it, then **Edit**)
- Checks that stop bad input, with a clear message (bad combinations, bad prices, unavailable drinks)
- Prices are locked when an order is submitted
- Order queue: find by order number, filter by status, receipt
- Sales summary: completed orders and **Sales total (all Ready orders)**. Orders have no date, so it is not a daily total.
- Drinks sold: how many of each drink, from Ready orders, most sold first
- Light and dark mode (remembered)
- Save and reopen all data from text files

## Documents

- `docs/02-project-plan.md`: project plan
- `docs/03-class-design.md`: class design
- `docs/prototype/index.html`: clickable HTML prototype
- `docs/04-ui-prototype.md`: what I learned from the prototype
- `docs/images/`: screenshots of the prototype
- `docs/next-steps.md`: my step-by-step guide until the final due date
- `docs/steering-log.md`: what I asked my AI assistant to build or change, and why
- `docs/concept-map.md`: the CSC110 concepts I used and where they are in my code
- `docs/final-writeup.md`: my final write-up
- `docs/slides/index.html` and `docs/slides.pdf`: my presentation slides
