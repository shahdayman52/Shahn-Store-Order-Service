package com.shahn.orders;

/**
 * A product on the shelf; price in long piastres. Owner: Ziad.
 * TODO Ziad: compact constructor checks (plan.md 3.3).
 */
public record Product(String sku, String name, Category category, long pricePiastres, int stock) {

    /** Returns a new Product with the same fields and the given stock. */
    public Product withStock(int newStock) {
        throw new UnsupportedOperationException("TODO Ziad");
    }
}
