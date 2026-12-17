package com.shahn.orders;

import java.util.List;

/**
 * The imported orders and the problem lines, both in file order. Owner: Karim.
 *
 * <p>Both lists are copied with List.copyOf, so the result is immutable: whoever
 * receives it cannot change what the importer reported. List.copyOf also throws
 * NullPointerException on a null list or a null element, which fails fast.
 */
public record ImportResult(List<Order> orders, List<String> problems) {

    public ImportResult {
        orders = List.copyOf(orders);
        problems = List.copyOf(problems);
    }
}
