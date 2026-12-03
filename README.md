# Coffee Shop Order System

CSC110AB final project, written in Java (Swing user interface later).

The app lets a customer build a drink order and lets staff move orders
through the steps **submitted → preparing → ready**.

## How to run

You need Java 17 or newer (`java -version`). In the `coffee-shop` folder:

```
./run.sh     # compiles and starts the app
./test.sh    # compiles and runs the rule tests (prints PASS / FAIL)
```

The app saves to the `data/` folder after every change. Delete that folder to start again with the sample menu.

## Code

- `src/model/` – the rules: `Category`, `Size`, `OrderStatus`, `Money`, `AddOn`, `MenuItem`, `Menu`, `OrderLine`, `Order`, `CoffeeShop`
- `src/data/` – `DataStore` (save and load)
- `src/ui/` – Swing: `CoffeeShopApp` (main), `CustomerPanel`, `StaffPanel`, `MenuPanel`, and the soft Mac look: `Style`, `RoundButton`, `RoundPanel`, `RoundTextField`, `MessageBar`
- `src/test/` – `ModelTest`

## Features

- Menu with items, prices, sizes, paid add-ons, and availability
- Orders with many drink lines and quantities, editable until submitted
- Checks that stop bad input (bad combinations, quantity 0 or less, unavailable items)
- Prices are locked when an order is submitted
- Order queue: find by order number, filter by status
- Receipt and sales summary
- Save and reopen all data from files

## Documents

- `docs/02-project-plan.md`: project plan
- `docs/03-class-design.md`: class design
- `docs/prototype/index.html`: clickable HTML prototype
- `docs/04-ui-prototype.md`: what I learned from the prototype
- `docs/images/`: screenshots of the prototype
- `docs/next-steps.md`: my step-by-step guide until the final due date
- `docs/steering-log.md`: what I asked my AI assistant to build or change, and why
