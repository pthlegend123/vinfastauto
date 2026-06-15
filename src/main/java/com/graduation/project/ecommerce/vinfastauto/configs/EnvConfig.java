package com.graduation.project.ecommerce.vinfastauto.configs;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.util.StringUtils;

public final class EnvConfig {

    private static final Dotenv DOTENV = Dotenv.configure()
            .ignoreIfMissing()
            .load();

    private EnvConfig() {
    }

    public static String getRequired(String key) {
        String value = get(key);
        if (!StringUtils.hasText(value)) {
            throw new IllegalStateException("Missing required environment variable: " + key);
        }
        return value;
    }

    public static String get(String key) {
        String envValue = System.getenv(key);
        if (StringUtils.hasText(envValue)) {
            return envValue;
        }
        return DOTENV.get(key);
    }
}
