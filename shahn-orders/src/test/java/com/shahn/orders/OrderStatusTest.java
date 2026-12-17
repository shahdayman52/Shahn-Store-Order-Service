package com.shahn.orders;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderStatusTest {

    @ParameterizedTest
    @CsvSource({
            "NEW,NEW,false",
            "NEW,PAID,true",
            "NEW,SHIPPED,false",
            "NEW,DELIVERED,false",
            "NEW,CANCELLED,true",
            "PAID,NEW,false",
            "PAID,PAID,false",
            "PAID,SHIPPED,true",
            "PAID,DELIVERED,false",
            "PAID,CANCELLED,true",
            "SHIPPED,NEW,false",
            "SHIPPED,PAID,false",
            "SHIPPED,SHIPPED,false",
            "SHIPPED,DELIVERED,true",
            "SHIPPED,CANCELLED,false",
            "DELIVERED,NEW,false",
            "DELIVERED,PAID,false",
            "DELIVERED,SHIPPED,false",
            "DELIVERED,DELIVERED,false",
            "DELIVERED,CANCELLED,false",
            "CANCELLED,NEW,false",
            "CANCELLED,PAID,false",
            "CANCELLED,SHIPPED,false",
            "CANCELLED,DELIVERED,false",
            "CANCELLED,CANCELLED,false"
    })
    void allMovesHaveTheExpectedRule(OrderStatus from, OrderStatus target, boolean expected) {
        assertEquals(expected, from.canMoveTo(target));
    }

    @Test
    void illegalMoveThrowsWithExactMessage() {
        InvalidTransitionException exception = assertThrows(
                InvalidTransitionException.class,
                () -> OrderStatus.DELIVERED.moveTo("SO-1001", OrderStatus.PAID));

        assertEquals("Cannot move SO-1001 from DELIVERED to PAID", exception.getMessage());
        assertEquals("SO-1001", exception.getOrderId());
        assertEquals(OrderStatus.DELIVERED, exception.getFrom());
        assertEquals(OrderStatus.PAID, exception.getTo());
    }

    @Test
    void validMoveReturnsTargetStatus() {
        assertEquals(OrderStatus.PAID, OrderStatus.NEW.moveTo("SO-1001", OrderStatus.PAID));
        assertEquals(OrderStatus.DELIVERED,
                OrderStatus.SHIPPED.moveTo("SO-1001", OrderStatus.DELIVERED));
    }

    @Test
    void parseAcceptsTrimmedCaseInsensitiveStatus() {
        assertEquals(OrderStatus.PAID, OrderStatus.parse("paid"));
        assertEquals(OrderStatus.PAID, OrderStatus.parse(" Paid "));
    }

    @Test
    void parseRejectsUnknownStatusWithExactMessage() {
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> OrderStatus.parse("RETURNED"));
        assertEquals("Unknown status: RETURNED", exception.getMessage());
    }

    @Test
    void parseRejectsNullStatus() {
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> OrderStatus.parse(null));
        assertEquals("Unknown status: null", exception.getMessage());
    }

    @Test
    void stepsFromNewFollowImportPath() {
        assertEquals(List.of(), OrderStatus.NEW.stepsFromNew());
        assertEquals(List.of(OrderStatus.PAID), OrderStatus.PAID.stepsFromNew());
        assertEquals(List.of(OrderStatus.PAID, OrderStatus.SHIPPED),
                OrderStatus.SHIPPED.stepsFromNew());
        assertEquals(List.of(OrderStatus.PAID, OrderStatus.SHIPPED, OrderStatus.DELIVERED),
                OrderStatus.DELIVERED.stepsFromNew());
        assertEquals(List.of(OrderStatus.CANCELLED), OrderStatus.CANCELLED.stepsFromNew());
    }

    @Test
    void revenueAndOpenStatusHelpersUseBusinessRules() {
        assertTrue(OrderStatus.PAID.countsAsRevenue());
        assertTrue(OrderStatus.SHIPPED.countsAsRevenue());
        assertTrue(OrderStatus.DELIVERED.countsAsRevenue());
        assertFalse(OrderStatus.NEW.countsAsRevenue());
        assertFalse(OrderStatus.CANCELLED.countsAsRevenue());

        assertTrue(OrderStatus.NEW.isOpen());
        assertTrue(OrderStatus.PAID.isOpen());
        assertTrue(OrderStatus.SHIPPED.isOpen());
        assertFalse(OrderStatus.DELIVERED.isOpen());
        assertFalse(OrderStatus.CANCELLED.isOpen());
    }
}
