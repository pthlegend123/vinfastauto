package com.graduation.project.ecommerce.vinfastauto.exceptions;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    // Common
    UNCATEGORIZED_EXCEPTION(9999, "Lỗi không xác định", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_KEY(1001, "Key không hợp lệ", HttpStatus.BAD_REQUEST),
    UNAUTHENTICATED(1002, "Chưa xác thực", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED(1003, "Không có quyền truy cập", HttpStatus.FORBIDDEN),
    NOT_FOUND(1004, "Không tìm thấy tài nguyên", HttpStatus.NOT_FOUND),
    INVALID_REQUEST(1005, "Yêu cầu không hợp lệ", HttpStatus.BAD_REQUEST),

    // User
    USER_NOT_FOUND(2001, "Không tìm thấy người dùng", HttpStatus.NOT_FOUND),
    USER_ALREADY_EXISTS(2002, "Người dùng đã tồn tại", HttpStatus.CONFLICT),
    WRONG_PASSWORD(2003, "Mật khẩu không đúng", HttpStatus.BAD_REQUEST),

    // Product
    PRODUCT_NOT_FOUND(3001, "Không tìm thấy sản phẩm", HttpStatus.NOT_FOUND),
    PRODUCT_OUT_OF_STOCK(3002, "Sản phẩm đã hết hàng", HttpStatus.CONFLICT),

    // Customer
    CUSTOMER_NOT_FOUND(4001, "Không tìm thấy khách hàng", HttpStatus.NOT_FOUND),

    // Employee
    EMPLOYEE_NOT_FOUND(5001, "Không tìm thấy nhân viên", HttpStatus.NOT_FOUND),

    // Auth / Registration
    USERNAME_ALREADY_EXISTS(6001, "Tên đăng nhập đã tồn tại", HttpStatus.CONFLICT),
    PHONE_ALREADY_EXISTS(6002, "Số điện thoại đã được sử dụng", HttpStatus.CONFLICT),
    EMAIL_ALREADY_EXISTS(6003, "Email đã được sử dụng", HttpStatus.CONFLICT),
    IMAGE_UPLOAD_FAILED(6004, "Upload ảnh thất bại", HttpStatus.INTERNAL_SERVER_ERROR),
    PHONE_NOT_REGISTERED(6005, "Số điện thoại chưa được đăng ký", HttpStatus.NOT_FOUND),

    // OTP
    OTP_NOT_FOUND(7001, "Không tìm thấy mã OTP hoặc mã đã hết hạn", HttpStatus.BAD_REQUEST),
    OTP_INVALID(7002, "Mã OTP không đúng", HttpStatus.BAD_REQUEST),
    OTP_NOT_VERIFIED(7003, "Số điện thoại chưa được xác thực OTP", HttpStatus.BAD_REQUEST),

    // Test Drive
    TEST_DRIVE_NOT_FOUND(8001, "Không tìm thấy lịch lái thử", HttpStatus.NOT_FOUND),
    TEST_DRIVE_DATE_INVALID(8002, "Ngày lái thử phải từ 1 giờ trở lên kể từ bây giờ", HttpStatus.BAD_REQUEST),
    TEST_DRIVE_DUPLICATE_BOOKING(8003, "Đã có lịch lái thử sản phẩm này vào ngày này", HttpStatus.CONFLICT),
    TEST_DRIVE_INVALID_STATUS_TRANSITION(8004, "Chuyển trạng thái lịch lái thử không hợp lệ", HttpStatus.BAD_REQUEST),

    // Order
    ORDER_NOT_FOUND(9001, "Không tìm thấy đơn hàng", HttpStatus.NOT_FOUND),
    ORDER_INVALID_STATUS_TRANSITION(9002, "Chuyển trạng thái đơn hàng không hợp lệ", HttpStatus.BAD_REQUEST),
    ORDER_ALREADY_CANCELLED(9003, "Đơn hàng đã bị hủy", HttpStatus.BAD_REQUEST),
    ORDER_INVALID_STATUS_FOR_INVOICE(9004, "Không thể tạo hóa đơn cho đơn hàng ở trạng thái này", HttpStatus.BAD_REQUEST),

    // Invoice
    INVOICE_NOT_FOUND(10001, "Không tìm thấy hóa đơn", HttpStatus.NOT_FOUND),
    VNPAY_REFUND_FAILED(10002, "Hoàn tiền VNPay thất bại", HttpStatus.BAD_GATEWAY),
    INVOICE_PDF_EXPORT_FAILED(10003, "Không thể xuất file PDF hóa đơn", HttpStatus.INTERNAL_SERVER_ERROR),

    // KYC
    KYC_ALREADY_VERIFIED(11001, "Khách hàng đã được xác minh KYC", HttpStatus.BAD_REQUEST),
    KYC_DOCUMENT_MISSING(11002, "Thiếu tài liệu KYC bắt buộc", HttpStatus.BAD_REQUEST),
    KYC_NOT_VERIFIED(11003, "Vui lòng hoàn tất định danh KYC trước khi đăng ký lái thử", HttpStatus.FORBIDDEN),

    // Product variant / SKU
    VARIANT_NOT_FOUND(12001, "Không tìm thấy phiên bản sản phẩm", HttpStatus.NOT_FOUND),
    SKU_NOT_FOUND(12002, "Không tìm thấy SKU sản phẩm", HttpStatus.NOT_FOUND),
    IMAGE_NOT_FOUND(12003, "Không tìm thấy ảnh sản phẩm", HttpStatus.NOT_FOUND),

    // Color / SKU
    COLOR_NOT_FOUND(13001, "Không tìm thấy màu sắc", HttpStatus.NOT_FOUND),
    SKU_DUPLICATE_COLOR(13002, "Biến thể đã có SKU với màu sắc này", HttpStatus.CONFLICT),

    // Maintenance
    MAINTENANCE_NOT_FOUND(14001, "Không tìm thấy lịch bảo dưỡng", HttpStatus.NOT_FOUND),
    MAINTENANCE_INVALID_STATUS_TRANSITION(14002, "Chuyển trạng thái lịch bảo dưỡng không hợp lệ", HttpStatus.BAD_REQUEST),
    MAINTENANCE_DATE_INVALID(14003, "Ngày hẹn phải từ 1 giờ trở lên kể từ bây giờ", HttpStatus.BAD_REQUEST),
    ;

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

    ErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}
