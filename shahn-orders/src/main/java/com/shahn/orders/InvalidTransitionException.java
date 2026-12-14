package com.shahn.orders;

/**
 * Unchecked: thrown on an illegal status move, e.g. "Cannot move SO-1001 from DELIVERED to PAID".
 * Owner: Haidy. TODO Haidy: build the message and store the fields (plan.md 3.5).
 */
public class InvalidTransitionException extends RuntimeException {

    public InvalidTransitionException(String orderId, OrderStatus from, OrderStatus to) {
        super("TODO Haidy");
    }

    public String getOrderId() {
        throw new UnsupportedOperationException("TODO Haidy");
    }

    public OrderStatus getFrom() {
        throw new UnsupportedOperationException("TODO Haidy");
    }

    public OrderStatus getTo() {
        throw new UnsupportedOperationException("TODO Haidy");
    }
}
