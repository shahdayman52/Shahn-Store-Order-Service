package com.shahn.orders;

/** How much one customer spent today, in long piastres. Owner: Youssef. */
public record CustomerSpend(Customer customer, long spendPiastres) {
}
