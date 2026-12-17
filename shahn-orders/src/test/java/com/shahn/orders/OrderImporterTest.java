package com.shahn.orders;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests for OrderImporter: skip bad lines with their exact reason, never crash,
 * keep stock honest, and match the self-checks of the brief on the real file.
 *
 * Small tests build their products in code (SH-101 stock 20, SH-202 stock 1, SH-401 stock 30)
 * and feed the importer a String through a BufferedReader. The file tests use the files
 * in src/test/resources and the real files in data/ (Maven runs tests from the project folder).
 */
class OrderImporterTest {

    private static final String HEADER = "orderId,customerPhone,customerName,sku,quantity,status";

    private Repository<String, Product> products;
    private Inventory inventory;
    private OrderImporter importer;

    @BeforeEach
    void setUp() {
        products = new Repository<>(Product::sku);
        products.save(new Product("SH-101", "Silicone Case iPhone 15", Category.CASES, 25_000, 20));
        products.save(new Product("SH-202", "65W GaN Charger", Category.CHARGERS, 120_000, 1));
        products.save(new Product("SH-401", "USB-C Cable 1m", Category.CABLES, 9_000, 30));
        inventory = new Inventory(products);
        importer = new OrderImporter(products, inventory);
    }

    /** Header first (line 1), then the given lines: the first one is line 2. */
    private ImportResult importLines(String... lines) throws IOException {
        String text = HEADER + "\n" + String.join("\n", lines) + "\n";
        return importer.importOrders(new BufferedReader(new StringReader(text)));
    }

    private static List<String> idsOf(ImportResult result) {
        List<String> ids = new ArrayList<>();
        for (Order order : result.orders()) {
            ids.add(order.id());
        }
        return ids;
    }

    // ---------------------------------------------------------------- bad lines

    @ParameterizedTest(name = "[{index}] \"{1}\"")
    @CsvSource(delimiter = '|', textBlock = """
            SO-1,01012345678,Aya Hassan,SH-101,two,NEW    | Quantity is not a number: two
            SO-1,01012345678,Aya Hassan,SH-999,1,NEW      | Unknown product: SH-999
            SO-1,0101234567,Aya Hassan,SH-101,1,NEW       | Phone must be 11 digits: 0101234567
            SO-1,01012345678,Aya Hassan,SH-101,0,NEW      | Quantity must be positive: 0
            SO-1,01012345678,Aya Hassan,SH-101,1          | Expected 6 fields but got 5
            SO-1,01012345678,Aya Hassan,SH-101,1,RETURNED | Unknown status: RETURNED
            SO-1,01012345678,Aya Hassan,SH-202,2,PAID     | Out of stock: SH-202 wants 2, 1 left
            """)
    void skipsBadLineWithItsExactReason(String line, String reason) throws IOException {
        ImportResult result = importLines(line);

        assertEquals(List.of("line 2: " + reason), result.problems());
        assertEquals(0, result.orders().size());
    }

    @Test
    void lineWithAnEmptyLastFieldIsStillSixFieldsAndFailsOnTheStatus() throws IOException {
        // "...,1," has 6 fields (the last one is empty): split(",", -1) keeps it
        ImportResult result = importLines("SO-1,01012345678,Aya Hassan,SH-101,1,");

        assertEquals(List.of("line 2: Unknown status: "), result.problems());
    }

    @Test
    void oneBadLineDoesNotStopTheImportOfTheNextLines() throws IOException {
        ImportResult result = importLines(
                "SO-1,01012345678,Aya Hassan,SH-101,two,NEW",
                "SO-2,01198765432,Omar Khaled,SH-101,1,NEW");

        assertEquals(List.of("SO-2"), idsOf(result));
        assertEquals(List.of("line 2: Quantity is not a number: two"), result.problems());
    }

    @Test
    void duplicateOrderIdIsImportedOnceAndTheSecondLineIsSkipped() throws IOException {
        ImportResult result = importLines(
                "SO-1,01012345678,Aya Hassan,SH-101,1,NEW",
                "SO-1,01198765432,Omar Khaled,SH-401,2,PAID");

        assertEquals(List.of("SO-1"), idsOf(result));
        assertEquals("01012345678", result.orders().get(0).customer().phone());
        assertEquals(List.of("line 3: Duplicate order id: SO-1"), result.problems());
    }

    // ---------------------------------------------------------------- blank lines and messy values

    @Test
    void blankLinesAreSkippedWithoutProblemsButStillCountForLineNumbers() throws IOException {
        ImportResult result = importLines(
                "",                                                  // line 2
                "SO-1,01012345678,Aya Hassan,SH-101,1,NEW",          // line 3
                "   ",                                               // line 4
                "SO-2,01012345678,Aya Hassan,SH-101,0,NEW");         // line 5

        assertEquals(List.of("SO-1"), idsOf(result));
        assertEquals(List.of("line 5: Quantity must be positive: 0"), result.problems());
    }

    @Test
    void messyButValidLineIsTrimmedAndImportedWithTheStatusInCapitals() throws IOException {
        ImportResult result = importLines("SO-1008, 01234567890 ,Mona  Adel , SH-401 , 2 , paid");

        Order order = result.orders().get(0);
        assertAll(
                () -> assertEquals(List.of(), result.problems()),
                () -> assertEquals("SO-1008", order.id()),
                () -> assertEquals("01234567890", order.customer().phone()),
                () -> assertEquals("SH-401", order.sku()),
                () -> assertEquals(2, order.quantity()),
                () -> assertEquals(18_000, order.totalPiastres()),
                () -> assertEquals(OrderStatus.PAID, order.status()));
    }

    @Test
    void deliveredLineWalksNewPaidShippedAndEndsDelivered() throws IOException {
        ImportResult result = importLines("SO-1,01012345678,Aya Hassan,SH-101,1,DELIVERED");

        assertEquals(OrderStatus.DELIVERED, result.orders().get(0).status());
    }

    // ---------------------------------------------------------------- stock

    @Test
    void importedOrderTakesItsQuantityFromTheStock() throws IOException {
        importLines("SO-1,01012345678,Aya Hassan,SH-101,6,PAID");

        assertEquals(14, inventory.stockOf("SH-101"));
    }

    @Test
    void cancelledOrderTakesNoStock() throws IOException {
        ImportResult result = importLines("SO-1,01012345678,Aya Hassan,SH-101,5,CANCELLED");

        assertEquals(List.of("SO-1"), idsOf(result));
        assertEquals(20, inventory.stockOf("SH-101"));
    }

    @Test
    void cancelledOrderIsImportedEvenWhenTheShelfIsTooSmall() throws IOException {
        // SH-202 has 1 unit left, the order wants 3: a PAID order would be skipped
        ImportResult result = importLines("SO-1,01012345678,Aya Hassan,SH-202,3,CANCELLED");

        assertEquals(List.of(), result.problems());
        assertEquals(1, inventory.stockOf("SH-202"));
    }

    @Test
    void outOfStockLineLeavesTheStockUnchanged() throws IOException {
        importLines("SO-1,01012345678,Aya Hassan,SH-202,2,PAID");

        assertEquals(1, inventory.stockOf("SH-202"));
    }

    @Test
    void lineWithAnotherProblemNeverTouchesTheStock() throws IOException {
        // The stock is taken last, so an unknown status must not remove 3 units from SH-101
        importLines("SO-1,01012345678,Aya Hassan,SH-101,3,RETURNED");

        assertEquals(20, inventory.stockOf("SH-101"));
    }

    // ---------------------------------------------------------------- the result and the files

    @Test
    void resultListsCannotBeChanged() throws IOException {
        ImportResult result = importLines(
                "SO-1,01012345678,Aya Hassan,SH-101,1,NEW",
                "SO-2,01012345678,Aya Hassan,SH-101,0,NEW");
        Order first = result.orders().get(0);

        assertAll(
                () -> assertThrows(UnsupportedOperationException.class, () -> result.orders().add(first)),
                () -> assertThrows(UnsupportedOperationException.class, () -> result.problems().add("line 9: x")));
    }

    @Test
    void loadProductsTrimsValuesAndSkipsBlankLines() throws IOException {
        Repository<String, Product> loaded =
                OrderImporter.loadProducts(Path.of("src/test/resources/import_products.csv"));

        Product case101 = loaded.findById("SH-101").orElseThrow();
        assertAll(
                () -> assertEquals(3, loaded.count()),
                () -> assertEquals("Silicone Case iPhone 15", case101.name()),
                () -> assertEquals(Category.CASES, case101.category()),
                () -> assertEquals(25_000, case101.pricePiastres()),
                () -> assertEquals(20, case101.stock()));
    }

    @Test
    void importFromAMessyFileGivesTheExpectedOrdersProblemsAndStock() throws IOException {
        Repository<String, Product> loaded =
                OrderImporter.loadProducts(Path.of("src/test/resources/import_products.csv"));
        Inventory fileInventory = new Inventory(loaded);
        OrderImporter fileImporter = new OrderImporter(loaded, fileInventory);

        ImportResult result = fileImporter.importOrders(Path.of("src/test/resources/import_orders_messy.csv"));

        List<OrderStatus> statuses = new ArrayList<>();
        for (Order order : result.orders()) {
            statuses.add(order.status());
        }
        assertAll(
                () -> assertEquals(List.of("SO-1", "SO-2", "SO-4", "SO-5"), idsOf(result)),
                () -> assertEquals(List.of(OrderStatus.DELIVERED, OrderStatus.PAID,
                        OrderStatus.CANCELLED, OrderStatus.SHIPPED), statuses),
                () -> assertEquals(List.of(
                        "line 5: Quantity is not a number: two",
                        "line 8: Duplicate order id: SO-1"), result.problems()),
                () -> assertEquals(18, fileInventory.stockOf("SH-101")),
                () -> assertEquals(28, fileInventory.stockOf("SH-401")),
                () -> assertEquals(0, fileInventory.stockOf("SH-202")));
    }

    @Test
    void missingOrdersFileIsReportedAsAnIOException() {
        assertThrows(NoSuchFileException.class,
                () -> importer.importOrders(Path.of("src/test/resources/no_such_file.csv")));
    }

    // ---------------------------------------------------------------- the real file: self-checks of the brief

    /** Imports the real data files into a fresh Inventory and keeps it, to read the stock left. */
    private static final class RealImport {
        final ImportResult result;
        final Inventory inventory;

        RealImport() throws IOException {
            Repository<String, Product> realProducts = OrderImporter.loadProducts(Path.of("data/products.csv"));
            this.inventory = new Inventory(realProducts);
            this.result = new OrderImporter(realProducts, inventory).importOrders(Path.of("data/orders_import.csv"));
        }
    }

    @Test
    void realFileImportsTwentyNineOrdersAndTenProblemsInFileOrder() throws IOException {
        RealImport real = new RealImport();

        List<String> expectedProblems = List.of(
                "line 11: Quantity is not a number: two",
                "line 12: Unknown product: SH-999",
                "line 14: Duplicate order id: SO-1007",
                "line 15: Phone must be 11 digits: 0101234567",
                "line 17: Out of stock: SH-202 wants 2, 1 left",
                "line 20: Quantity must be positive: 0",
                "line 23: Expected 6 fields but got 5",
                "line 24: Unknown status: RETURNED",
                "line 29: Out of stock: SH-301 wants 3, 2 left",
                "line 33: Duplicate order id: SO-1021");
        assertAll(
                () -> assertEquals(29, real.result.orders().size()),
                () -> assertEquals(expectedProblems, real.result.problems()));
    }

    @Test
    void realFileHasThreeBlankLinesThatAreIgnoredWithoutProblems() throws IOException {
        RealImport real = new RealImport();
        long blankLines = Files.readAllLines(Path.of("data/orders_import.csv")).stream()
                .skip(1)
                .filter(line -> line.isBlank())
                .count();

        // 42 lines after the header = 3 blank + 29 imported + 10 problems
        assertAll(
                () -> assertEquals(3L, blankLines),
                () -> assertEquals(42L, blankLines + real.result.orders().size() + real.result.problems().size()));
    }

    @Test
    void realFileKeepsTheOrdersInFileOrder() throws IOException {
        RealImport real = new RealImport();
        List<String> ids = idsOf(real.result);

        assertAll(
                () -> assertEquals("SO-1001", ids.get(0)),
                () -> assertEquals("SO-1002", ids.get(1)),
                () -> assertEquals("SO-1037", ids.get(ids.size() - 1)));
    }

    @Test
    void realFileLeavesTheExpectedStockOnTheShelf() throws IOException {
        RealImport real = new RealImport();

        assertAll(
                () -> assertEquals(0, real.inventory.stockOf("SH-202")),
                () -> assertEquals(1, real.inventory.stockOf("SH-301")),
                () -> assertEquals(14, real.inventory.stockOf("SH-101")));
    }
}
