package com.shahn.orders;

/**
 * Stock per sku on top of the product repository (plan.md 3.6). Owner: Roqaya.
 */
public class Inventory {

    private final Repository<String, Product> products;

    public Inventory(Repository<String, Product> products) {
        this.products = products;
    }

    /**
     * Takes quantity units; throws OutOfStockException and leaves the stock unchanged when short.
     */
    public void take(String sku, int quantity) throws OutOfStockException {
        Product product = find(sku);
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive: " + quantity);
        }

        int left = product.stock();

        if (quantity > left) {
            throw new OutOfStockException(sku, quantity, left);
        }

        products.save(product.withStock(left - quantity));
    }

    public int stockOf(String sku) {

        return find(sku).stock();
    }

    private Product find(String sku) {
        return products.findById(sku)
                .orElseThrow(() -> new IllegalArgumentException("Unknown product: " + sku));
    }

}
