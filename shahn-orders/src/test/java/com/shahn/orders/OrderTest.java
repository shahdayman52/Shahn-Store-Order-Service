package com.shahn.orders;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    private final Customer omar = new Customer("01012345678", "Omar Khaled");
    private final Product charger = new Product("SH-202", "65W GaN Charger", Category.CHARGERS, 120000, 4);

    @Test
    void zeroQuantityIsRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new Order("SO-1001", omar, "SH-202", 0, OrderStatus.NEW, 0));

        assertEquals("Quantity must be positive: 0", ex.getMessage());
    }

    @Test
    void createComputesTotalFromPriceTimesQuantity() {
        Order order = Order.create("SO-1001", omar, charger, 2);

        assertEquals(240000, order.totalPiastres());
    }

    @Test
    void createStartsInStatusNew() {
        Order order = Order.create("SO-1001", omar, charger, 2);

        assertEquals(OrderStatus.NEW, order.status());
        assertEquals("SH-202", order.sku());
    }

    @Test
    void moveToReturnsNewOrderAndLeavesTheOriginalUnchanged() {
        Order original = Order.create("SO-1001", omar, charger, 2);

        Order paid = original.moveTo(OrderStatus.PAID);

        assertEquals(OrderStatus.PAID, paid.status());
        assertEquals(OrderStatus.NEW, original.status());
    }

    @Test
    void movingDeliveredOrderToPaidThrowsWithMessage() {
        Order delivered = new Order("SO-1001", omar, "SH-202", 2, OrderStatus.DELIVERED, 240000);

        InvalidTransitionException ex = assertThrows(InvalidTransitionException.class,
                () -> delivered.moveTo(OrderStatus.PAID));

        assertEquals("Cannot move SO-1001 from DELIVERED to PAID", ex.getMessage());
    }
}
