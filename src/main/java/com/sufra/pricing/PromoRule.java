package com.sufra.pricing;

@FunctionalInterface
public interface PromoRule {
    /**
     * Returns the discount in piastres for the given subtotal and promo code.
     * @param subtotalPiastres the subtotal in piastres (1 EGP = 100 piastres)
     * @return the discount in piastres, or 0 if no discount applies
     * @throws InvalidPromoException if the promo code is invalid or not applicable
     */
    long discountFor(long subtotalPiastres);

    default PromoRule cappedAt(long maxPiastres){
        return subtotalPiastres -> {
            long discount = discountFor(subtotalPiastres);
            return Math.min(discount, maxPiastres);
        };
    }

    static PromoRule percentOff(int percent){
        if (percent < 1 || percent > 100) {
            throw new IllegalArgumentException("percent must be between 1 and 100");
        }
        return subtotalPiastres -> subtotalPiastres * percent / 100;
    }
}
