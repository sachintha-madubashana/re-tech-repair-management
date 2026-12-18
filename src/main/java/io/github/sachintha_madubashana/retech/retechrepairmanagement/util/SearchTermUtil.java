package io.github.sachintha_madubashana.retech.retechrepairmanagement.util;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

public final class SearchTermUtil {
    private SearchTermUtil() {
        // Utility class
    }

    public static List<String> toTerms(String query) {
        return query == null || query.isBlank()
                ? List.of()
                : List.of(query.trim().split("\\s+"));
    }

    public static List<String> normalizeForLike(List<String> terms) {
        if (terms == null) {
            return List.of();
        }
        return terms.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(term -> !term.isEmpty())
                .map(term -> "%" + term.toLowerCase(Locale.ROOT) + "%")
                .toList();
    }

    // Normalizes literal substring search terms and bounds query complexity
    public static List<String> normalizeForLikeLiteralTerms(List<String> terms) {
        if (terms == null) {
            return List.of();
        }
        return terms.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(term -> !term.isEmpty())
                .map(term -> term.toLowerCase(Locale.ROOT)
                        .replace("\\", "\\\\")
                        .replace("%", "\\%")
                        .replace("_", "\\_"))
                .map(escaped -> "%" + escaped + "%")
                .distinct()
                .limit(10)
                .toList();
    }

    public static Integer ifIdInSearchTermsGetIndex(List<String> terms, IdFormatter.Type type) {
        if (terms == null || terms.isEmpty()) {
            return -1;
        }
        for (String term : terms) {
            if (term == null || term.isBlank()) continue;
            if (IdFormatter.isValidFormattedId(term, type)) return terms.indexOf(term);
        }
        return -1;
    }
}
