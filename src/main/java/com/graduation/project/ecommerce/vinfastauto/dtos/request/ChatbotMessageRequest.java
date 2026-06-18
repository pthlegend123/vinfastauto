package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatbotMessageRequest {

    @NotBlank(message = "Vui lòng nhập nội dung cần tư vấn")
    @Size(max = 1200, message = "Nội dung chat tối đa 1200 ký tự")
    private String message;

    private List<ChatMessage> history;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChatMessage {
        private String role;

        @Size(max = 1200, message = "Một tin nhắn lịch sử tối đa 1200 ký tự")
        private String content;
    }
}
