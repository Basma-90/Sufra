package com.sufra.payment;

import com.sufra.common.Egp;

public final class PaymentDesk {

    public static final long WALLET_FEE = 200;

    private PaymentDesk() {
        // Prevent instantiation
    }

    public static String describe(Payment payment) {

        return switch (payment) {
            case CashOnDelivery cod -> cod.changeForPiastres() == 0 ? "Cash on delivery, exact amount"
                    : "Cash on delivery, change for " + Egp.format(cod.changeForPiastres());
            case Card card -> "Card ending " + card.last4();
            case Wallet wallet -> "Wallet " + wallet.phone().masked();
        };

    }

    public static long feeFor(Payment payment, long totalPiastres) {
        return switch (payment) {
            case CashOnDelivery cash -> {
                if (cash.changeForPiastres() != 0
                        && cash.changeForPiastres() < totalPiastres) {
                    throw new IllegalArgumentException(
                            "Change for " + Egp.format(cash.changeForPiastres())
                                    + " does not cover the total " + Egp.format(totalPiastres));
                }
                yield 0;
            }
            case Card ignored -> 0;
            case Wallet ignored -> WALLET_FEE;
        };
    }
}