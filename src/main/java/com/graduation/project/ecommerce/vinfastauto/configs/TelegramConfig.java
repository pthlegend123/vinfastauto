package com.graduation.project.ecommerce.vinfastauto.configs;

import com.graduation.project.ecommerce.vinfastauto.dtos.Telegram;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TelegramConfig {

    @Bean
    public Telegram telegram() {
        return new Telegram(
                EnvConfig.getRequired("TELEGRAM_BOT_TOKEN"),
                EnvConfig.getRequired("TELEGRAM_API_URL"),
                EnvConfig.getRequired("TELEGRAM_BOT_URL")
        );
    }
}
