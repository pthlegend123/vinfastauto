package com.graduation.project.ecommerce.vinfastauto.services.impl;

import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

@Service
public class ChatbotPolicyContextService {

    private static final String PRIVACY_POLICY = """
            Chinh sach bao mat thong tin khach hang:
            - Khong yeu cau khach hang cung cap mat khau, ma OTP, so CCCD, thong tin the ngan hang hoac hinh anh giay to qua chatbot.
            - Neu khach hang tu nhap email, so dien thoai hoac ma so nhay cam, he thong se an bot truoc khi gui sang dich vu AI.
            - Chatbot chi dung thong tin hoi dap de tu van trong phien chat, khong tu y xac nhan giao dich, thanh toan hay thay doi don hang.
            - Cac thong tin ve don hang, bao duong, lai thu chi duoc tra cuu qua API noi bo khi khach hang da dang nhap va co quyen.
            """;

    private static final List<PolicyChunk> POLICY_CHUNKS = List.of(
            new PolicyChunk(
                    List.of("dat coc", "thanh toan", "vnpay", "hoa don"),
                    """
                    Quy trinh dat coc va thanh toan:
                    - Khach hang chon xe, phien ban va mau con hang, sau do thuc hien dat coc tren website.
                    - Thanh toan dat coc duoc thuc hien qua cong thanh toan duoc tich hop trong he thong.
                    - Chatbot khong tu xac nhan thanh toan thanh cong; trang ket qua thanh toan va don hang moi la nguon xac thuc.
                    - Neu can thay doi hoac huy don, khach hang nen vao muc Don hang cua toi hoac lien he tu van vien.
                    """
            ),
            new PolicyChunk(
                    List.of("lai thu", "test drive", "dang ky lai thu", "lich hen"),
                    """
                    Chinh sach dang ky lai thu:
                    - Khach hang co the dang ky lai thu theo san pham, phien ban, thoi gian va dia diem mong muon.
                    - Lich lai thu can duoc he thong hoac nhan vien xac nhan truoc khi thuc hien.
                    - Chatbot chi huong dan va goi y, khong thay the xac nhan lich hen chinh thuc.
                    """
            ),
            new PolicyChunk(
                    List.of("bao duong", "bao hanh", "sua chua", "dich vu"),
                    """
                    Chinh sach dich vu hau mai:
                    - Khach hang co the dat lich bao duong/sua chua qua website neu da dang nhap.
                    - Thong tin bao hanh, bao duong cu the phu thuoc vao dong xe, dieu kien su dung va chinh sach tai thoi diem tiep nhan.
                    - Chatbot khong dua ra cam ket bao hanh neu khong co du lieu chinh thuc trong he thong.
                    """
            ),
            new PolicyChunk(
                    List.of("huy", "hoan tien", "refund", "cancel"),
                    """
                    Chinh sach huy va hoan tien:
                    - Viec huy don/hoan tien phu thuoc vao trang thai don hang va quy trinh xu ly noi bo.
                    - Chatbot chi giai thich trang thai chung, khong tu y cam ket hoan tien.
                    - Khach hang nen kiem tra muc Don hang cua toi hoac lien he nhan vien neu can xu ly chinh thuc.
                    """
            )
    );

    public String buildPolicyContext(String message) {
        String normalizedMessage = normalize(message);
        StringBuilder context = new StringBuilder(PRIVACY_POLICY);
        POLICY_CHUNKS.stream()
                .filter(chunk -> chunk.matches(normalizedMessage))
                .limit(3)
                .forEach(chunk -> context.append('\n').append(chunk.content()));
        return context.toString();
    }

    public String buildQuickAnswer(String message) {
        String normalizedMessage = normalize(message);
        if (hasAny(normalizedMessage, "dat coc", "thanh toan", "vnpay", "hoa don")) {
            return """
                    Để đặt cọc trên website, anh/chị làm theo các bước:
                    - Chọn xe, phiên bản và màu còn hàng.
                    - Bấm Đặt cọc ngay và đăng nhập nếu hệ thống yêu cầu.
                    - Thanh toán qua cổng thanh toán của website.
                    - Kiểm tra kết quả thanh toán và đơn hàng trong mục Đơn hàng của tôi.

                    Lưu ý: chatbot không yêu cầu mật khẩu, OTP, CCCD hoặc thông tin thẻ ngân hàng.
                    """.trim();
        }
        if (hasAny(normalizedMessage, "lai thu", "test drive", "lich hen")) {
            return """
                    Anh/chị có thể đăng ký lái thử trên website bằng cách chọn mẫu xe, phiên bản, thời gian và địa điểm mong muốn.
                    Lịch hẹn cần được hệ thống hoặc nhân viên xác nhận trước khi thực hiện, nên anh/chị vui lòng theo dõi trạng thái lịch lái thử trong tài khoản.
                    """.trim();
        }
        if (hasAny(normalizedMessage, "dang ky tai khoan", "tao tai khoan", "lap tai khoan", "dang nhap", "quen mat khau", "tai khoan")) {
            return """
                    Để đăng ký tài khoản, anh/chị thao tác như sau:
                    - Bấm Đăng nhập/Đăng ký trên website.
                    - Nhập số điện thoại và xác thực OTP theo hướng dẫn.
                    - Điền thông tin cơ bản nếu hệ thống yêu cầu, sau đó hoàn tất đăng ký.

                    Sau khi có tài khoản, anh/chị có thể đặt cọc, xem đơn hàng, đăng ký lái thử và đặt lịch bảo dưỡng. Không chia sẻ OTP hoặc mật khẩu trong chatbot.
                    """.trim();
        }
        if (hasAny(normalizedMessage, "bao duong", "bao hanh", "sua chua", "dich vu")) {
            return """
                    Nếu cần bảo dưỡng/sửa chữa, anh/chị đăng nhập và tạo lịch bảo dưỡng trên website.
                    Chatbot chỉ hỗ trợ hướng dẫn chung; thông tin bảo hành và chi phí cụ thể cần được nhân viên xác nhận theo từng xe và thời điểm tiếp nhận.
                    """.trim();
        }
        if (hasAny(normalizedMessage, "bao mat", "thong tin ca nhan", "cccd", "otp", "mat khau")) {
            return """
                    Để bảo mật thông tin, anh/chị không nên nhập mật khẩu, OTP, CCCD, thông tin thẻ ngân hàng hoặc ảnh giấy tờ vào chatbot.
                    Hệ thống sẽ ẩn bớt email, số điện thoại và mã số dài trước khi gửi nội dung sang dịch vụ AI.
                    """.trim();
        }
        return null;
    }

    private boolean hasAny(String normalizedMessage, String... keywords) {
        for (String keyword : keywords) {
            if (normalizedMessage.contains(keyword)) {
                return true;
            }
        }
        return false;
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

    private record PolicyChunk(List<String> keywords, String content) {
        private boolean matches(String normalizedMessage) {
            return keywords.stream().anyMatch(normalizedMessage::contains);
        }
    }
}
