# Shopping Cart Management System

Hi! This is a small Java desktop project I built to practise working
with a GUI and a database.

The idea is simple: you can browse a list of products, add items to your
cart, see the total, and place an order. The application saves completed
orders in an SQLite database, so your order history is still available
when you open the app again.

I kept the project in a single Java file and used Swing for the
interface, so it is fairly easy to explore and understand.

## What can you do with it?

-   Browse the available products and their prices.
-   Add a product to your cart and choose multiple quantities.
-   Remove an item from your cart.
-   Check the subtotal, discount, and final amount before ordering.
-   Get a 10% discount when the cart has 5 or more items in total.
-   Place an order and save it to the database.
-   View your previous orders.
-   See the available stock decrease after an order is placed.

## Built with

-   **Java (JDK 17 or later)** -- application logic
-   **Java Swing** -- desktop interface
-   **JDBC** -- connects Java to the database
-   **SQLite** -- stores products, orders, and order details

## Project structure

The project is kept intentionally simple:

``` text
ShoppingCart/
├── ShoppingCartApp.java
└── README.md
```

You don't need to create the database yourself. When you run the
application, it creates a file named `shopping_cart.db` in the working
directory and sets up the required tables automatically.

The database has three tables:

-   `products` stores product names, prices, and stock.
-   `orders` stores each order's subtotal, discount, total, and date.
-   `order_items` stores the products and quantities in each order.

## Before you run it

Make sure you have:

1.  **JDK 17 or later** installed.
2.  The **SQLite JDBC driver** downloaded from the [SQLite JDBC releases
    page](https://github.com/xerial/sqlite-jdbc/releases).

After downloading the driver, place the `.jar` file in the same folder
as `ShoppingCartApp.java` and rename it to:

``` text
sqlite-jdbc.jar
```

The driver is needed because Java does not include SQLite connectivity
by default.

## Running the application

Open Command Prompt or a terminal in the project folder.

### Windows

Compile the program:

``` bash
javac -cp ".;sqlite-jdbc.jar" ShoppingCartApp.java
```

Run it:

``` bash
java -cp ".;sqlite-jdbc.jar" ShoppingCartApp
```

### Linux / macOS

Compile the program:

``` bash
javac -cp ".:sqlite-jdbc.jar" ShoppingCartApp.java
```

Run it:

``` bash
java -cp ".:sqlite-jdbc.jar" ShoppingCartApp
```

## How the discount works

The application gives a **10% discount when the total quantity in the
cart is 5 or more**.

For example:

  Description              Amount
  ----------------- -------------
  Subtotal                ₹20,000
  Discount (10%)          -₹2,000
  **Final total**     **₹18,000**

## A note about your data

Your database is created automatically the first time you run the
application.

The product list is added only when the products are not already
present. This means reopening the app won't reset existing stock or
order records.

If you want to keep your order history, keep the `shopping_cart.db`
file. If you delete it, the app will create a fresh database the next
time it starts.

The database file is generated when the program runs, so it does not
need to be included in the source code.

## Things I'd like to improve later

There are a few features I may add in a future version:

-   Search for products.
-   Edit quantities directly in the cart.
-   Add an option to manage products and stock.
-   Export an order bill as a PDF.
-   Save customer details with an order.

## Author

Add your name and GitHub profile here.
