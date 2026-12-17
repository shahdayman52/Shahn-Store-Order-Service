package com.shahn.orders;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DayReportTest {
    // Paid revenue is 6,000 piastres each for cases and chargers. Aya spent 6,000.
    // Omar and Mona spent 3,000 each. NEW and CANCELLED audio orders contribute nothing.
    private DayReport report;

    @BeforeEach
    void loadReportFixtures() throws IOException {
        Path fixtures = Path.of("src/test/resources");
        Repository<String, Product> products = OrderImporter.loadProducts(fixtures.resolve("report_products.csv"));
        OrderImporter importer = new OrderImporter(products, new Inventory(products));
        ImportResult result = importer.importOrders(fixtures.resolve("report_orders.csv"));
        assertEquals(List.of(), result.problems());
        assertEquals(6, result.orders().size());
        report = new DayReport(result.orders(), products);
    }

    @Test
    void includesEveryCategoryEvenWhenThereIsNoRevenue() {
        assertEquals(Map.of(Category.CASES, 6_000L, Category.CHARGERS, 6_000L,
                Category.AUDIO, 0L, Category.CABLES, 0L), report.revenueByCategory());
    }

    @Test
    void excludesNewAndCancelledOrdersFromTotalRevenue() {
        assertEquals(12_000L, report.totalRevenue());
    }

    @Test
    void ranksBySpendThenPhoneAndKeepsTheFirstNameSeenForARepeatCustomer() {
        List<CustomerSpend> top = report.topCustomers(3);
        assertEquals(List.of("01012345678", "01112345678", "01212345678"),
                top.stream().map(entry -> entry.customer().phone()).toList());
        assertEquals(List.of(6_000L, 3_000L, 3_000L),
                top.stream().map(CustomerSpend::spendPiastres).toList());
        assertEquals("Aya Hassan", top.get(0).customer().name());
    }

    @Test
    void queuesOpenOrdersInArrivalOrder() {
        var open = report.openOrders();
        assertEquals("R-1", open.remove().id());
        assertEquals(List.of("R-2", "R-4", "R-5"), open.stream().map(Order::id).toList());
        assertEquals(4, report.openOrders().size());
    }

    @Test
    void countsCustomersByPhoneAcrossAllStatuses() {
        assertEquals(5, report.distinctCustomers().size());
    }

    @Test
    void rendersMoneyAndTheOpenOrderSummary() {
        String rendered = report.render();
        assertTrue(rendered.contains("EGP 120.00"));
        assertTrue(rendered.contains("1. Aya Hassan (01012345678)  EGP 60.00"));
        assertTrue(rendered.contains("Open orders: 4 (first R-1, last R-5)"));
        assertTrue(rendered.contains("Customers today: 5"));
    }
}
