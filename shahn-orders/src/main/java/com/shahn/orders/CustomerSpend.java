package com.shahn.orders;

/** A customer's total spending for the day in piastres. */
public record CustomerSpend(Customer customer, long spendPiastres) {
}
