package com.shahn.orders;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoneyTest {

    @Test
    void zeroIsFormattedWithTwoDecimals() {
        assertEquals("EGP 0.00", Money.format(0));
    }

    @Test
    void wholePoundsUnderAThousandHaveNoSeparator() {
        assertEquals("EGP 90.00", Money.format(9000));
    }

    @Test
    void thousandsGetACommaAndPiastresAreKept() {
        assertEquals("EGP 1,234.50", Money.format(123450));
    }

    @Test
    void theDayTotalIsFormattedLikeTheBrief() {
        assertEquals("EGP 19,070.00", Money.format(1907000));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            1         | EGP 0.01
            99        | EGP 0.99
            100       | EGP 1.00
            100000    | EGP 1,000.00
            123456789 | EGP 1,234,567.89
            """)
    void formatsPiastresAsPoundsAndPiastres(long piastres, String expected) {
        assertEquals(expected, Money.format(piastres));
    }

    @Test
    void negativeAmountIsRejectedWithMessage() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> Money.format(-1));
        assertEquals("Amount must not be negative: -1", e.getMessage());
    }
}
