package com.graduation.project.ecommerce.vinfastauto.services;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.graduation.project.ecommerce.vinfastauto.dtos.Telegram;
import com.graduation.project.ecommerce.vinfastauto.entities.OtpVerification;
import com.graduation.project.ecommerce.vinfastauto.enums.OtpPurpose;
import com.graduation.project.ecommerce.vinfastauto.exceptions.AppException;
import com.graduation.project.ecommerce.vinfastauto.exceptions.ErrorCode;
import com.graduation.project.ecommerce.vinfastauto.repositories.OtpVerificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.JsonNode;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class TelegramService {

    private record OtpSession(String phone, OtpPurpose purpose) {
    }

    private static final Cache<String, OtpSession> telegramSessionIds = Caffeine.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .maximumSize(10000)
            .build();

    private static final Cache<String, OtpSession> chatStates = Caffeine.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .maximumSize(10000)
            .build();

    private final Telegram telegram;
    private final OtpVerificationRepository otpVerificationRepository;

    public String generateSession(String phoneNumber) {
        return generateSession(phoneNumber, OtpPurpose.REGISTER);
    }

    public String generateSession(String phoneNumber, OtpPurpose purpose) {
        String sessionId = "session" + UUID.randomUUID();
        telegramSessionIds.put(sessionId, new OtpSession(phoneNumber, purpose));
        return String.join("=", telegram.getBotUrl(), sessionId);
    }

    public void handleTelegramWebhook(JsonNode payload) {
        JsonNode message = payload.get("message");
        String chatId = message.get("chat").get("id").asText();

        if (message.has("text")) {
            String text = message.get("text").asText();
            if (text.startsWith("/start ")) {
                handleStartCommand(chatId, text.substring(7).trim());
            }
        }

        if (message.has("contact")) {
            handleContact(chatId, message.get("contact"));
        }
    }

    private void handleStartCommand(String chatId, String sessionId) {
        OtpSession session = telegramSessionIds.getIfPresent(sessionId);

        if (session != null) {
            chatStates.put(chatId, session);
            telegramSessionIds.invalidate(sessionId);
            sendRequestContactButton(chatId);
        } else {
            sendErrorMessage(chatId);
        }
    }

    private void handleContact(String chatId, JsonNode contact) {
        String normalizedPhone = normalizePhoneNumber(contact.get("phone_number").asText());
        OtpSession session = chatStates.getIfPresent(chatId);

        if (session == null) {
            sendTextMessage(chatId, "Phiên làm việc đã hết hạn hoặc bạn chưa yêu cầu mã OTP từ website.");
            return;
        }

        if (session.phone().equals(normalizedPhone)) {
            sendOtpCode(chatId, normalizedPhone, session.purpose());
        } else {
            sendTextMessage(chatId, "Số điện thoại Telegram không khớp với số đã nhập trên website.");
        }

        chatStates.invalidate(chatId);
    }

    private void sendOtpCode(String chatId, String phone, OtpPurpose purpose) {
        try {
            OtpVerification otp = otpVerificationRepository
                    .findTopByPhoneAndPurposeAndIsVerifiedFalseAndExpiresAtAfterOrderByCreatedAtDesc(
                            phone, purpose, LocalDateTime.now())
                    .orElseThrow(() -> new AppException(ErrorCode.OTP_NOT_FOUND));

            String otpCode = otp.getOtpCode();
            if (otpCode != null) {
                sendTextMessage(chatId, "Xác thực thành công! Mã OTP của bạn là: *" + otpCode
                        + "*\nMã có hiệu lực trong 5 phút.");
            } else {
                sendTextMessage(chatId, "Không tìm thấy mã OTP đang chờ hoặc mã đã hết hạn.");
            }
        } catch (AppException e) {
            sendTextMessage(chatId, "Không tìm thấy mã OTP đang chờ hoặc mã đã hết hạn.");
        }
    }

    private void sendRequestContactButton(String chatId) {
        String telegramApiUrl = telegram.getApiUrl() + telegram.getToken() + "/sendMessage";
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String payload = """
        {
          "chat_id": "%s",
          "text": "Xác thực phiên làm việc thành công! Vui lòng ấn nút bên dưới để chia sẻ số điện thoại và nhận mã OTP.",
          "reply_markup": {
            "keyboard": [
              [
                {
                  "text": "Chia sẻ số điện thoại",
                  "request_contact": true
                }
              ]
            ],
            "resize_keyboard": true,
            "one_time_keyboard": true
          }
        }
        """.formatted(chatId);
        HttpEntity<String> request = new HttpEntity<>(payload, headers);

        try {
            restTemplate.postForEntity(telegramApiUrl, request, String.class);
        } catch (Exception e) {
            System.err.println("Lỗi khi gọi API Telegram: " + e.getMessage());
        }
    }

    private void sendErrorMessage(String chatId) {
        String telegramApiUrl = telegram.getApiUrl() + telegram.getToken() + "/sendMessage";
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String payload = """
        {
          "chat_id": "%s",
          "text": "Phiên xác thực không tồn tại hoặc đã quá hạn. Vui lòng quay lại hệ thống để tạo yêu cầu lấy mã OTP mới.",
          "reply_markup": {
            "inline_keyboard": [
              [
                {
                  "text": "Quay lại hệ thống",
                  "url": "https://project-vinstore.online"
                }
              ]
            ]
          }
        }
        """.formatted(chatId);

        HttpEntity<String> request = new HttpEntity<>(payload, headers);

        try {
            restTemplate.postForEntity(telegramApiUrl, request, String.class);
        } catch (Exception e) {
            System.err.println("Lỗi khi gửi thông báo lỗi qua Telegram: " + e.getMessage());
        }
    }

    private void sendTextMessage(String chatId, String text) {
        String telegramApiUrl = telegram.getApiUrl() + telegram.getToken() + "/sendMessage";
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String payload = """
            {
              "chat_id": "%s",
              "text": "%s",
              "parse_mode": "Markdown"
            }
            """.formatted(chatId, text.replace("\n", "\\n"));

        HttpEntity<String> request = new HttpEntity<>(payload, headers);
        try {
            restTemplate.postForEntity(telegramApiUrl, request, String.class);
        } catch (Exception e) {
            System.err.println("Lỗi gửi tin nhắn: " + e.getMessage());
        }
    }

    private String normalizePhoneNumber(String phone) {
        phone = phone.replaceAll("\\s+", "");
        if (phone.startsWith("+84")) {
            return "0" + phone.substring(3);
        }
        if (phone.startsWith("84")) {
            return "0" + phone.substring(2);
        }
        return phone;
    }
}
