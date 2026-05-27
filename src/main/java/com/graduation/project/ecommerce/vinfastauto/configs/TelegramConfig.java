package com.graduation.project.ecommerce.vinfastauto.configs;

import com.graduation.project.ecommerce.vinfastauto.dtos.Telegram;
import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TelegramConfig {

    @Bean
    public Telegram telegram() {
        Dotenv dotenv = Dotenv.load();
        return new Telegram(dotenv.get("TELEGRAM_BOT_TOKEN"), dotenv.get("TELEGRAM_API_URL"), dotenv.get("TELEGRAM_BOT_URL"));
    }
}
