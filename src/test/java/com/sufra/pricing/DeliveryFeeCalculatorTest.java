package com.sufra.pricing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DeliveryFeeCalculatorTest {

    @ParameterizedTest
    @CsvSource({
        "29999, 4000",  
        "30000, 0",     
        "30001, 0"      
    })
    void freeDeliveryFromEgp300(long subtotalPiastres, long expectedFee) {
        assertEquals(expectedFee, new DeliveryFeeCalculator().feeFor(subtotalPiastres, 9));
    }
}