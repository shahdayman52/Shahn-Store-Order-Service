# Shahn Store Order Service (Sprint 2 team project)

Read the project brief (PDF on the LMS) first. This README is the short version.

## Run it
- JDK 17 or newer. Open this folder (the one with `pom.xml`) in IntelliJ: File > Open.
- Run the tests: `mvn test` in a terminal here, or the Maven `test` goal in IntelliJ.
- Run `Main` from this folder, so `data/` is found.

## The files
`data/products.csv`: `sku,name,category,pricePiastres,stock`. Categories: CASES, CHARGERS, AUDIO, CABLES.
Prices are in piastres: 25000 is EGP 250.00. `stock` is what is on the shelf at the start of the day.

`data/orders_import.csv`: `orderId,customerPhone,customerName,sku,quantity,status`, one order of one product per line.
Line 1 is the header. The file is messy on purpose, and each broken line has exactly one problem.

## The rules
- Money is always `long` piastres, never `double`. EGP 250.00 is 25000.
- Trim every value. A status is read in capital letters: `paid` is `PAID`.
- Statuses: NEW, PAID, SHIPPED, DELIVERED, CANCELLED. Allowed moves: NEW to PAID or CANCELLED; PAID to SHIPPED or CANCELLED; SHIPPED to DELIVERED. Nothing leaves DELIVERED or CANCELLED.
- Import: every order starts NEW and moves step by step to the status in the file (a DELIVERED line goes NEW, PAID, SHIPPED, DELIVERED).
- Stock: an order takes its quantity from the product's stock when it is imported, in file order. A CANCELLED order takes no stock.
- A line is skipped, with the reason, when: it does not have 6 fields; the quantity is not a whole number or is 0 or less; the phone is not 11 digits; the product or the status is unknown; the order id was already imported; or there is not enough stock.
- A customer is the same customer when the phone number is the same, whatever the name looks like.
- Revenue counts PAID, SHIPPED and DELIVERED orders. Open orders are NEW, PAID or SHIPPED.

## Your code
Everything goes in the package `com.shahn.orders` (`src/main/java/com/shahn/orders`), and the tests in
`src/test/java/com/shahn/orders`. `GivenTest` only shows that Maven and JUnit 5 work: keep it, and add your own.
