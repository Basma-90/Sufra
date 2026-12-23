package com.sufra.payment;

import com.sufra.common.Phone;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Issue G, part 2: three ways to pay, and the compiler knows there are only three. */
class PaymentDeskTest {

    @Test
    void paymentIsASealedInterfaceWithThreeRecords() {
        assertTrue(Payment.class.isSealed(), "Payment should be sealed");
        assertEquals(3, Payment.class.getPermittedSubclasses().length);
        assertTrue(CashOnDelivery.class.isRecord());
        assertTrue(Card.class.isRecord());
        assertTrue(Wallet.class.isRecord());
    }

    @Test
    void eachPaymentHasItsOwnReceiptLine() {
        assertEquals("Cash on delivery, change for EGP 500.00", PaymentDesk.describe(new CashOnDelivery(50_000)));
        assertEquals("Cash on delivery, exact amount", PaymentDesk.describe(new CashOnDelivery(0)));
        assertEquals("Card ending 4242", PaymentDesk.describe(new Card("4242")));
        assertEquals("Wallet 010****5678", PaymentDesk.describe(new Wallet(new Phone("01012345678"))));
    }

    @Test
    void onlyTheWalletHasAFee() {
        assertEquals(0, PaymentDesk.feeFor(new CashOnDelivery(0), 17_500));
        assertEquals(0, PaymentDesk.feeFor(new Card("4242"), 17_500));
        assertEquals(PaymentDesk.WALLET_FEE, PaymentDesk.feeFor(new Wallet(new Phone("01012345678")), 17_500));
    }

    @Test
    void theRiderNeedsEnoughChange() {
        assertEquals(0, PaymentDesk.feeFor(new CashOnDelivery(17_500), 17_500));
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> PaymentDesk.feeFor(new CashOnDelivery(10_000), 17_500));
        assertEquals("Change for EGP 100.00 does not cover the total EGP 175.00", e.getMessage());
    }

    @Test
    void cardsOnlyKeepTheLastFourDigits() {
        assertThrows(IllegalArgumentException.class, () -> new Card("424"));
        assertThrows(IllegalArgumentException.class, () -> new Card("42a2"));
        assertThrows(IllegalArgumentException.class, () -> new Card(null));
    }

    @Test
    void changeCannotBeNegative() {
        assertThrows(IllegalArgumentException.class, () -> new CashOnDelivery(-1));
    }
}