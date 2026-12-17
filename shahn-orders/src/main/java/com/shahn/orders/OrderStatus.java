package com.shahn.orders;

import java.util.List;
import java.util.Locale;

/** Order statuses and the allowed moves between them (plan.md 3.5). Owner: Haidy. */
public enum OrderStatus {
    NEW, PAID, SHIPPED, DELIVERED, CANCELLED;

    /** True when the rules allow this -> target. */
    public boolean canMoveTo(OrderStatus target) {
        if (target == null) {
            return false;
        }
        return switch (this) {
            case NEW -> target == PAID || target == CANCELLED;
            case PAID -> target == SHIPPED || target == CANCELLED;
            case SHIPPED -> target == DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };
    }

    /** Returns target if allowed, otherwise throws InvalidTransitionException(orderId, this, target). */
    public OrderStatus moveTo(String orderId, OrderStatus target) {
        if (!canMoveTo(target)) {
            throw new InvalidTransitionException(orderId, this, target);
        }
        return target;
    }

    /** Steps an imported order takes after NEW to reach this status. */
    public List<OrderStatus> stepsFromNew() {
        return switch (this) {
            case NEW -> List.of();
            case PAID -> List.of(PAID);
            case SHIPPED -> List.of(PAID, SHIPPED);
            case DELIVERED -> List.of(PAID, SHIPPED, DELIVERED);
            case CANCELLED -> List.of(CANCELLED);
        };
    }

    /** PAID, SHIPPED, DELIVERED. */
    public boolean countsAsRevenue() {
        return this == PAID || this == SHIPPED || this == DELIVERED;
    }

    /** NEW, PAID, SHIPPED. */
    public boolean isOpen() {
        return this == NEW || this == PAID || this == SHIPPED;
    }

    /** Trims and upper-cases raw; unknown -> IllegalArgumentException("Unknown status: " + raw.trim()). */
    public static OrderStatus parse(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Unknown status: null");
        }
        String trimmed = raw.trim();
        try {
            return valueOf(trimmed.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Unknown status: " + trimmed);
        }
    }
}
