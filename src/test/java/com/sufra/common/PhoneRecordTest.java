package com.sufra.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Issue G, part 1: Phone becomes a record. Same behaviour, much less code. */
class PhoneRecordTest {

    @Test
    void phoneIsARecord() {
        assertTrue(Phone.class.isRecord(), "Phone should be declared as a record");
    }

    @Test
    void twoPhonesWithTheSameNumberAreEqual() {
        Phone a = new Phone("01012345678");
        Phone b = new Phone("01012345678");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void theAccessorKeepsItsName() {
        assertEquals("01012345678", new Phone("01012345678").value());
    }

    @Test
    void printingAPhoneStillMasksIt() {
        assertEquals("010****5678", new Phone("01012345678").toString());
    }

    @Test
    void anInvalidNumberIsStillRefused() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new Phone("0101234567"));
        assertEquals("Phone must be 11 digits starting with 01", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> new Phone(null));
    }
}