package com.shahn.orders;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Shahn Store Order Service: runs the day import on the real files and prints the report.
 * Run it from the shahn-orders folder so data/ is found. Owner: Shahd.
 */
public class Main {

    private static final Path PRODUCTS_CSV = Path.of("data", "products.csv");
    private static final Path ORDERS_CSV = Path.of("data", "orders_import.csv");

    public static void main(String[] args) {
        try {
            System.out.print(run(PRODUCTS_CSV, ORDERS_CSV));
        } catch (IOException e) {
            // A missing or unreadable file is the one problem we cannot skip: say what and where, then stop.
            System.err.println("Could not read the input files: " + e.getMessage());
            System.err.println("Run Main from the shahn-orders folder so data/ is found.");
            System.exit(1);
        }
    }

    /** Builds the whole output as text, so the same text can go to the screen and later to report.txt. */
    static String run(Path productsCsv, Path ordersCsv) throws IOException {
        Repository<String, Product> products = OrderImporter.loadProducts(productsCsv);
        Inventory inventory = new Inventory(products);
        ImportResult result = new OrderImporter(products, inventory).importOrders(ordersCsv);

        StringBuilder out = new StringBuilder();
        appendImportSummary(out, result);
        out.append(new DayReport(result.orders(), products).render());
        appendStockLeft(out, products, inventory);
        return out.toString();
    }

    private static void appendImportSummary(StringBuilder out, ImportResult result) {
        out.append("=== Shahn Store: day import ===\n");
        out.append("Imported ").append(result.orders().size()).append(" orders, skipped ")
                .append(result.problems().size()).append(" lines\n\n");
        out.append("Problems:\n");
        for (String problem : result.problems()) {
            out.append("  ").append(problem).append('\n');
        }
        out.append('\n');
    }

    /** Products come back in file order (the repository keeps insertion order); the stock comes from Inventory. */
    private static void appendStockLeft(StringBuilder out, Repository<String, Product> products, Inventory inventory) {
        out.append("\n=== Stock left ===\n");
        for (Product product : products.findAll()) {
            out.append(String.format("  %-7s %d\n", product.sku(), inventory.stockOf(product.sku())));
        }
    }
}
