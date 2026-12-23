package com.sufra.payment;

import com.sufra.common.Phone;

public record Wallet(Phone phone) implements Payment {
    public Wallet {
        if (phone == null) {
            throw new IllegalArgumentException("Phone cannot be null");
        }
    }
}
