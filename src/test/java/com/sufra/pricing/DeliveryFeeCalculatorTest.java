package com.sufra.pricing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DeliveryFeeCalculatorTest {

    private final DeliveryFeeCalculator calculator = new DeliveryFeeCalculator();

    @ParameterizedTest
    @CsvSource({
        "29999, 4000", 
        "30000, 0",    
        "30001, 0"      
    })
    void freeDeliveryFromEgp300(long subtotal, long expectedFee) {
        assertEquals(expectedFee, calculator.feeFor(subtotal, 9));
    }

    @ParameterizedTest
    @CsvSource({
        "1, 1500", "3, 1500",
        "4, 2500", "7, 2500",
        "8, 4000", "15, 4000"
    })
    void feeDependsOnDistance(int distanceKm, long expectedFee) {
        assertEquals(expectedFee, calculator.feeFor(10_000, distanceKm));
    }

    @Test
    void zeroSubtotalStillPaysTheFee() {
        assertEquals(1_500, calculator.feeFor(0, 2));
    }

    @Test
    void largeOrderIsFreeAtMaximumDistance() {
        assertEquals(0, calculator.feeFor(100_000, 15));
    }

    @Test
    void rejectsZeroDistance() {
        assertRejected(10_000, 0);
    }

    @Test
    void rejectsNegativeDistance() {
        assertRejected(10_000, -1);
    }

    @Test
    void rejectsDistanceJustOverTheMaximum() {
        assertRejected(10_000, 16);
    }

    @Test
    void freeDeliveryDoesNotExtendTheDeliveryZone() {
        assertRejected(30_000, 16);
    }

    private void assertRejected(long subtotal, int distanceKm) {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> calculator.feeFor(subtotal, distanceKm));
        assertEquals("Outside the delivery zone: " + distanceKm + " km", error.getMessage());
    }
}