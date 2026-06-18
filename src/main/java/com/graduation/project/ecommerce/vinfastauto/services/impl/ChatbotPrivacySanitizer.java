package com.graduation.project.ecommerce.vinfastauto.services.impl;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class ChatbotPrivacySanitizer {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "\\b[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}\\b",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern VIETNAM_PHONE_PATTERN = Pattern.compile(
            "(?<!\\d)(?:\\+?84|0)(?:[\\s.-]?\\d){8,10}(?!\\d)"
    );
    private static final Pattern LONG_NUMBER_PATTERN = Pattern.compile("(?<!\\d)\\d{9,}(?!\\d)");

    public String sanitize(String input) {
        if (input == null || input.isBlank()) {
            return "";
        }
        String sanitized = EMAIL_PATTERN.matcher(input).replaceAll("[email da duoc an]");
        sanitized = VIETNAM_PHONE_PATTERN.matcher(sanitized).replaceAll("[so dien thoai da duoc an]");
        sanitized = LONG_NUMBER_PATTERN.matcher(sanitized).replaceAll("[ma so nhay cam da duoc an]");
        return sanitized.trim();
    }
}
