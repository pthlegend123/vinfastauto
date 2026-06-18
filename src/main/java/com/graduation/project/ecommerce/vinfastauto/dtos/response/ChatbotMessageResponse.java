package com.graduation.project.ecommerce.vinfastauto.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatbotMessageResponse {

    private String reply;
    private String poweredBy;
    private String privacyNotice;
    private List<String> sources;
}
