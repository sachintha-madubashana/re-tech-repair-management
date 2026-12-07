package io.github.sachintha_madubashana.retech.retechrepairmanagement.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Objects;

public class CurrencyFormater {
    private CurrencyFormater() {}

    public static String formatAmount(BigDecimal amount) {
        Objects.requireNonNull(amount, "amount must not be null");

        NumberFormat format = NumberFormat.getNumberInstance(Locale.US);
        format.setMinimumFractionDigits(2);
        format.setMaximumFractionDigits(2);
        return "LKR " + format.format(amount);
    }

    private static String formatNumber(BigDecimal number) {
        return NumberFormat.getNumberInstance(Locale.US).format(number);
    }
}