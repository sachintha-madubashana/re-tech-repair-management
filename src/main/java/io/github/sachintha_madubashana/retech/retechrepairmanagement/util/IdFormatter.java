package io.github.sachintha_madubashana.retech.retechrepairmanagement.util;

import java.util.regex.Pattern;

public class IdFormatter {
    private static final String CUSTOMER_PREFIX = "C";
    private static final String REPAIR_PREFIX = "R";
    private static final String PART_PREFIX = "P";
    private static final String INVOICE_PREFIX = "I";

    private static final Pattern CUSTOMER_ID_PATTERN = createPrefixPattern(CUSTOMER_PREFIX);
    private static final Pattern REPAIR_ID_PATTERN = createPrefixPattern(REPAIR_PREFIX);
    private static final Pattern PART_ID_PATTERN = createPrefixPattern(PART_PREFIX);
    private static final Pattern INVOICE_ID_PATTERN = createPrefixPattern(INVOICE_PREFIX);

    private static Pattern createPrefixPattern(String prefix) {
        return Pattern.compile("^%?" + Pattern.quote(prefix) + "\\d+%?$", Pattern.CASE_INSENSITIVE);
    }

    private IdFormatter() {
    }

    private static String format(String prefix, int id) {
        return "%s%05d".formatted(prefix, id);
    }

    public static String formatCustomer(int id) {
        return format(CUSTOMER_PREFIX, id);
    }

    public static String formatRepair(int id) {
        return format(REPAIR_PREFIX, id);
    }

    public static String formatPart(int id) {
        return format(PART_PREFIX, id);
    }

    public static String formatInvoice(int id) {
        return format(INVOICE_PREFIX, id);
    }

    public static Integer getIdFromFormatedId(String id) {
        if (id == null || id.length() < 2) {
            return -1;
        }
        try {
            return Integer.parseInt(id.replaceAll("\\D", ""));
        } catch (NumberFormatException _) {
            return -1;
        }
    }

    public static boolean isValidFormattedId(String id, Type type) {
        if (id == null || id.length() < 2) {
            return false;
        }

        return switch (type) {
            case CUSTOMER -> CUSTOMER_ID_PATTERN.matcher(id).matches();
            case REPAIR -> REPAIR_ID_PATTERN.matcher(id).matches();
            case PART -> PART_ID_PATTERN.matcher(id).matches();
            case INVOICE -> INVOICE_ID_PATTERN.matcher(id).matches();
        };
    }

    public enum Type {
        CUSTOMER, REPAIR, PART, INVOICE
    }
}
