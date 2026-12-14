package com.shahn.orders;

import java.util.List;

/**
 * The imported orders and the problem lines, both in file order. Owner: Karim.
 * TODO Karim: compact constructor with List.copyOf (plan.md 3.7).
 */
public record ImportResult(List<Order> orders, List<String> problems) {
}
