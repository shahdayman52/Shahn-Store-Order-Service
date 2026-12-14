package com.shahn.orders;

/**
 * Checked: the shelf does not hold enough, e.g. "Out of stock: SH-202 wants 2, 1 left".
 * Owner: Roqaya. TODO Roqaya: build the message and store the fields (plan.md 3.6).
 */
public class OutOfStockException extends Exception {

    public OutOfStockException(String sku, int wanted, int left) {
        super("TODO Roqaya");
    }

    public String getSku() {
        throw new UnsupportedOperationException("TODO Roqaya");
    }

    public int getWanted() {
        throw new UnsupportedOperationException("TODO Roqaya");
    }

    public int getLeft() {
        throw new UnsupportedOperationException("TODO Roqaya");
    }
}
