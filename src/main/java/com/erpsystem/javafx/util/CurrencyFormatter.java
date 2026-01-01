package com.erpsystem.javafx.util;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Currency formatting utility for KSH (Kenyan Shilling)
 */
public class CurrencyFormatter {
    private static final Locale KSH_LOCALE = Locale.forLanguageTag("en-KE");
    private static final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(KSH_LOCALE);

    public CurrencyFormatter() {
    }

    public static String format(double amount) {
        return String.format("KSH %.2f", amount);
    }

    public static String formatShort(double amount) {
        if (amount >= 1_000_000) {
            return String.format("KSH %.2fM", amount / 1_000_000);
        } else if (amount >= 1_000) {
            return String.format("KSH %.2fK", amount / 1_000);
        }
        return String.format("KSH %.2f", amount);
    }

    public static double parse(String amount) throws NumberException {
        try {
            String cleaned = amount.replaceAll("[^0-9.-]", "");
            return Double.parseDouble(cleaned);
        } catch (NumberFormatException e) {
            throw new NumberException("Invalid currency format: " + amount, e);
        }
    }

    public static class NumberException extends Exception {
        public NumberException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
