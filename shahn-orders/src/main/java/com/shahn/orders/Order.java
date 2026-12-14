package com.shahn.orders;

/**
 * One order of one product; total in long piastres. Owner: Ziad.
 * TODO Ziad: compact constructor checks, quantity first (plan.md 3.4).
 */
public record Order(String id, Customer customer, String sku, int quantity,
                    OrderStatus status, long totalPiastres) {

    /** New order in status NEW, total = product.pricePiastres() * quantity. */
    public static Order create(String id, Customer customer, Product product, int quantity) {
        throw new UnsupportedOperationException("TODO Ziad");
    }

    /** Returns a new Order with the new status; illegal moves throw InvalidTransitionException. */
    public Order moveTo(OrderStatus target) {
        throw new UnsupportedOperationException("TODO Ziad");
    }
}
