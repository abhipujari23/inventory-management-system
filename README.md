# Inventory Management System

A Java console application for managing a product catalog, tracking stock, and checking out a shopping cart. Each product has its own low-stock threshold, so a cashier can check which items need restocking after a sale.

**Status** · In development · Java 21 · Maven · JUnit Jupiter

Inventory lives in memory for the current session. Exiting the application clears the data.

## Run locally

Install Git, Apache Maven, and JDK 21. Run `mvn -version` to check that Maven uses Java 21, as configured in [pom.xml](pom.xml).

```bash
git clone https://github.com/abhipujari23/inventory-management-system.git
cd inventory-management-system
mvn clean compile
java -cp target/classes com.abhi.inventory.Main
```

In IntelliJ IDEA, open the project as a Maven project, let Maven import the dependencies, and run [Main.java](src/main/java/com/abhi/inventory/Main.java).

## Try a sale

1. Choose **Add Product** and enter the two products below. Enter a short description and use `Accessories` as the category for both.
2. Choose **Add Items to cart** and add two keyboards and one mouse by product ID.
3. Return to the main menu and choose **Checkout**.
4. Open **View Current Stock** and check the low-stock list. The keyboard now has one unit left, below its threshold of two.

| Product ID | Name | Unit price | Opening stock | Low-stock threshold | Sold | Stock left | Subtotal |
| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: |
| P101 | Keyboard | 750.00 | 3 | 2 | 2 | 1 | 1,500.00 |
| P102 | Mouse | 350.00 | 5 | 2 | 1 | 4 | 350.00 |

**Expected total** · 1,850.00

You can also search by name or ID, filter the catalog by active or inactive status, update quantities, and list products that are out of stock.

## What happens when checkout fails?

Suppose a cart contains one mouse and two keyboards, but only one keyboard remains. Selling the mouse before checking the keyboard would leave the inventory partially updated.

[ProductService](src/main/java/com/abhi/inventory/service/ProductService.java) checks every requested product and quantity before deducting stock. If any item fails validation, the quantities for **both** products stay unchanged. This rule applies to the single-user, in-memory checkout flow.

## Design decisions

| Decision | Why it matters |
| --- | --- |
| Keep console input in `Main` and inventory rules in `ProductService` | Tests can exercise checkout and stock updates without entering menu choices. |
| Return defensive copies of products | Changing a search result cannot silently change the stored inventory. |
| Store sale details in `TransactionItem` | A later change to a product's name or price should leave the original sale intact. |
| Copy the item list when constructing a `Transaction` | Clearing or editing the original list cannot change the recorded items. |
| Validate subtotals with `BigDecimal` | Decimal values such as three items at 0.10 can be checked against 0.30 without relying on binary floating-point equality. |

## Tests

Run the full suite with `mvn test`, or focus on one area during development.

```bash
mvn -Dtest=ProductServiceTest test
mvn -Dtest=TransactionItemTest test
```

The [model tests](src/test/java/com/abhi/inventory/model/) cover products, carts, transactions, and individual sale items. The [service tests](src/test/java/com/abhi/inventory/service/ProductServiceTest.java) cover inventory operations such as duplicate IDs, stock updates, filtering, and checkout requests that exceed available stock.
