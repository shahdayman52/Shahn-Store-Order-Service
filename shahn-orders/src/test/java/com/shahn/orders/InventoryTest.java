package com.shahn.orders;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class InventoryTest {

    private Repository<String, Product> products;
    private Inventory inventory;

    @BeforeEach
    void setup() {
        products = new Repository<>(Product::sku);
        products.save(new Product("SH-202", "Fast Charger", Category.CHARGERS, 120000, 4));
        products.save(new Product("SH-101", "Phone Case", Category.CASES, 30000, 20));
        inventory = new Inventory(products);

    }

    // ---- the stock boundary ----

    @Test
    void takingAllUnitsLeftLeavesZero() throws OutOfStockException {
        inventory.take("SH-202", 4);

        assertEquals(0, inventory.stockOf("SH-202"));
    }

    @Test
    void takingOneMoreAfterAllUnitsAreGoneThrowsAndStockStaysZero() throws OutOfStockException {
        inventory.take("SH-202", 4);

        OutOfStockException e =
                assertThrows(OutOfStockException.class, () -> inventory.take("SH-202", 1));

        assertEquals("Out of stock: SH-202 wants 1, 0 left", e.getMessage());
        assertEquals(0, inventory.stockOf("SH-202"));
    }

    @Test
    void takingMoreThanLeftThrowsAndStockDoesNotChange() {
        products.save(new Product("SH-202", "Fast Charger", Category.CHARGERS, 120000, 1));

        OutOfStockException e =
                assertThrows(OutOfStockException.class, () -> inventory.take("SH-202", 2));

        assertEquals("Out of stock: SH-202 wants 2, 1 left", e.getMessage());
        assertEquals(1, inventory.stockOf("SH-202"));
    }

    @Test
    void outOfStockExceptionCarriesSkuWantedAndLeft() {
        OutOfStockException e =
                assertThrows(OutOfStockException.class, () -> inventory.take("SH-202", 5));

        assertEquals("SH-202", e.getSku());
        assertEquals(5, e.getWanted());
        assertEquals(4, e.getLeft());
    }

    // ---- normal behaviour ----

    @Test
    void takeLowersStockByTheQuantity() {
        assertDoesNotThrow(() -> inventory.take("SH-101", 6));

        assertEquals(14, inventory.stockOf("SH-101"));
    }

    @Test
    void takingFromOneProductDoesNotTouchAnother() throws OutOfStockException {
        inventory.take("SH-202", 3);

        assertEquals(20, inventory.stockOf("SH-101"));
    }

    @Test
    void takeKeepsTheOtherProductFieldsAndPosition() throws OutOfStockException {
        inventory.take("SH-202", 1);

        Product saved = products.findById("SH-202").orElseThrow();
        assertEquals(new Product("SH-202", "Fast Charger", Category.CHARGERS, 120000, 3), saved);
        assertEquals("SH-202", products.findAll().get(0).sku());
    }

    // ---- bad input ----

    @Test
    void unknownSkuInTakeThrowsWithMessage() {
        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> inventory.take("SH-999", 1));

        assertEquals("Unknown product: SH-999", e.getMessage());
    }

    @Test
    void unknownSkuInStockOfThrowsWithMessage() {
        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> inventory.stockOf("SH-999"));

        assertEquals("Unknown product: SH-999", e.getMessage());
    }

    @Test
    void zeroQuantityIsRejectedAndStockDoesNotChange() {
        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> inventory.take("SH-202", 0));

        assertEquals("Quantity must be positive: 0", e.getMessage());
        assertEquals(4, inventory.stockOf("SH-202"));
    }

    @Test
    void negativeQuantityIsRejected() {
        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> inventory.take("SH-202", -3));

        assertEquals("Quantity must be positive: -3", e.getMessage());
    }


}
