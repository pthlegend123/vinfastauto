package com.graduation.project.ecommerce.vinfastauto.services.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.graduation.project.ecommerce.vinfastauto.configs.EnvConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class GeminiClient {

    private static final String DEFAULT_MODEL = "gemini-2.5-flash";
    private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent";
    private static final int DEFAULT_TIMEOUT_SECONDS = 12;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public boolean isConfigured() {
        return StringUtils.hasText(EnvConfig.get("GEMINI_API_KEY"));
    }

    public String generate(String systemInstruction, String prompt) {
        String apiKey = EnvConfig.get("GEMINI_API_KEY");
        if (!StringUtils.hasText(apiKey)) {
            return null;
        }

        String model = normalizeModelName(EnvConfig.get("GEMINI_MODEL"));

        try {
            String payload = objectMapper.writeValueAsString(buildPayload(systemInstruction, prompt));
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(String.format(GEMINI_API_URL, URLEncoder.encode(model, StandardCharsets.UTF_8))))
                    .timeout(Duration.ofSeconds(resolveTimeoutSeconds()))
                    .header("x-goog-api-key", apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.warn("Gemini API returned status={} body={}", response.statusCode(), abbreviate(response.body()));
                return null;
            }
            return extractText(response.body());
        } catch (IOException e) {
            log.warn("Gemini API request failed: {}", e.getMessage());
            return null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Gemini API request interrupted");
            return null;
        }
    }

    private Map<String, Object> buildPayload(String systemInstruction, String prompt) {
        return Map.of(
                "systemInstruction", Map.of(
                        "parts", List.of(Map.of("text", systemInstruction))
                ),
                "contents", List.of(Map.of(
                        "role", "user",
                        "parts", List.of(Map.of("text", prompt))
                )),
                "generationConfig", Map.of(
                        "maxOutputTokens", 520
                )
        );
    }

    private int resolveTimeoutSeconds() {
        String configuredTimeout = EnvConfig.get("GEMINI_TIMEOUT_SECONDS");
        if (!StringUtils.hasText(configuredTimeout)) {
            return DEFAULT_TIMEOUT_SECONDS;
        }
        try {
            int timeout = Integer.parseInt(configuredTimeout.trim());
            return Math.max(5, Math.min(timeout, 30));
        } catch (NumberFormatException ex) {
            return DEFAULT_TIMEOUT_SECONDS;
        }
    }

    private String normalizeModelName(String model) {
        if (!StringUtils.hasText(model)) {
            return DEFAULT_MODEL;
        }
        return model.replace("models/", "").trim();
    }

    private String extractText(String body) throws IOException {
        JsonNode root = objectMapper.readTree(body);
        JsonNode parts = root.path("candidates").path(0).path("content").path("parts");
        if (!parts.isArray()) {
            return null;
        }

        StringBuilder text = new StringBuilder();
        for (JsonNode part : parts) {
            String value = part.path("text").asText("");
            if (StringUtils.hasText(value)) {
                if (!text.isEmpty()) {
                    text.append('\n');
                }
                text.append(value.trim());
            }
        }
        return StringUtils.hasText(text.toString()) ? text.toString() : null;
    }

    private String abbreviate(String value) {
        if (value == null) {
            return "";
        }
        return value.length() <= 300 ? value : value.substring(0, 300) + "...";
    }
}
