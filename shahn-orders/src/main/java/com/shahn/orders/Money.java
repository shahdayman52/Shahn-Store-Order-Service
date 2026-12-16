package com.shahn.orders;

import java.util.Locale;

/** Formats long piastres for printing, e.g. 123450 -> "EGP 1,234.50" (plan.md 3.8). Owner: Shahd. */
public final class Money {

    private Money() {
    }

    /**
     * Money stays in long piastres everywhere and is only turned into text here, at the edge,
     * so no rounding error from double can creep into a total.
     * Locale.US is fixed so the thousands separator is always a comma, whatever the laptop's locale.
     */
    public static String format(long piastres) {
        if (piastres < 0) {
            throw new IllegalArgumentException("Amount must not be negative: " + piastres);
        }
        return String.format(Locale.US, "EGP %,d.%02d", piastres / 100, piastres % 100);
    }
}
