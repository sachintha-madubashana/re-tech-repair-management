package io.github.sachintha_madubashana.retech.retechrepairmanagement.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Objects;

public class CurrencyFormater {
    private CurrencyFormater() {}

    public static String formatAmount(BigDecimal amount) {
        Objects.requireNonNull(amount, "amount must not be null");
        return String.format(Locale.ROOT, "LKR %,.2f", amount);
    }

    public static String formatNumber(BigDecimal number) {
        Objects.requireNonNull(number, "number must not be null");
        return String.format(Locale.ROOT, "%,.2f", number);
    }
}