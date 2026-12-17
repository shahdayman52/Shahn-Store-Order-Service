package com.shahn.orders;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Imports the day's orders, skipping bad lines with a reason (plan.md 3.7). Owner: Karim. */
public class OrderImporter {

    private static final int ORDER_FIELDS = 6;
    private static final int PRODUCT_FIELDS = 5;

    private final Repository<String, Product> products;
    private final Inventory inventory;

    public OrderImporter(Repository<String, Product> products, Inventory inventory) {
        this.products = products;
        this.inventory = inventory;
    }

    /** Reads products.csv with try-with-resources (Files.newBufferedReader). */
    public static Repository<String, Product> loadProducts(Path productsCsv) throws IOException {
        Repository<String, Product> repository = new Repository<>(Product::sku);
        // try-with-resources closes the reader even if an exception is thrown while reading
        try (BufferedReader reader = Files.newBufferedReader(productsCsv)) {
            int lineNumber = 0;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1 || line.trim().isEmpty()) {
                    continue; // header and blank lines
                }
                repository.save(parseProduct(line, lineNumber));
            }
        }
        return repository;
    }

    private static Product parseProduct(String line, int lineNumber) {
        String[] parts = line.split(",", -1);
        if (parts.length != PRODUCT_FIELDS) {
            throw new IllegalArgumentException("products line " + lineNumber
                    + ": Expected " + PRODUCT_FIELDS + " fields but got " + parts.length);
        }
        try {
            return new Product(parts[0].trim(), parts[1].trim(),
                    Category.valueOf(parts[2].trim().toUpperCase()),
                    Long.parseLong(parts[3].trim()), Integer.parseInt(parts[4].trim()));
        } catch (IllegalArgumentException e) {
            // NumberFormatException is an IllegalArgumentException too: add the line number to all of them
            throw new IllegalArgumentException("products line " + lineNumber + ": " + e.getMessage(), e);
        }
    }

    /** Opens the file with try-with-resources and delegates to importOrders(BufferedReader). */
    public ImportResult importOrders(Path ordersCsv) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(ordersCsv)) {
            return importOrders(reader);
        }
    }

    /**
     * The core loop: line 1 is the header; one bad line never stops the import.
     * The caller owns the reader and closes it (the Path overload does it with try-with-resources).
     */
    public ImportResult importOrders(BufferedReader reader) throws IOException {
        // Fresh state for every import, so calling importOrders twice never mixes two files
        Repository<String, Order> orders = new Repository<>(Order::id);
        // Ids already imported. A Set answers "seen before?" in one step, without scanning the orders.
        Set<String> importedIds = new HashSet<>();
        List<String> problems = new ArrayList<>(); // ArrayList keeps the problems in file order
        int lineNumber = 0; // counts EVERY physical line, so "line N" matches the file in an editor
        String line;
        while ((line = reader.readLine()) != null) {
            lineNumber++;
            if (lineNumber == 1 || line.trim().isEmpty()) {
                continue; // header and blank lines are skipped silently
            }
            // The try/catch is INSIDE the loop: a bad line is recorded and the next line still runs.
            try {
                importLine(line, orders, importedIds);
            } catch (IllegalArgumentException | OutOfStockException e) {
                problems.add("line " + lineNumber + ": " + e.getMessage());
            }
        }
        return new ImportResult(orders.findAll(), problems);
    }

    /** Turns one line into an order and takes its stock, or throws the reason the line is skipped. */
    private void importLine(String line, Repository<String, Order> orders, Set<String> importedIds)
            throws OutOfStockException {
        // -1 keeps empty trailing fields, so "a,b,c,d,e," counts as 6 fields, not 5
        String[] parts = line.split(",", -1);
        if (parts.length != ORDER_FIELDS) {
            throw new IllegalArgumentException("Expected " + ORDER_FIELDS + " fields but got " + parts.length);
        }
        String id = parts[0].trim();
        String phone = parts[1].trim();
        String name = parts[2].trim();
        String sku = parts[3].trim();
        String rawQuantity = parts[4].trim();
        String rawStatus = parts[5].trim();

        if (importedIds.contains(id)) {
            throw new IllegalArgumentException("Duplicate order id: " + id);
        }
        int quantity = parseQuantity(rawQuantity);
        Customer customer = new Customer(phone, name);
        Product product = products.findById(sku)
                .orElseThrow(() -> new IllegalArgumentException("Unknown product: " + sku));
        OrderStatus target = OrderStatus.parse(rawStatus);

        Order order = Order.create(id, customer, product, quantity);
        // Every order starts NEW and walks to its status step by step, so the transition rules always apply
        for (OrderStatus step : target.stepsFromNew()) {
            order = order.moveTo(step);
        }

        // Stock is taken LAST: if any check above failed, we never got here and the shelf is untouched.
        // A cancelled order never left the shelf, so it takes nothing.
        if (target != OrderStatus.CANCELLED) {
            inventory.take(sku, quantity);
        }

        orders.save(order);
        // The id is remembered only now, so a line that failed can be retried by a later, corrected line
        importedIds.add(id);
    }

    /** Integer.parseInt throws NumberFormatException with Java's own text; we replace it with the brief's reason. */
    private static int parseQuantity(String rawQuantity) {
        try {
            return Integer.parseInt(rawQuantity);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Quantity is not a number: " + rawQuantity);
        }
    }
}
