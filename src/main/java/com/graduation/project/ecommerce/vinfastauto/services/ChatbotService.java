package com.graduation.project.ecommerce.vinfastauto.services;

import com.graduation.project.ecommerce.vinfastauto.dtos.request.ChatbotMessageRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.ChatbotMessageResponse;

public interface ChatbotService {

    ChatbotMessageResponse ask(ChatbotMessageRequest request);
}
