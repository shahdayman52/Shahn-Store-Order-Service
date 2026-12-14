# Sprint 2 Project: Shahn Store Order Service

## The Story

Shahn Store's online accessories shop now takes real orders. Your team turns its Sprint 1 order model into a tested Maven service. The service imports a day's messy orders file, checks the stock, moves every order through its statuses and prints the day report, without stopping on a bad line.

As a team, show that you can build Java code that survives real data:

- custom exceptions for broken business rules
- immutable value types that are valid from the start
- the right collection for each job
- JUnit 5 tests that prove it

You demo it in **6 minutes** in the first coach workshop of **Week 5**.

**Builds on:** Week 3 (Expert Sessions 5 and 6 with Mohamed Fayez: exception handling, testing and Maven, try/catch, custom exceptions and try-with-resources) and Week 4 (Expert Sessions 7 and 8: Collections, Generics and Advanced Java Core), with the coach workshops of both weeks, including *Sufra: Test It, Build It*.

**Expert · coach:** Mohamed Fayez (expert) · Hossam El Din Mohamed (coach)

---

## What You'll Practise

- Custom checked and unchecked exceptions, try/catch and try-with-resources, so one bad line never stops the import
- Records with validating compact constructors, and money in `long` piastres
- An enum with allowed status transitions
- A generic `Repository<ID, T>` backed by a `Map`, a `Set` for seen ids, an `EnumMap`, a `Queue` and a `Comparator` chain
- JUnit 5 tests run by Maven: boundary values, `assertThrows` with messages, `@ParameterizedTest`
- Team roles and a 6-minute demo

---

## What to Do

### Practice: the order service

Shahn Store sells phone accessories online. At the end of every day the shop exports the day's orders as `data/orders_import.csv`, one order of one product per line:

```
orderId,customerPhone,customerName,sku,quantity,status
```

The products and the stock at the start of the day are in `data/products.csv`:

```
sku,name,category,pricePiastres,stock
```

The export is messy: blank lines, spaces around values, a status in small letters, a quantity written as a word, a product that does not exist, an order sent twice and more units than the shelf holds. **Each broken line has exactly one problem.**

Your service reads both files, keeps every good order, skips every bad line with a clear reason, and prints the day report. Unzip the starter, open the folder with `pom.xml` in IntelliJ (**File > Open**) and build the service in the package `com.shahn.orders`.

### The starter project (attached to this task as a ZIP)

```
shahn-orders/
├── pom.xml                  Java 17, JUnit 5 in the test scope
├── README.md                how to run it, the file formats and the rules
├── data/
│   ├── products.csv         10 products, 4 categories, stock at the start of the day
│   └── orders_import.csv    the day's export: a header and 42 lines
└── src/
    ├── main/java/com/shahn/orders/
    │   └── Main.java        a stub: your service starts here
    └── test/java/com/shahn/orders/
        └── GivenTest.java   one test that shows Maven and JUnit 5 work
```

---

### Step 1: Plan, then build the starter

Agree the roles and split the classes between the builders. Run `mvn test` (or the Maven `test` goal in IntelliJ) on the starter: the given test passes. Keep the project in one shared Git repository if you can, and merge small pieces often.

> **Expected:** `BUILD SUCCESS` with 1 test, and a short plan: who builds which class and who tests what.

### Step 2: The domain: valid from the start

Write the value types as **records** with compact constructors that throw `IllegalArgumentException` with a clear message:

- **`Customer`**: phone of 11 digits; `equals()` and `hashCode()` from the phone only
- **`Product`**: sku, name, `Category` enum, price in piastres above 0, stock 0 or more
- **`Order`**: id, customer, sku, quantity above 0, status, total in piastres

Write **`OrderStatus`** with the allowed moves. An illegal move throws your own `InvalidTransitionException`, for example:

```
Cannot move SO-1001 from DELIVERED to PAID
```

> **Expected:** A quantity of 0 is rejected with `Quantity must be positive: 0`, and moving a DELIVERED order throws `InvalidTransitionException`.

### Step 3: A generic repository and the stock

Write `Repository<ID, T>` backed by a `Map<ID, T>`, with:

- `save`
- `findById` returning `Optional<T>`
- `findAll` returning a list nobody can change

Use it for products and for orders.

Write `Inventory.take(sku, quantity)`, which throws your own **checked** `OutOfStockException` when the shelf does not hold enough, with the message:

```
Out of stock: SH-202 wants 2, 1 left
```

> **Expected:** Taking exactly the units left works and leaves 0; one more unit throws `OutOfStockException` and the stock does not change.

### Step 4: Import the day: skip, do not crash

Write `OrderImporter`:

- Read both files with try-with-resources (`Files.newBufferedReader`).
- Skip the header and blank lines, and turn each line into an order.
- A bad line never stops the import: catch the problem, keep `line N: <reason>` in a problem list (line 1 is the header) and go on.
- Remember the ids already imported in a `Set<String>`.

| Reason message | When |
|---|---|
| `Expected 6 fields but got 5` | a line without exactly 6 fields |
| `Quantity is not a number: two` | a quantity that is not a whole number |
| `Quantity must be positive: 0` | from your `Order` record |
| `Phone must be 11 digits: 0101234567` | from your `Customer` record |
| `Unknown product: SH-999` | no product with that sku |
| `Unknown status: RETURNED` | not one of the five statuses |
| `Duplicate order id: SO-1007` | an id that was already imported |
| `Out of stock: SH-202 wants 2, 1 left` | from your `OutOfStockException` |

> **Expected:** 29 orders imported and 10 problems, in file order:
>
> 1. `line 11: Quantity is not a number: two`
> 2. `line 12: Unknown product: SH-999`
> 3. `line 14: Duplicate order id: SO-1007`
> 4. `line 15: Phone must be 11 digits: 0101234567`
> 5. `line 17: Out of stock: SH-202 wants 2, 1 left`
> 6. `line 20: Quantity must be positive: 0`
> 7. `line 23: Expected 6 fields but got 5`
> 8. `line 24: Unknown status: RETURNED`
> 9. `line 29: Out of stock: SH-301 wants 3, 2 left`
> 10. `line 33: Duplicate order id: SO-1021`

### Step 5: The day report

Write `DayReport` from the imported orders:

- revenue per category in an `EnumMap<Category, Long>` that lists every category
- the total revenue
- the top 3 customers by spend, with a `Comparator` chain (spend, largest first, then phone)
- the open orders in a `Queue<Order>`, in the order they arrived

`Main` runs the import and prints the report, with money shown as `EGP 1,234.50`.

> **Expected:**
>
> | Category | Revenue |
> |---|---|
> | CASES | EGP 3,600.00 |
> | CHARGERS | EGP 7,600.00 |
> | AUDIO | EGP 6,400.00 |
> | CABLES | EGP 1,470.00 |
> | **Total** | **EGP 19,070.00** |
>
> Top customer: **Omar Khaled** with **EGP 4,400.00**; **16 open orders**, starting with **SO-1002**.

### Step 6: Tests that guard the service

The test lead and the builders write **at least 12 tests** in `src/test/java/com/shahn/orders`, one test class per class you test. Include:

- [ ] the stock boundary (take all the units left, then one more)
- [ ] a `@ParameterizedTest` with `@CsvSource` over bad lines and their exact reasons
- [ ] `assertThrows` that checks the message for an illegal status move and for `OutOfStockException`
- [ ] a duplicate id imported once
- [ ] two `Customer`s with the same phone that are equal with equal hash codes
- [ ] the report numbers from a small test file in `src/test/resources`

Run `mvn test`.

> **Expected:** `BUILD SUCCESS` with the given test and your 12 or more. Break one rule on purpose (for example `>` instead of `>=` in the stock check): a test must turn red. Then undo it.

### Step 7: Demo

Six minutes in the first coach workshop of Week 5:

1. Run the import on the real file.
2. Show the report and the problem list.
3. Show one custom exception and the test that proves it.
4. Run `mvn test`.
5. Take one question from another team.

Every member speaks.

> **Expected:** Your numbers match the self-checks above, and every member can explain any class.

### Stretch (optional)

- Write the report to `report.txt` as well as the screen, with try-with-resources and a `BufferedWriter`.
- Add a `CANCELLED` move for `PAID` orders that gives the units back to the stock, with tests.
- List each customer's orders in a `TreeMap<String, List<Order>>` by phone, and explain why a `TreeMap` fits.

---

## Tools You'll Use

| Tool | Use it for |
|---|---|
| JDK | adoptium.net · 17 or newer (25 works) · Free |
| IntelliJ IDEA Community | jetbrains.com/idea · Latest (it ships its own Maven) · Free |
| or Maven in a terminal | maven.apache.org (then run: `mvn test`) · 3.9 or newer · Free |
| Git and GitHub (optional) | git-scm.com · Latest · Free |

---

## Rules to Follow

- **Team work:** build it in your team of four to five; the team lead submits one ZIP, and every member can explain any class in the demo.
- **Use the case only:** work with the company and data in this task. No real client, customer or personal data.
- **Deadline:** Thursday 17 December 2026, 11:59 PM (Cairo). Late submissions lose 5% a day.
- **Attempts:** you can submit up to 2 times; your last submission is graded.
- **Show your work:** use the exact names and file names from this task, and label every screenshot.

---

## What to Submit

One ZIP named **`Sprint02_Project_<TeamName>.zip`**, uploaded by the team lead, containing:

- the `shahn-orders` Maven project (`pom.xml`, `src/` and `data/`, **without `target/`**)
- a screenshot of the green `mvn test` run
- `report.txt` with the output of `Main`
- `TEAM.md` with the members and their roles

The project brief (PDF) attached to this task has the rules, the steps, the self-checks and the grading. The starter Maven project `shahn-orders` (pom.xml, the two data files, a Main stub and one given test) is attached to this task as a ZIP.

---

## How You'll Be Assessed

You pass with **60% or more**. Two things are checked.

### Scope (is everything there?)

| Area | Weight |
|---|---|
| Domain: records, `OrderStatus` transitions and the custom exceptions | 20% |
| Generic repository and the stock check | 15% |
| Importer: try-with-resources, every bad line skipped with its reason, duplicates | 25% |
| Day report: `EnumMap`, `Comparator` chain, `Queue` | 20% |
| Tests: 12 or more, with boundaries, `assertThrows` messages and a parameterized test | 20% |

### Quality (is it good?)

| Area | Weight |
|---|---|
| Correct results: the self-checks match and every test passes from a clean build | 40% |
| Clean design: the right collection and types for each job, small classes, clear names | 30% |
| Team work and demo: clear roles, every member explains the code | 30% |

---

## Before You Submit

- [ ] `mvn test` passes from a fresh unzip: the given test and at least 12 of yours
- [ ] The import and the report match every self-check in the brief
- [ ] Money stays in `long` piastres; the custom exceptions carry clear messages
- [ ] Every member can explain any class in the demo
- [ ] Your ZIP has no `target/` folder and no passwords or tokens

---

## Helpful Resources

- Expert Sessions 5 to 8 slides and live code on the LMS: *Sprint 2 › Weeks 3 and 4*
- Technical coach session #5 on the LMS: *Sufra, Test It, Build It* (JUnit 5 and Maven)
- Your Sprint 1 project: *Order Domain Model for Shahn Store*
- JUnit 5 User Guide: junit.org/junit5/docs/current/user-guide
- Java SE 17 API, `java.util` and `java.nio.file`: docs.oracle.com/en/java/javase/17/docs/api
