package com.sufra.pricing;

import com.sufra.common.Egp;
import com.sufra.common.Phone;

import java.util.Set;
import java.util.HashMap;
import java.util.Map;
import java.util.HashSet;

/**
 * Sufra has one promo code for now: SUFRA20.
 * 20% off the subtotal, for orders of EGP 150.00 or more, and never more than EGP 50.00.
 */
public class PromoEngine {
    public static final String SUFRA20 = "SUFRA20";
    public static final int PERCENT = 20;
    public static final long MIN_ORDER = 15_000L; // EGP 150.00
    public static final long MAX_DISCOUNT = 5_000L; // EGP 50.00

    private final Map<Phone, Set<String>> usedCodes = new HashMap<>();

    /** No code (null or blank) means no discount. */
    public long discountFor(long subtotalPiastres) {
        long discount = subtotalPiastres * PERCENT / 100;
        return Math.min(discount, MAX_DISCOUNT);
    }

    public long redeem(String code, long subtotalPiastres, Phone customer) {

        String normalizedCode = code == null ? null : code.trim().toUpperCase();

        if(normalizedCode == null || normalizedCode.isBlank()) {
            return 0;
        }

        if(!SUFRA20.equals(normalizedCode)) {
            throw new InvalidPromoException(normalizedCode + " is not a valid promo code");
        }

        if (hasUsed(customer, normalizedCode)) {
            throw new InvalidPromoException(
                    normalizedCode + " was already used by " + customer.masked());
        }

        if(subtotalPiastres < MIN_ORDER) {
            throw new InvalidPromoException(normalizedCode + " needs an order of at least " + Egp.format(MIN_ORDER));
        }

        long discount = discountFor(subtotalPiastres);

        usedCodes.computeIfAbsent(customer, k -> new HashSet<>()).add(normalizedCode);

        return discount;
    }

    public boolean hasUsed(Phone customer, String code) {
        String normalizedCode = code == null ? null : code.trim().toUpperCase();
        if(normalizedCode == null || normalizedCode.isBlank()) {
            return false;
        }
        return usedCodes.getOrDefault(customer, Set.of()).contains(normalizedCode);
    }

}
