package com.shahn.orders;

import java.util.List;

/** Order statuses and the allowed moves between them (plan.md 3.5). Owner: Haidy. */
public enum OrderStatus {
    NEW, PAID, SHIPPED, DELIVERED, CANCELLED;

    /** True when the rules allow this -> target. */
    public boolean canMoveTo(OrderStatus target) {
        throw new UnsupportedOperationException("TODO Haidy");
    }

    /** Returns target if allowed, otherwise throws InvalidTransitionException(orderId, this, target). */
    public OrderStatus moveTo(String orderId, OrderStatus target) {
        throw new UnsupportedOperationException("TODO Haidy");
    }

    /** Steps an imported order takes after NEW to reach this status. */
    public List<OrderStatus> stepsFromNew() {
        throw new UnsupportedOperationException("TODO Haidy");
    }

    /** PAID, SHIPPED, DELIVERED. */
    public boolean countsAsRevenue() {
        throw new UnsupportedOperationException("TODO Haidy");
    }

    /** NEW, PAID, SHIPPED. */
    public boolean isOpen() {
        throw new UnsupportedOperationException("TODO Haidy");
    }

    /** Trims and upper-cases raw; unknown -> IllegalArgumentException("Unknown status: " + raw.trim()). */
    public static OrderStatus parse(String raw) {
        throw new UnsupportedOperationException("TODO Haidy");
    }
}
