package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import lombok.Data;

/**
 * Bước 3 của luồng đăng ký OTP.
 * Điện thoại đã được xác thực ở bước 2 — chỉ cần họ tên và mật khẩu.
 */
@Data
public class PhoneRegisterRequest {
    private String username;
    private String phone;
    private String fullName;
    private String password;
}
