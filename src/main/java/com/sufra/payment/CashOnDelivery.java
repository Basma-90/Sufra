package com.sufra.payment;

public record CashOnDelivery(long changeForPiastres) implements Payment {
    public CashOnDelivery {
        if (changeForPiastres < 0) {
            throw new IllegalArgumentException("Change cannot be negative");
        }
    }

}
