package io.github.sachintha_madubashana.retech.retechrepairmanagement.util;

import java.math.BigDecimal;

public class RepairRecordValidator {
    private RepairRecordValidator() {
        // Utility class
    }

    public static String validateRequiredText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            return fieldName + " is required.";
        }
        return null;
    }

    public static String validateRequiredText(String value, String fieldName, int maxLength) {
        String validationError = validateRequiredText(value, fieldName);
        if (validationError != null) {
            return validationError;
        }
        if (value.trim().length() > maxLength) {
            return fieldName + " must not exceed " + maxLength + " characters.";
        }
        return null;
    }

    public static String validateOptionalText(String value, String fieldName, int maxLength) {
        if (value != null && !value.isBlank() && value.trim().length() > maxLength) {
            return fieldName + " must not exceed " + maxLength + " characters.";
        }
        return null;
    }

    public static boolean isNegative(BigDecimal amount) {
        return amount != null && amount.signum() < 0;
    }
}