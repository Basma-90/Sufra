package com.sufra.common;

/** Formats money kept in long piastres: 12_550 -> "EGP 125.50". */
public final class Egp {
    private Egp() { }

    public static String format(long piastres) {
        String sign = piastres < 0 ? "-" : "";
        long abs = Math.abs(piastres);
        return String.format("%sEGP %,d.%02d", sign, abs / 100, abs % 100);
    }
}
