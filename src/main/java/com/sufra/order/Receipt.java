package com.sufra.order;

import com.sufra.common.Egp;

/** What the customer pays, broken down. All amounts in piastres. */
public final class Receipt {
    private final long subtotal;
    private final long discount;
    private final long deliveryFee;

    public Receipt(long subtotal, long discount, long deliveryFee) {
        this.subtotal = subtotal;
        this.discount = discount;
        this.deliveryFee = deliveryFee;
    }

    public long getSubtotal()    { return subtotal; }
    public long getDiscount()    { return discount; }
    public long getDeliveryFee() { return deliveryFee; }

    public long getTotal() {
        return subtotal - discount + deliveryFee;
    }

    @Override
    public String toString() {
        return "Subtotal " + Egp.format(subtotal)
                + " | Discount " + Egp.format(discount)
                + " | Delivery " + Egp.format(deliveryFee)
                + " | Total " + Egp.format(getTotal());
    }
}
