package com.shahn.orders;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Deque;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/** Summarizes the orders imported for the day. */
public class DayReport {
    private static final Comparator<CustomerSpend> SPEND_ORDER =
            Comparator.comparingLong(CustomerSpend::spendPiastres).reversed()
                    .thenComparing(spend -> spend.customer().phone());

    private final EnumMap<Category, Long> revenue = new EnumMap<>(Category.class);
    private final Map<Customer, Long> spendByCustomer = new LinkedHashMap<>();
    private final Deque<Order> open = new ArrayDeque<>();
    private final Set<Customer> customers = new HashSet<>();

    public DayReport(List<Order> orders, Repository<String, Product> products) {
        for (Category category : Category.values()) {
            revenue.put(category, 0L);
        }
        for (Order order : orders) {
            customers.add(order.customer());
            if (order.status().isOpen()) {
                open.add(order);
            }
            if (order.status().countsAsRevenue()) {
                Product product = products.findById(order.sku())
                        .orElseThrow(() -> new IllegalArgumentException("Unknown product: " + order.sku()));
                revenue.merge(product.category(), order.totalPiastres(), Math::addExact);
                spendByCustomer.merge(order.customer(), order.totalPiastres(), Math::addExact);
            }
        }
    }

    public EnumMap<Category, Long> revenueByCategory() {
        return new EnumMap<>(revenue);
    }

    public long totalRevenue() {
        return revenue.values().stream().reduce(0L, Math::addExact);
    }

    public List<CustomerSpend> topCustomers(int n) {
        return spendByCustomer.entrySet().stream()
                .map(entry -> new CustomerSpend(entry.getKey(), entry.getValue()))
                .sorted(SPEND_ORDER)
                .limit(n)
                .toList();
    }

    public Queue<Order> openOrders() {
        return new ArrayDeque<>(open);
    }

    public Set<Customer> distinctCustomers() {
        return Set.copyOf(customers);
    }

    public String render() {
        StringBuilder report = new StringBuilder("=== Day report ===\nRevenue by category:\n");
        revenue.forEach((category, amount) ->
                report.append(String.format("  %-10s %s%n", category, Money.format(amount))));
        report.append(String.format("  %-10s %s%n", "Total", Money.format(totalRevenue())));

        report.append("\nTop 3 customers:\n");
        List<CustomerSpend> leaders = topCustomers(3);
        for (int i = 0; i < leaders.size(); i++) {
            CustomerSpend spend = leaders.get(i);
            report.append(String.format("  %d. %s (%s)  %s%n", i + 1, spend.customer().name(),
                    spend.customer().phone(), Money.format(spend.spendPiastres())));
        }

        report.append("\nOpen orders: ").append(open.size());
        if (!open.isEmpty()) {
            report.append(" (first ").append(open.getFirst().id())
                    .append(", last ").append(open.getLast().id()).append(")");
        }
        return report.append("\nCustomers today: ").append(customers.size()).append('\n').toString();
    }
}
