package com.shahn.orders;

/**
 * A customer, identified by an 11-digit phone. Owner: Ziad.
 * TODO Ziad: compact constructor checks and equals()/hashCode() from the phone only (plan.md 3.2).
 */
public record Customer(String phone, String name) {
}
