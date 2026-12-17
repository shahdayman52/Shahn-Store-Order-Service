package com.shahn.orders;

/**
 * Checked: the shelf does not hold enough, e.g. "Out of stock: SH-202 wants 2, 1 left".
 * Owner: Roqaya.
 */
public class OutOfStockException extends Exception {

    private final String sku;
    private final int wanted;
    private final int left;

    public OutOfStockException(String sku, int wanted, int left) {
        super("Out of stock: " + sku + " wants " + wanted + ", " + left + " left");
        this.sku = sku;
        this.wanted = wanted;
        this.left = left;
    }

    public String getSku() {

        return sku;
    }

    public int getWanted() {

        return wanted;
    }

    public int getLeft() {
        return left;
    }
}
