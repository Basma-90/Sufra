package com.sufra.order;

import com.sufra.pricing.DeliveryFeeCalculator;
import com.sufra.pricing.PromoEngine;

/** Prices an order: subtotal, minus the promo discount, plus delivery. */
public class Checkout {
    private final DeliveryFeeCalculator deliveryFees;
    private final PromoEngine promos;

    public Checkout(DeliveryFeeCalculator deliveryFees, PromoEngine promos) {
        this.deliveryFees = deliveryFees;
        this.promos = promos;
    }

    public Receipt price(Order order, int distanceKm, String promoCode) {
        if (order.isEmpty()) {
            throw new IllegalStateException("Cannot check out an empty order");
        }
        long subtotal = order.subtotalPiastres();
        long discount = promos.redeem(promoCode, subtotal, order.getCustomer());
        long fee = deliveryFees.feeFor(subtotal, distanceKm);   // free delivery is decided before the discount
        return new Receipt(subtotal, discount, fee);
    }
}
