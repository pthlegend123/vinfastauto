package com.graduation.project.ecommerce.vinfastauto.services;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import tools.jackson.databind.JsonNode;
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

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class TelegramService {

    private static final Cache<String, String> telegramSessionIds = Caffeine.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .maximumSize(10000) // Giới hạn tối đa 10,000 session trong RAM để tránh overload
            .build();
    private static final Cache<String, String> chatStates = Caffeine.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .maximumSize(10000) // Giới hạn tối đa 10,000 session trong RAM để tránh overload
            .build();
    private final Telegram telegram;
    private final OtpVerificationRepository otpVerificationRepository;

    public String generateSession(String phoneNumber) {
        String sessionId = "session"+ UUID.randomUUID().toString();
        telegramSessionIds.put(sessionId, phoneNumber);
        return String.join("=", telegram.getBotUrl(), sessionId);
    }

    public void handleTelegramWebhook(JsonNode payload) {
        JsonNode message = payload.get("message");
        String chatId = message.get("chat").get("id").asText();

        // ==============================================================
        // LUỒNG 1: XỬ LÝ LỆNH /START
        // ==============================================================
        if (message.has("text")) {
            String text = message.get("text").asText();
            if (text.startsWith("/start ")) {
                String sessionId = text.substring(7).trim();

                // Lấy giá trị trực tiếp, nếu hết hạn hoặc không có sẽ trả về null
                String expectedPhone = telegramSessionIds.getIfPresent(sessionId);

                if (expectedPhone != null) {
                    chatStates.put(chatId, expectedPhone); // put vẫn giữ nguyên
                    telegramSessionIds.invalidate(sessionId); // Dùng invalidate thay cho remove
                    sendRequestContactButton(chatId);
                } else {
                    sendErrorMessage(chatId);
                }
            }
        }

        // ==============================================================
        // LUỒNG 2: XỬ LÝ SỐ ĐIỆN THOẠI TRẢ VỀ
        // ==============================================================
        if (message.has("contact")) {
            JsonNode contact = message.get("contact");
            String rawPhone = contact.get("phone_number").asText();

            // 1. CHUẨN HÓA
            String normalizedPhone = normalizePhoneNumber(rawPhone);

            // 2. SO SÁNH CHÉO VỚI CACHE
            String expectedPhone = chatStates.getIfPresent(chatId); // Dùng getIfPresent

            if (expectedPhone != null) {

                if (expectedPhone.equals(normalizedPhone)) {
                    try {
                        OtpVerification otp = otpVerificationRepository
                                .findTopByPhoneAndPurposeAndIsVerifiedFalseAndExpiresAtAfterOrderByCreatedAtDesc(
                                        normalizedPhone, OtpPurpose.REGISTER, LocalDateTime.now())
                                .orElseThrow(() -> new AppException(ErrorCode.OTP_NOT_FOUND));

                        String otpCode = otp.getOtpCode();
                        if (otpCode != null) {
                            sendTextMessage(chatId, "✅ Xác thực thành công! Mã OTP của bạn là: *" + otpCode + "*\nMã có hiệu lực trong 5 phút.");
                        } else {
                            sendTextMessage(chatId, "⚠️ Không tìm thấy mã OTP nào đang chờ hoặc mã đã hết hạn.");
                        }
                    } catch (AppException e) {
                        sendTextMessage(chatId, "⚠️ Không tìm thấy mã OTP nào đang chờ hoặc mã đã hết hạn.");
                    }
                } else {
                    sendTextMessage(chatId, "❌ Gian lận: Số điện thoại Telegram không khớp với số đã nhập trên website!");
                }

                // 3. DỌN RÁC
                chatStates.invalidate(chatId); // Dùng invalidate thay cho remove

            } else {
                sendTextMessage(chatId, "⚠️ Phiên làm việc đã hết hạn hoặc bạn chưa yêu cầu mã OTP từ website.");
            }
        }
    }
    private void sendRequestContactButton(String chatId){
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
                  "text": "📱 Chia sẻ số điện thoại",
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
            // 4. Bắn request (POST)
            restTemplate.postForEntity(telegramApiUrl, request, String.class);
            System.out.println("Đã gửi nút yêu cầu số điện thoại tới chatId: " + chatId);
        } catch (Exception e) {
            // Bắt lỗi trong trường hợp mất mạng, sai token, hoặc user đã block Bot
            System.err.println("Lỗi khi gọi API Telegram: " + e.getMessage());
        }
    }

    private void sendErrorMessage(String chatId) {
        String telegramApiUrl = telegram.getApiUrl() + telegram.getToken() + "/sendMessage";

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Gắn thêm Inline Keyboard chứa link quay lại hệ thống web
        String payload = """
        {
          "chat_id": "%s",
          "text": "⚠️ Phiên xác thực không tồn tại hoặc đã quá hạn. Vui lòng quay lại hệ thống để tạo yêu cầu lấy mã OTP mới.",
          "reply_markup": {
            "inline_keyboard": [
              [
                {
                  "text": "🌐 Quay lại hệ thống",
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
            System.out.println("Đã gửi thông báo lỗi session tới chatId: " + chatId);
        } catch (Exception e) {
            System.err.println("Lỗi khi gửi thông báo lỗi qua Telegram: " + e.getMessage());
        }
    }

    private void sendTextMessage(String chatId, String text) {
        String telegramApiUrl = telegram.getApiUrl() + telegram.getToken() + "/sendMessage";
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Chú ý: parse_mode = Markdown để làm in đậm chữ (Ví dụ bọc OTP trong dấu sao: *123456*)
        String payload = """
            {
              "chat_id": "%s",
              "text": "%s",
              "parse_mode": "Markdown"
            }
            """.formatted(chatId, text.replace("\n", "\\n")); // Replace \n để khỏi lỗi JSON

        HttpEntity<String> request = new HttpEntity<>(payload, headers);
        try {
            restTemplate.postForEntity(telegramApiUrl, request, String.class);
        } catch (Exception e) {
            System.err.println("Lỗi gửi tin nhắn: " + e.getMessage());
        }
    }

    // Hàm chuẩn hóa đầu số điện thoại
    private String normalizePhoneNumber(String phone) {
        phone = phone.replaceAll("\\s+", ""); // Cắt khoảng trắng nếu có
        if (phone.startsWith("+84")) {
            return "0" + phone.substring(3);
        }
        if (phone.startsWith("84")) {
            return "0" + phone.substring(2);
        }
        return phone;
    }
}
