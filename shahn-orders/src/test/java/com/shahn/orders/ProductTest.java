package com.shahn.orders;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    @Test
    void zeroPriceIsRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new Product("SH-202", "65W GaN Charger", Category.CHARGERS, 0, 4));

        assertEquals("Price must be positive: 0", ex.getMessage());
    }

    @Test
    void negativeStockIsRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new Product("SH-202", "65W GaN Charger", Category.CHARGERS, 120000, -1));

        assertEquals("Stock must not be negative: -1", ex.getMessage());
    }

    @Test
    void zeroStockIsAccepted() {
        Product product = new Product("SH-202", "65W GaN Charger", Category.CHARGERS, 120000, 0);

        assertEquals(0, product.stock());
    }

    @Test
    void withStockReturnsNewProductAndLeavesTheOldOneUnchanged() {
        Product original = new Product("SH-202", "65W GaN Charger", Category.CHARGERS, 120000, 4);

        Product updated = original.withStock(1);

        assertEquals(1, updated.stock());
        assertEquals(4, original.stock());
        assertEquals("SH-202", updated.sku());
        assertEquals(120000, updated.pricePiastres());
    }
}
