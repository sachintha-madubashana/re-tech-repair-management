package io.github.sachintha_madubashana.retech.retechrepairmanagement.util;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

public final class SearchTermUtil {
    private SearchTermUtil() {}

    public static List<String> toTerms(String query){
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

}
