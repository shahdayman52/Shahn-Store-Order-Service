package com.shahn.orders;

import java.util.EnumMap;
import java.util.List;
import java.util.Queue;
import java.util.Set;

/** The day report built from the imported orders (plan.md 3.8). Owner: Youssef. */
public class DayReport {

    public DayReport(List<Order> orders, Repository<String, Product> products) {
        // TODO Youssef
    }

    /** Revenue (PAID, SHIPPED, DELIVERED) per category; every category listed. */
    public EnumMap<Category, Long> revenueByCategory() {
        throw new UnsupportedOperationException("TODO Youssef");
    }

    public long totalRevenue() {
        throw new UnsupportedOperationException("TODO Youssef");
    }

    /** Top n by spend, largest first, then by phone. */
    public List<CustomerSpend> topCustomers(int n) {
        throw new UnsupportedOperationException("TODO Youssef");
    }

    /** Open orders (NEW, PAID, SHIPPED) in arrival order. */
    public Queue<Order> openOrders() {
        throw new UnsupportedOperationException("TODO Youssef");
    }

    /** Distinct customers by phone. */
    public Set<Customer> distinctCustomers() {
        throw new UnsupportedOperationException("TODO Youssef");
    }

    /** The printable report, money via Money.format. */
    public String render() {
        throw new UnsupportedOperationException("TODO Youssef");
    }
}
