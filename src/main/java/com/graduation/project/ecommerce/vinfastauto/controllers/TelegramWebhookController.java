package com.graduation.project.ecommerce.vinfastauto.controllers;

import com.graduation.project.ecommerce.vinfastauto.services.TelegramService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;


@RequiredArgsConstructor
@RestController
@RequestMapping("/telegram")
public class TelegramWebhookController {

    private final TelegramService telegramService;

    @PostMapping("/webhook")
    public ResponseEntity<String> handleTelegramWebhook(@RequestBody JsonNode payload) {
        if (!payload.has("message")) {
            return ResponseEntity.ok("OK");
        }
        telegramService.handleTelegramWebhook(payload);
        return  ResponseEntity.ok("OK");

    }
}
