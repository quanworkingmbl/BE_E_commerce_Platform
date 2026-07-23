package com.ecommerce.common.util;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

public final class SlugUtils {

    private static final Pattern NON_LATIN = Pattern.compile("[^\\w-]");
    private static final Pattern WHITESPACE = Pattern.compile("[\\s]+");

    private SlugUtils() {
    }

    public static String toSlug(String input) {
        if (input == null || input.isBlank()) {
            return "item";
        }
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD);
        normalized = normalized.replaceAll("\\p{M}", "");
        normalized = WHITESPACE.matcher(normalized.trim().toLowerCase(Locale.ROOT)).replaceAll("-");
        normalized = NON_LATIN.matcher(normalized).replaceAll("");
        return normalized.isBlank() ? "item" : normalized;
    }

    public static String uniqueSlug(String base, java.util.function.Predicate<String> existsChecker) {
        String slug = toSlug(base);
        if (!existsChecker.test(slug)) {
            return slug;
        }
        int counter = 1;
        while (existsChecker.test(slug + "-" + counter)) {
            counter++;
        }
        return slug + "-" + counter;
    }
}
