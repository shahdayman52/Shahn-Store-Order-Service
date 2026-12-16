package com.shahn.orders;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class CustomerTest {

    @Test
    void samePhoneMeansSameCustomerWhateverTheName() {
        Customer a = new Customer("01012345678", "Omar Khaled");
        Customer b = new Customer("01012345678", "omar  khaled");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void differentPhonesAreDifferentCustomers() {
        Customer a = new Customer("01012345678", "Omar Khaled");
        Customer b = new Customer("01198765432", "Omar Khaled");

        assertNotEquals(a, b);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0101234567", "010123456789", "0101234567a", ""})
    void phoneThatIsNotElevenDigitsIsRejected(String badPhone) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new Customer(badPhone, "Omar Khaled"));

        assertEquals("Phone must be 11 digits: " + badPhone, ex.getMessage());
    }

    @Test
    void blankNameIsRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new Customer("01012345678", "   "));

        assertEquals("Name must not be blank", ex.getMessage());
    }
}
