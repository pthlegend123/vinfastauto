package com.graduation.project.ecommerce.vinfastauto.commons.utils;

import java.util.regex.Pattern;

/**
 * Utility class cho các thao tác liên quan đến String
 */
public final class StringUtils {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$");

    private StringUtils() {}

    public static boolean isNullOrBlank(String str) {
        return str == null || str.isBlank();
    }

    public static boolean isValidEmail(String email) {
        if (isNullOrBlank(email)) return false;
        return EMAIL_PATTERN.matcher(email).matches();
    }

    public static String toSlug(String input) {
        if (isNullOrBlank(input)) return "";
        return input.toLowerCase()
                .trim()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-");
    }
}
