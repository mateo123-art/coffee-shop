# Final Write-up: Coffee Shop Order System

## My app

My app is a Coffee Shop Order System. It is programmed in Java, and it is for small coffee shops. It has three main pages. The first page is for customers, where they can order different drinks with their sizes and add-ons. The second page is for staff, where they can see all the submitted orders and change their status when they start working on an order or when the order is ready. The third page is the menu editing page, where staff can add drinks to the menu and edit them. The app saves everything in text files, so the orders and any changes to the menu stay in the app, even when you quit the app and come back.

## How I built it

I built this app using Claude AI. The first try was not what I expected. It was a basic app, but by giving Claude instructions on what to add or remove, we got this app. Here are some examples:

In the first version, the app still showed add-ons that a drink could not have. For example, tea cannot have Extra Shot, but Extra Shot still showed up. So I asked Claude to only show what is available for each drink, like the sizes and the add-ons.

When someone added a drink to their order, they were not able to edit it. They had to remove the whole drink and pick everything again. The new version lets them edit the size, add-ons and quantity after they add the drink to their order.

Staff could only add drinks to the menu. They could not add or remove a specific add-on or size for a drink. In the new version, staff can add and remove drinks, or keep a drink on the menu and change if it is available. They can also add or remove its add-ons and sizes.

On the order page, the first version only let staff move an order one status at a time. The new version lets a staff member jump straight to Ready after the order is submitted.

## Connecting it to class

In class we learned about if statements and exceptions. My moveTo method uses if statements to check the rules, and it throws an exception when a move is not allowed. For example, when an order is Ready and a staff member tries to change it to Preparing, it won't let them. It throws an exception that says "Order is already ready." This makes sense, because after an order is ready, it cannot go back to Preparing. Then the Staff page catches the exception with try and catch, and shows the message to the staff member.

## What I learned

I learned how to work with Claude. I understand that even though AI can be convenient for creating apps and coding, it can still make mistakes.

Clear instructions get better results: my first version was basic, but clear instructions made it much better.

I save money as cents ($4.50 = 450), so the math is always exact.

## What's next

With one more week, I want to add more features to my app. First, customers could order from their phone. They scan a QR code, order their drink, and see on their phone when it is ready. Second, I want to add a date to each order, so the sales summary can show today's sales. Third, I want to add loyalty points: after 10 drinks, the next one is free. Last, I want the app to make a sound or show an alert when a new order comes in, so staff never miss an order.
