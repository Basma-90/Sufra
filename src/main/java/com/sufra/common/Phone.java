package com.sufra.common;

import java.util.Objects;

/** A customer's mobile number: valid from the moment it exists, and printed masked. */
public record Phone (String value){

    public Phone {
        if (value == null || value.length() != 11 || !value.startsWith("01")
                || !value.chars().allMatch(Character::isDigit)) {
            throw new IllegalArgumentException("Phone must be 11 digits starting with 01");
        }
    }

    public String masked() {
        return value.substring(0, 3) + "****" + value.substring(7);
    }

    public String toString() {
        return masked();
    }
}