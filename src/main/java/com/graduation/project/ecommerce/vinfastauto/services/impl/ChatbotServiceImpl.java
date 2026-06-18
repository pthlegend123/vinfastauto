package com.graduation.project.ecommerce.vinfastauto.services.impl;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.graduation.project.ecommerce.vinfastauto.dtos.request.ChatbotMessageRequest;
import com.graduation.project.ecommerce.vinfastauto.dtos.response.ChatbotMessageResponse;
import com.graduation.project.ecommerce.vinfastauto.services.ChatbotService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.text.Normalizer;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class ChatbotServiceImpl implements ChatbotService {

    private static final int MAX_HISTORY_MESSAGES = 6;
    private static final Pattern PRICE_PATTERN = Pattern.compile("(\\d+(?:[.,]\\d+)?)\\s*(ty|ti|trieu|tr|m|million|b|billion)");
    private static final String PRIVACY_NOTICE = "Không nhập mật khẩu, OTP, CCCD hoặc thông tin thẻ vào chatbot.";
    private static final String DISABLED_REPLY = """
            Hiện mình đang ở chế độ hỗ trợ cơ bản. Anh/chị vẫn có thể hỏi nhanh về sản phẩm, phiên bản, màu, giá, tồn kho, đặt cọc, tài khoản, lái thử và bảo dưỡng.
            """;
    private static final String STAFF_CONTACT_REPLY = """
            Mình chưa có thông tin trong hệ thống để trả lời câu này. Anh/chị vui lòng liên hệ nhân viên tư vấn để được hỗ trợ chính xác hơn.
            """;
    private static final List<String> SUPPORTED_TOPIC_KEYWORDS = List.of(
            "vinfast", "vf", "xe", "oto", "o to", "mau", "gia", "phien ban", "pin", "tam xa",
            "ton kho", "con hang", "dat coc", "mua xe", "thanh toan", "vnpay", "hoa don",
            "tai khoan", "dang ky", "dang nhap", "otp", "mat khau", "bao mat", "cccd",
            "don hang", "huy don", "hoan tien", "giao xe", "lai thu", "test drive", "lich hen",
            "bao duong", "bao hanh", "sua chua", "dich vu", "showroom", "tu van", "nhan vien",
            "eco", "plus", "standard", "luxury"
    );

    private final GeminiClient geminiClient;
    private final ChatbotPrivacySanitizer privacySanitizer;
    private final ChatbotPolicyContextService policyContextService;
    private final ChatbotCatalogContextService catalogContextService;
    private final Cache<String, ChatbotMessageResponse> semanticAnswerCache = Caffeine.newBuilder()
            .maximumSize(1_000)
            .expireAfterWrite(Duration.ofMinutes(2))
            .build();

    @Override
    public ChatbotMessageResponse ask(ChatbotMessageRequest request) {
        String sanitizedMessage = privacySanitizer.sanitize(request.getMessage());
        if (!StringUtils.hasText(sanitizedMessage)) {
            return buildResponse("Bạn vui lòng nhập câu hỏi cần tư vấn nhé.", List.of("privacy"));
        }

        Optional<String> cacheKey = buildSemanticCacheKey(sanitizedMessage, request.getHistory());
        if (cacheKey.isPresent()) {
            ChatbotMessageResponse cachedResponse = semanticAnswerCache.getIfPresent(cacheKey.get());
            if (cachedResponse != null) {
                return cloneResponse(cachedResponse);
            }
        }

        String policyQuickAnswer = policyContextService.buildQuickAnswer(sanitizedMessage);
        if (StringUtils.hasText(policyQuickAnswer)) {
            return cacheAndReturn(cacheKey, buildResponse(policyQuickAnswer, List.of("policy")));
        }

        String catalogQuickAnswer = catalogContextService.buildQuickAnswer(sanitizedMessage, request.getHistory());
        if (StringUtils.hasText(catalogQuickAnswer)) {
            return cacheAndReturn(cacheKey, buildResponse(catalogQuickAnswer, List.of("catalog")));
        }

        if (!isSupportedSystemQuestion(sanitizedMessage)) {
            return cacheAndReturn(cacheKey, buildResponse(STAFF_CONTACT_REPLY.trim(), List.of("scope")));
        }

        if (!geminiClient.isConfigured()) {
            return cacheAndReturn(cacheKey, buildResponse(DISABLED_REPLY.trim(), List.of("system")));
        }

        String policyContext = policyContextService.buildPolicyContext(sanitizedMessage);
        String catalogContext = catalogContextService.buildCatalogContext(sanitizedMessage);
        String historyContext = buildHistoryContext(request.getHistory());
        String prompt = buildPrompt(sanitizedMessage, historyContext, policyContext, catalogContext);

        String reply = geminiClient.generate(buildSystemInstruction(), prompt);
        if (!StringUtils.hasText(reply)) {
            reply = STAFF_CONTACT_REPLY.trim();
        }
        return cacheAndReturn(cacheKey, buildResponse(reply, List.of("gemini", "catalog", "policy")));
    }

    private ChatbotMessageResponse cacheAndReturn(Optional<String> cacheKey, ChatbotMessageResponse response) {
        cacheKey.ifPresent(key -> semanticAnswerCache.put(key, cloneResponse(response)));
        return response;
    }

    private ChatbotMessageResponse cloneResponse(ChatbotMessageResponse response) {
        return ChatbotMessageResponse.builder()
                .reply(response.getReply())
                .poweredBy(response.getPoweredBy())
                .privacyNotice(response.getPrivacyNotice())
                .sources(response.getSources() == null ? List.of() : List.copyOf(response.getSources()))
                .build();
    }

    private Optional<String> buildSemanticCacheKey(String message, List<ChatbotMessageRequest.ChatMessage> history) {
        if (history != null && !history.isEmpty()) {
            return Optional.empty();
        }

        String normalizedMessage = normalize(message);
        if (!StringUtils.hasText(normalizedMessage)) {
            return Optional.empty();
        }

        String productType = productTypeKey(normalizedMessage);
        if (isRangeIntent(normalizedMessage)) {
            return Optional.of("catalog:range:" + productType);
        }

        Optional<String> budget = budgetKey(normalizedMessage);
        if (budget.isPresent() && hasAny(normalizedMessage, "mua", "chon", "tu van", "hop ly", "duoi", "tam", "khoang", "ngan sach")) {
            return Optional.of("catalog:budget:" + productType + ":" + budget.get());
        }

        if (hasAny(normalizedMessage, "dang ky tai khoan", "tao tai khoan", "lap tai khoan", "dang nhap", "quen mat khau", "tai khoan")) {
            return Optional.of("policy:account");
        }
        if (hasAny(normalizedMessage, "dat coc", "thanh toan", "vnpay", "hoa don")) {
            return Optional.of("policy:payment");
        }
        if (hasAny(normalizedMessage, "lai thu", "test drive", "lich hen")) {
            return Optional.of("policy:test-drive");
        }
        if (hasAny(normalizedMessage, "bao duong", "bao hanh", "sua chua", "dich vu")) {
            return Optional.of("policy:service");
        }
        if (hasAny(normalizedMessage, "bao mat", "thong tin ca nhan", "cccd", "otp", "mat khau")) {
            return Optional.of("policy:privacy");
        }

        return Optional.of("message:" + compact(normalizedMessage));
    }

    private boolean isRangeIntent(String normalizedMessage) {
        return hasAny(normalizedMessage, "chay xa", "di xa", "tam xa", "quang duong", "di duoc", "chay duoc")
                && hasAny(normalizedMessage, "nhat", "cao", "lon", "xa");
    }

    private String productTypeKey(String normalizedMessage) {
        if (hasAny(normalizedMessage, "xe may", "motor", "moto", "scooter")) {
            return "MOTORCYCLE";
        }
        if (hasAny(normalizedMessage, "o to", "oto", "xe hoi", "car")) {
            return "CAR";
        }
        return "ANY";
    }

    private Optional<String> budgetKey(String normalizedMessage) {
        Matcher matcher = PRICE_PATTERN.matcher(normalizedMessage);
        while (matcher.find()) {
            String amount = matcher.group(1).replace(',', '.');
            String unit = matcher.group(2);
            return Optional.of(amount + ":" + unit);
        }
        return Optional.empty();
    }

    private boolean hasAny(String normalizedMessage, String... keywords) {
        for (String keyword : keywords) {
            if (normalizedMessage.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private String buildPrompt(String message, String historyContext, String policyContext, String catalogContext) {
        return """
                Lich su hoi thoai gan nhat:
                %s

                Cau hoi hien tai cua khach:
                %s

                Ngu canh chinh sach noi bo:
                %s

                Du lieu san pham, phien ban, mau va ton kho hien tai:
                %s

                Hay tra loi bang tieng Viet, ngan gon, than thien, chi dua tren ngu canh he thong duoc cung cap.
                Neu ngu canh khong du de tra loi chinh xac, hay noi khach lien he nhan vien tu van.
                """.formatted(historyContext, message, policyContext, catalogContext);
    }

    private String buildHistoryContext(List<ChatbotMessageRequest.ChatMessage> history) {
        if (history == null || history.isEmpty()) {
            return "Chua co.";
        }
        return history.stream()
                .filter(item -> item != null && StringUtils.hasText(item.getContent()))
                .skip(Math.max(0, history.size() - MAX_HISTORY_MESSAGES))
                .map(item -> {
                    String role = "assistant".equalsIgnoreCase(item.getRole()) ? "Bot" : "Khach";
                    return role + ": " + privacySanitizer.sanitize(item.getContent());
                })
                .reduce((left, right) -> left + "\n" + right)
                .orElse("Chua co.");
    }

    private String buildSystemInstruction() {
        return """
                Ban la tro ly chatbot AI cua website thuong mai dien tu VinFast Auto.
                Nguyen tac bat buoc:
                - Chi tu van ve san pham VinFast, gia, phien ban, mau, ton kho, dat coc, lai thu, bao duong va quy trinh tren website.
                - Chi tra loi bang thong tin co trong ngu canh he thong duoc cung cap; khong dung kien thuc ngoai he thong.
                - Khong tu bia gia, ton kho, khuyen mai, thoi gian giao xe, trang thai thanh toan hoac chinh sach bao hanh neu khong co trong ngu canh.
                - Khong yeu cau mat khau, ma OTP, CCCD, thong tin the ngan hang hoac du lieu nhay cam qua chat.
                - Neu khach hoi thong tin ca nhan/don hang/bao duong rieng ma chua co API xac thuc trong ngu canh, huong dan khach dang nhap va vao trang tuong ung.
                - Neu cau hoi nam ngoai pham vi hoac khong co du lieu trong ngu canh, tra loi: "Mình chưa có thông tin trong hệ thống để trả lời câu này. Anh/chị vui lòng liên hệ nhân viên tư vấn để được hỗ trợ chính xác hơn."
                - Tra loi ro rang, than thien, khong qua dai; neu can, dua ra 2-4 y chinh.
                """;
    }

    private boolean isSupportedSystemQuestion(String message) {
        String normalizedMessage = normalize(message);
        return SUPPORTED_TOPIC_KEYWORDS.stream().anyMatch(normalizedMessage::contains);
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return normalized
                .replace('đ', 'd')
                .replace('Đ', 'D')
                .toLowerCase(Locale.ROOT);
    }

    private String compact(String value) {
        return value == null ? "" : value.replaceAll("[^a-z0-9]", "");
    }

    private ChatbotMessageResponse buildResponse(String reply, List<String> sources) {
        return ChatbotMessageResponse.builder()
                .reply(reply)
                .poweredBy(sources.contains("gemini") ? "Gemini API" : "VinFast system data")
                .privacyNotice(PRIVACY_NOTICE)
                .sources(sources)
                .build();
    }
}
