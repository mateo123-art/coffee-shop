# Final Write-up: Coffee Shop Order System

*CSC110 final project · Mustafa Amini*

## My app

My app is a Coffee Shop Order System. It is a Java program with a Swing window. It is for a small coffee shop. A customer picks a drink, a size, add-ons and a quantity, and then submits the order. Staff see all the orders and move each one from Submitted to Preparing to Ready. On the Menu page, staff can add, change or remove drinks. The app saves everything in text files, so the orders are still there when I open it again.

## How I built it

I built the app with Claude, an AI coding assistant. I wrote my requests and changes down as I worked. Three moments were important for me.

**1. Show only the right choices.** At first, the Customer page showed every add-on. If I picked a tea with Extra Shot, I got an error after I clicked Add. I asked Claude to show only the sizes and add-ons that each drink can have, and to keep the rule in the model too. Now the customer never sees a wrong choice, and the model still stops a bad order.

**2. Order status.** Claude made one "Next status" button that moved an order one step at a time. I changed it so staff pick Preparing or Ready directly. Now staff can skip a step: a Submitted order can go straight to Ready.

**3. Options for a new drink.** When I added a drink on the Menu page, there were no options. I asked to pick the sizes and add-ons for each drink, and to save them. Now each drink keeps its own options, even after I reopen the app.

## Connecting it to class

In class we learned **if statements and exceptions**. My `Order.moveTo` method uses them. It checks the status rules one by one with `if`. For example, if an order is Ready, it throws an exception with the message "Order is already ready." and if staff try to go back, it throws "Cannot go back." The status is an enum, so the code can compare `ordinal()` numbers to see if the new step is before the old step. In `StaffPanel.markStatus`, a `try`/`catch` catches the exception and shows the message in a red bar. This matters because the rule lives in the model, not in the screen. So my tests can check the exact message without opening a window.

## What I learned

- Put the rules in the model classes and keep the screen simple. Then the rules are in one place, and I can test them easily.
- Save money as `int` cents, not `double`, so the math is always exact. For example, $4.50 is saved as 450.
- Testing: my 129 tests check the rules and the exact messages. Now `./test.sh` shows 129 passed, 0 failed.
- Write things down. My steering log helped me remember every change and why I made it.

## What's next

- Add a date to each order, so the sales summary can show today's sales.
- Use real prices. The prices of my 188 drinks are only estimates.
- Let staff remove an add-on (now they can only add or change one).
- Update my class design document (`03-class-design.md`) so it matches the code.
- Test the app on a Windows computer with `run.bat`.
