package com.sufra.payment;

public record Card(String last4) implements Payment {
    public Card {
        if (last4 == null || last4.length() != 4 || !last4.matches("\\d{4}")) {
            throw new IllegalArgumentException("Card must be a 4-digit string");
        }
    }
}
