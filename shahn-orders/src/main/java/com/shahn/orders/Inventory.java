package com.shahn.orders;

/** Stock per sku on top of the product repository (plan.md 3.6). Owner: Roqaya. */
public class Inventory {

    public Inventory(Repository<String, Product> products) {
        // TODO Roqaya
    }

    /** Takes quantity units; throws OutOfStockException and leaves the stock unchanged when short. */
    public void take(String sku, int quantity) throws OutOfStockException {
        throw new UnsupportedOperationException("TODO Roqaya");
    }

    public int stockOf(String sku) {
        throw new UnsupportedOperationException("TODO Roqaya");
    }
}
