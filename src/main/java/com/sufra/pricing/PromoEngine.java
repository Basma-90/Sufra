package com.sufra.pricing;

import com.sufra.common.Egp;
import com.sufra.common.Phone;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Sufra has one promo code for now: SUFRA20.
 * 20% off the subtotal, for orders of EGP 150.00 or more, and never more than EGP 50.00.
 */
public class PromoEngine {
    public static final String SUFRA20 = "SUFRA20";
    public static final int PERCENT = 20;
    public static final long MIN_ORDER = 15_000L;    // EGP 150.00
    public static final long MAX_DISCOUNT = 5_000L;  // EGP 50.00

    private final Map<Phone, Set<String>> usedByCustomer = new HashMap<>();

    /** No code (null or blank) means no discount. */
    public long discountFor(String code, long subtotalPiastres) {
        if (code == null || code.isBlank()) {
            return 0;
        }
        if (!SUFRA20.equals(normalize(code))) {
            throw new InvalidPromoException("Unknown promo code: " + code);
        }
        if (subtotalPiastres < MIN_ORDER) {
            throw new InvalidPromoException("SUFRA20 needs an order of at least " + Egp.format(MIN_ORDER));
        }
        long discount = subtotalPiastres * PERCENT / 100;
        return Math.min(discount, MAX_DISCOUNT);
    }

    /**
     * Redeems a promo code once per customer phone number.
     * Records usage only when a discount is actually applied.
     */
    public long redeem(String code, long subtotalPiastres, Phone customer) {
        long discount = discountFor(code, subtotalPiastres);
        if (discount == 0) {
            return 0;
        }
        Objects.requireNonNull(customer, "customer must not be null");
        String normalized = normalize(code);
        if (hasUsed(customer, normalized)) {
            throw new InvalidPromoException(normalized + " was already used by " + customer.masked());
        }
        usedByCustomer.computeIfAbsent(customer, ignored -> new HashSet<>()).add(normalized);
        return discount;
    }

    public boolean hasUsed(Phone customer, String code) {
        if (customer == null || code == null || code.isBlank()) {
            return false;
        }
        return usedByCustomer.getOrDefault(customer, Set.of()).contains(normalize(code));
    }

    private static String normalize(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }
}
