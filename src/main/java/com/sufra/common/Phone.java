package com.sufra.common;

/** A customer's mobile number: valid from the moment it exists, and printed masked. */
public final class Phone {
    private final String value;

    public Phone(String value) {
        if (value == null || value.length() != 11 || !value.startsWith("01")
                || !value.chars().allMatch(Character::isDigit)) {
            throw new IllegalArgumentException("Phone must be 11 digits starting with 01");
        }
        this.value = value;
    }

    public String value() {
        return value;
    }

    /** "010****5678": never print a full number in logs or receipts. */
    public String masked() {
        return value.substring(0, 3) + "****" + value.substring(7);
    }

    @Override
    public String toString() {
        return masked();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if(o==null || getClass() != o.getClass())return false;

        Phone phone = (Phone) o;
        return value.equals(phone.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }
}
