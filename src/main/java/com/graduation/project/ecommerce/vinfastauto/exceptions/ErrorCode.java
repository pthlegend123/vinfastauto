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

    // Customer
    CUSTOMER_NOT_FOUND(4001, "Không tìm thấy khách hàng", HttpStatus.NOT_FOUND),

    // Employee
    EMPLOYEE_NOT_FOUND(5001, "Không tìm thấy nhân viên", HttpStatus.NOT_FOUND),

    // Auth / Registration
    USERNAME_ALREADY_EXISTS(6001, "Tên đăng nhập đã tồn tại", HttpStatus.CONFLICT),
    PHONE_ALREADY_EXISTS(6002, "Số điện thoại đã được sử dụng", HttpStatus.CONFLICT),
    EMAIL_ALREADY_EXISTS(6003, "Email đã được sử dụng", HttpStatus.CONFLICT),
    IMAGE_UPLOAD_FAILED(6004, "Upload ảnh thất bại", HttpStatus.INTERNAL_SERVER_ERROR),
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
