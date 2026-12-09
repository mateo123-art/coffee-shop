# Final Write-up: Coffee Shop Order System

*CSC110 final project · draft*

## My app

My app is a Coffee Shop Order System. It is a Java program with a Swing window. It is for a small coffee shop. A customer picks a drink, a size, add-ons and a quantity, and then submits the order. Staff see all the orders and move each one from Submitted to Preparing to Ready. On the Menu page, staff can add, change or remove drinks. The app saves everything in text files, so the orders are still there when I open it again.

## How I built it

I built the app with Claude, an AI coding assistant. I wrote every request in my steering log. Two moments were important for me.

**1. No library.** I wanted my app to feel soft, like the Mac Calculator. Claude suggested a library called FlatLaf. I said no: I wanted plain Java and I wanted to draw the shapes myself. So Claude made small classes like `RoundButton`. It extends `JButton` and paints a round "pill" shape with `Graphics2D`. The result: the app looks soft, and I can explain all the code, because there is no outside library.

**2. Dark mode.** Claude advised me to skip dark mode. I asked for it anyway, because I wanted it to look like Apple. Java's own drop-down lists and checkboxes stay white in dark mode, so Claude made `RoundComboBox` and `TickIcon`. The next day, the app crashed when I clicked a checkbox. The reason: `TickIcon` used a `Component` that macOS sends as `null` when the button has focus. This was Claude's mistake, because its test never had focus. Now `TickIcon` keeps its own button and does not trust that value. I learned that AI code can look fine and still break, so I must click and test it myself.

## Connecting it to class

In class we learned **if statements and exceptions**. My `Order.moveTo` method uses them. It checks the status rules one by one with `if`. For example, if an order is Ready, it throws an exception with the message "Order is already ready." and if staff try to go back, it throws "Cannot go back." The status is an enum, so the code can compare `ordinal()` numbers to see if the new step is before the old step. In `StaffPanel.markStatus`, a `try`/`catch` catches the exception and shows the message in a red bar. This matters because the rule lives in the model, not in the screen. So my tests can check the exact message without opening a window.

## What I learned

- Put the rules in the model classes and keep the screen simple. Then I can test the rules easily. Now `./test.sh` shows 106 passed, 0 failed.
- Save money as `int` cents, not `double`, so the math is always exact.
- Read the AI code and ask "why". When I did not agree, I changed the plan, like with FlatLaf.
- Write things down. My steering log helped me remember every change and why I made it.

## What's next

- Use real prices. The prices of my 188 drinks are only estimates.
- Let staff remove an add-on (now they can only add or change one).
- Update my class design document (`03-class-design.md`) so it matches the code.
- Test the app on a Windows computer with `run.bat`.
