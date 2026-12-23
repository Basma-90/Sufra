package com.sufra.order;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Issue G, part 1: Receipt becomes a record that refuses impossible numbers. */
class ReceiptRecordTest {

    @Test
    void receiptIsARecord() {
        assertTrue(Receipt.class.isRecord(), "Receipt should be declared as a record");
    }

    @Test
    void theTotalIsSubtotalMinusDiscountPlusDelivery() {
        assertEquals(17_500, new Receipt(20_000, 4_000, 1_500).total());
    }

    @Test
    void twoReceiptsWithTheSameNumbersAreEqual() {
        assertEquals(new Receipt(20_000, 4_000, 1_500), new Receipt(20_000, 4_000, 1_500));
    }

    @Test
    void theReceiptLineDoesNotChange() {
        assertEquals("Subtotal EGP 200.00 | Discount EGP 40.00 | Delivery EGP 15.00 | Total EGP 175.00",
                new Receipt(20_000, 4_000, 1_500).toString());
    }

    @Test
    void negativeAmountsAreRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Receipt(-1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Receipt(20_000, -1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Receipt(20_000, 0, -1));
    }

    @Test
    void aDiscountCannotBeBiggerThanTheSubtotal() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new Receipt(10_000, 10_001, 0));
        assertEquals("Discount EGP 100.01 is more than the subtotal EGP 100.00", e.getMessage());
    }
}