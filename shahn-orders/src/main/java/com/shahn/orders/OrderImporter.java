package com.shahn.orders;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Path;

/** Imports the day's orders, skipping bad lines with a reason (plan.md 3.7). Owner: Karim. */
public class OrderImporter {

    public OrderImporter(Repository<String, Product> products, Inventory inventory) {
        // TODO Karim
    }

    /** Reads products.csv with try-with-resources (Files.newBufferedReader). */
    public static Repository<String, Product> loadProducts(Path productsCsv) throws IOException {
        throw new UnsupportedOperationException("TODO Karim");
    }

    /** Opens the file with try-with-resources and delegates to importOrders(BufferedReader). */
    public ImportResult importOrders(Path ordersCsv) throws IOException {
        throw new UnsupportedOperationException("TODO Karim");
    }

    /** The core loop: line 1 is the header; one bad line never stops the import. */
    public ImportResult importOrders(BufferedReader reader) throws IOException {
        throw new UnsupportedOperationException("TODO Karim");
    }
}
