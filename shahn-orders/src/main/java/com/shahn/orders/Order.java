package com.shahn.orders;

/**
 * One order of one product; total in long piastres. Owner: Ziad.
 */
public record Order(String id, Customer customer, String sku, int quantity, OrderStatus status, long totalPiastres) {

    public Order {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive: " + quantity);
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Order id must not be blank");
        if (customer == null) throw new IllegalArgumentException("Customer must not be null");
        if (sku == null || sku.isBlank()) throw new IllegalArgumentException("Sku must not be blank");
        if (status == null) throw new IllegalArgumentException("Status must not be null");
        if (totalPiastres < 0) throw new IllegalArgumentException("Total must not be negative: " + totalPiastres);
    }

    /**
     * New order in status NEW, total = product.pricePiastres() * quantity.
     */
    public static Order create(String id, Customer customer, Product product, int quantity) {
        long total = Math.multiplyExact(product.pricePiastres(), quantity);
        return new Order(id, customer, product.sku(), quantity, OrderStatus.NEW, total);
    }

    public Order moveTo(OrderStatus target) {
        return new Order(id, customer, sku, quantity, status.moveTo(id, target), totalPiastres);
    }
}
