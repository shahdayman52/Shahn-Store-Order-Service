package com.shahn.orders;

/**
 * Unchecked: thrown on an illegal status move, e.g. "Cannot move SO-1001 from DELIVERED to PAID".
 * Owner: Haidy (plan.md 3.5).
 */
public class InvalidTransitionException extends RuntimeException {
    private final String orderId;
    private final OrderStatus from;
    private final OrderStatus to;

    public InvalidTransitionException(String orderId, OrderStatus from, OrderStatus to) {
        super("Cannot move " + orderId + " from " + from + " to " + to);
        this.orderId = orderId;
        this.from = from;
        this.to = to;
    }

    public String getOrderId() {
        return orderId;
    }

    public OrderStatus getFrom() {
        return from;
    }

    public OrderStatus getTo() {
        return to;
    }
}
