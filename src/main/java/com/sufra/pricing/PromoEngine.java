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
    private final Map<String, PromoRule> rules = new HashMap<>();

    public PromoEngine() {
        register(SUFRA20, PromoRule.percentOff(PERCENT).cappedAt(MAX_DISCOUNT));
    }

    /** No code (null or blank) means no discount. */
    public long discountFor(String code, long subtotalPiastres) {
        if (code == null || code.isBlank()) {
            return 0;
        }

        String normalized = normalize(code);
        PromoRule rule = rules.get(normalized);

        if (rule == null) {
            throw new InvalidPromoException("Unknown promo code: " + code);
        }

        if (subtotalPiastres < MIN_ORDER) {
            String message = String.format(
                    "%s requires a minimum order of %s, but subtotal is %s",
                    normalized, Egp.format(MIN_ORDER), Egp.format(subtotalPiastres));

            throw new InvalidPromoException(message);
        }

        return rule.discountFor(subtotalPiastres);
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

    public void register(String code, PromoRule rule) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("code is required");
        }
        if (rule == null) {
            throw new IllegalArgumentException("rule is required");
        }
        String normalized = normalize(code);
        if (rules.containsKey(normalized)) {
            throw new IllegalArgumentException("code already registered: " + normalized);
        }
        rules.put(normalized, rule);
    }
}
