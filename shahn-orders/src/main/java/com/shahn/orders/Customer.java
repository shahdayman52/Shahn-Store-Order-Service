package com.shahn.orders;

/**
 * A customer, identified by an 11-digit phone. Owner: Ziad.
 */
public record Customer(String phone, String name) {
    public Customer {
        if (phone == null || !phone.matches("\\d{11}"))
            throw new IllegalArgumentException("Phone must be 11 digits: " + phone);
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name must not be blank");
    }

    @Override
    public boolean equals(Object o) {
        // (this) keyword is the actuall obj of customer who called the equals
        if (this == o) return true;
        if (!(o instanceof Customer other))// not a Customer -> not equal; else use it as `other`
            return false;
        return phone.equals(other.phone);
    }

    @Override
    public int hashCode() {
        return phone.hashCode();
    }
}

