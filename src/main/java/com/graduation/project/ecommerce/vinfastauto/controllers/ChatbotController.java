package com.graduation.project.ecommerce.vinfastauto.controllers;

import com.graduation.project.ecommerce.vinfastauto.dtos.request.ChatbotMessageRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.ChatbotMessageResponse;
import com.graduation.project.ecommerce.vinfastauto.payloads.ApiResponse;
import com.graduation.project.ecommerce.vinfastauto.services.ChatbotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/chatbot")
@RequiredArgsConstructor
public class ChatbotController {

    private final ChatbotService chatbotService;

    @PostMapping("/messages")
    public ResponseEntity<ApiResponse<ChatbotMessageResponse>> ask(@Valid @RequestBody ChatbotMessageRequest request) {
        ChatbotMessageResponse response = chatbotService.ask(request);
        return ResponseEntity.ok(ApiResponse.success("Chatbot phản hồi thành công", response));
    }
}
