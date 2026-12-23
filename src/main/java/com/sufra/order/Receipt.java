package com.sufra.order;

import com.sufra.common.Egp;

/** What the customer pays, broken down. All amounts in piastres. */
public record Receipt(long subtotal, long discount, long deliveryFee) {

    public Receipt {
        if (subtotal < 0 || discount < 0 || deliveryFee < 0) {
            throw new IllegalArgumentException("Amounts cannot be negative");
        }

        if (discount > subtotal) {
            throw new IllegalArgumentException("Discount " + Egp.format(discount) + " is more than the subtotal " + Egp.format(subtotal));
        }
    }

    public long total() {
        return subtotal - discount + deliveryFee;
    }

    @Override
    public String toString() {
        return "Subtotal " + Egp.format(subtotal)
                + " | Discount " + Egp.format(discount)
                + " | Delivery " + Egp.format(deliveryFee)
                + " | Total " + Egp.format(total());
    }
}
